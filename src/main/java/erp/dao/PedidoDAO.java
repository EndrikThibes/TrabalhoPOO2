package erp.dao;

import erp.exception.DAOException;
import erp.model.Cliente;
import erp.model.FormaPagamento;
import erp.model.ItemPedido;
import erp.model.Pedido;
import erp.model.StatusPedido;
import erp.model.TipoPessoa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PedidoDAO extends AbstractDAO<Pedido> {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    @Override
    protected String getTabela() {
        return "pedido";
    }

    @Override
    protected String getSelectBase() {
        return "SELECT t.*, c.nome AS cli_nome, c.cpf_cnpj AS cli_doc, c.tipo_pessoa AS cli_tipo "
                + "FROM pedido t LEFT JOIN cliente c ON c.id = t.id_cliente";
    }

    @Override
    protected String getOrdenacao() {
        return "t.id DESC";
    }

    /** Monta o cabeçalho do pedido (sem itens) com um resumo do cliente. */
    @Override
    protected Pedido mapear(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) {
            Cliente c = new Cliente();
            c.setId(idCliente);
            c.setNome(rs.getString("cli_nome"));
            c.setCpfCnpj(rs.getString("cli_doc"));
            c.setTipoPessoa(TipoPessoa.porCodigo(rs.getString("cli_tipo").charAt(0)));
            p.setCliente(c);
        }
        p.setDataEmissao(getDataHora(rs, "data_emissao"));
        p.setFormaPagamento(getEnum(rs, "forma_pagamento", FormaPagamento.class));
        p.setStatus(getEnum(rs, "status", StatusPedido.class));
        p.setDesconto(rs.getBigDecimal("desconto"));
        p.setObservacao(rs.getString("observacao"));
        p.setValorTotalGravado(rs.getBigDecimal("valor_total"));
        return p;
    }

    /** Busca o pedido completo: cliente com todos os dados e a lista de itens. */
    @Override
    public Pedido buscarPorId(int id) {
        Pedido p = super.buscarPorId(id);
        if (p != null) {
            if (p.getCliente() != null) {
                p.setCliente(clienteDAO.buscarPorId(p.getCliente().getId()));
            }
            carregarItens(p);
        }
        return p;
    }

    private void carregarItens(Pedido p) {
        String sql = "SELECT * FROM pedido_item WHERE id_pedido = ? ORDER BY id";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemPedido item = new ItemPedido();
                    item.setId(rs.getInt("id"));
                    item.setProduto(produtoDAO.buscarPorId(rs.getInt("id_produto")));
                    item.setQuantidade(rs.getBigDecimal("quantidade"));
                    item.setPrecoUnitario(rs.getBigDecimal("preco_unitario"));
                    item.setPercentualDesconto(rs.getBigDecimal("percentual_desconto"));
                    p.adicionarItem(item);
                }
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /**
     * Grava pedido, itens e baixa o estoque numa única transação:
     * ou tudo é gravado, ou nada é (rollback).
     */
    @Override
    public void inserir(Pedido p) {
        Connection con = getConnection();
        try {
            con.setAutoCommit(false);
            int id = inserirRetornandoId(con, "INSERT INTO pedido (id_cliente, data_emissao, forma_pagamento, "
                    + "desconto, valor_total, status, observacao) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    p.getCliente() == null ? null : p.getCliente().getId(), p.getDataEmissao(),
                    p.getFormaPagamento(), p.getDesconto(), p.getValorTotal(), p.getStatus(),
                    vazioParaNull(p.getObservacao()));
            for (ItemPedido item : p.getItens()) {
                item.setId(inserirRetornandoId(con, "INSERT INTO pedido_item (id_pedido, id_produto, quantidade, "
                        + "preco_unitario, percentual_desconto) VALUES (?, ?, ?, ?, ?)",
                        id, item.getProduto().getId(), item.getQuantidade(), item.getPrecoUnitario(),
                        item.getPercentualDesconto()));
                // Só baixa se houver estoque suficiente (proteção contra duas vendas ao mesmo tempo)
                int linhas = executar(con, "UPDATE produto SET estoque = estoque - ? WHERE id = ? AND estoque >= ?",
                        item.getQuantidade(), item.getProduto().getId(), item.getQuantidade());
                if (linhas == 0) {
                    throw new DAOException("Estoque insuficiente para " + item.getProduto().getDescricao()
                            + ". Atualize a tela e tente de novo.");
                }
            }
            con.commit();
            p.setId(id);
        } catch (SQLException e) {
            desfazer(con);
            throw traduzir(e);
        } catch (RuntimeException e) {
            desfazer(con);
            throw e;
        } finally {
            fechar(con);
        }
    }

    /** Pedido gravado não muda itens; só observação. */
    @Override
    public void atualizar(Pedido p) {
        executar("UPDATE pedido SET observacao = ? WHERE id = ?", vazioParaNull(p.getObservacao()), p.getId());
    }

    @Override
    public void excluir(int id) {
        throw new DAOException("Pedidos não são excluídos. Use Cancelar para devolver o estoque.");
    }

    /** Cancela o pedido e devolve as quantidades ao estoque (transação). */
    public void cancelar(Pedido p) {
        Connection con = getConnection();
        try {
            con.setAutoCommit(false);
            int linhas = executar(con, "UPDATE pedido SET status = ? WHERE id = ? AND status <> ?",
                    StatusPedido.CANCELADO, p.getId(), StatusPedido.CANCELADO);
            if (linhas == 0) {
                throw new DAOException("O pedido " + p.getId() + " já está cancelado.");
            }
            executar(con, "UPDATE produto pr JOIN pedido_item i ON i.id_produto = pr.id "
                    + "SET pr.estoque = pr.estoque + i.quantidade WHERE i.id_pedido = ?", p.getId());
            executar(con, "UPDATE nota_fiscal SET status = 'CANCELADA' WHERE id_pedido = ?", p.getId());
            con.commit();
            p.setStatus(StatusPedido.CANCELADO);
        } catch (SQLException e) {
            desfazer(con);
            throw traduzir(e);
        } catch (RuntimeException e) {
            desfazer(con);
            throw e;
        } finally {
            fechar(con);
        }
    }

    public List<Pedido> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(getSelectBase() + " WHERE t.data_emissao >= ? AND t.data_emissao < ? ORDER BY t.id DESC",
                inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
    }

    public List<Pedido> listarPorStatus(StatusPedido status) {
        return consultar(getSelectBase() + " WHERE t.status = ? ORDER BY t.id DESC", status);
    }

    public List<Pedido> listarPorCliente(int idCliente) {
        return consultar(getSelectBase() + " WHERE t.id_cliente = ? ORDER BY t.id DESC", idCliente);
    }

    static void desfazer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // a exceção original é mais importante
        }
    }

    static void fechar(Connection con) {
        try {
            con.setAutoCommit(true);
            con.close();
        } catch (SQLException ignorada) {
            // nada a fazer
        }
    }
}
