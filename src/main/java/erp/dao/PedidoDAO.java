package erp.dao;

import erp.exception.DAOException;
import erp.model.Cliente;
import erp.model.FormaPagamento;
import erp.model.ItemPedido;
import erp.model.Pedido;
import erp.model.StatusPedido;
import erp.util.ConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements GenericDAO<Pedido> {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    private static final String SELECT = "SELECT p.*, c.nome AS nome_cliente FROM pedido p "
            + "LEFT JOIN cliente c ON c.id = p.id_cliente ";

    /**
     * Grava o pedido, os itens e baixa o estoque usando uma transação:
     * ou grava tudo, ou não grava nada (rollback).
     */
    @Override
    public void inserir(Pedido p) {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false); // começa a transação
            try {
                int idPedido = inserirPedido(con, p);
                for (ItemPedido item : p.getItens()) {
                    inserirItem(con, idPedido, item);
                    baixarEstoque(con, item);
                }
                con.commit(); // deu tudo certo: confirma
                p.setId(idPedido);
            } catch (SQLException e) {
                con.rollback(); // deu erro: desfaz tudo
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao gravar o pedido: " + e.getMessage(), e);
        }
    }

    private int inserirPedido(Connection con, Pedido p) throws SQLException {
        String sql = "INSERT INTO pedido (id_cliente, data_emissao, forma_pagamento, desconto, valor_total, "
                + "status, observacao) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (p.getCliente() == null) {
                ps.setNull(1, Types.INTEGER); // consumidor final
            } else {
                ps.setInt(1, p.getCliente().getId());
            }
            ps.setTimestamp(2, Timestamp.valueOf(p.getDataEmissao()));
            ps.setString(3, p.getFormaPagamento().name());
            ps.setBigDecimal(4, p.getDesconto());
            ps.setBigDecimal(5, p.getValorTotal());
            ps.setString(6, p.getStatus().name());
            ps.setString(7, p.getObservacao());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            return rs.getInt(1);
        }
    }

    private void inserirItem(Connection con, int idPedido, ItemPedido item) throws SQLException {
        String sql = "INSERT INTO pedido_item (id_pedido, id_produto, quantidade, preco_unitario, "
                + "percentual_desconto) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, item.getProduto().getId());
            ps.setBigDecimal(3, item.getQuantidade());
            ps.setBigDecimal(4, item.getPrecoUnitario());
            ps.setBigDecimal(5, item.getPercentualDesconto());
            ps.executeUpdate();
        }
    }

    private void baixarEstoque(Connection con, ItemPedido item) throws SQLException {
        // o "estoque >= ?" impede o estoque de ficar negativo
        String sql = "UPDATE produto SET estoque = estoque - ? WHERE id = ? AND estoque >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, item.getQuantidade());
            ps.setInt(2, item.getProduto().getId());
            ps.setBigDecimal(3, item.getQuantidade());
            int linhas = ps.executeUpdate();
            if (linhas == 0) {
                throw new SQLException("Estoque insuficiente para " + item.getProduto().getDescricao() + ".");
            }
        }
    }

    // depois de gravado, o pedido só pode mudar a observação
    @Override
    public void atualizar(Pedido p) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("UPDATE pedido SET observacao = ? WHERE id = ?")) {
            ps.setString(1, p.getObservacao());
            ps.setInt(2, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) {
        throw new DAOException("Pedidos não são excluídos. Use Cancelar para devolver o estoque.");
    }

    /** Cancela o pedido e devolve os produtos ao estoque (também em transação). */
    public void cancelar(Pedido p) {
        Pedido completo = buscarPorId(p.getId());
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("UPDATE pedido SET status = ? WHERE id = ?")) {
                    ps.setString(1, StatusPedido.CANCELADO.name());
                    ps.setInt(2, p.getId());
                    ps.executeUpdate();
                }
                for (ItemPedido item : completo.getItens()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE produto SET estoque = estoque + ? WHERE id = ?")) {
                        ps.setBigDecimal(1, item.getQuantidade());
                        ps.setInt(2, item.getProduto().getId());
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE nota_fiscal SET status = 'CANCELADA' WHERE id_pedido = ?")) {
                    ps.setInt(1, p.getId());
                    ps.executeUpdate();
                }
                con.commit();
                p.setStatus(StatusPedido.CANCELADO);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cancelar o pedido: " + e.getMessage(), e);
        }
    }

    /** Busca o pedido completo: com todos os dados do cliente e a lista de itens. */
    @Override
    public Pedido buscarPorId(int id) {
        List<Pedido> lista = consultar(SELECT + "WHERE p.id = ?", id);
        if (lista.isEmpty()) {
            return null;
        }
        Pedido p = lista.get(0);
        if (p.getCliente() != null) {
            p.setCliente(clienteDAO.buscarPorId(p.getCliente().getId()));
        }
        carregarItens(p);
        return p;
    }

    private void carregarItens(Pedido p) {
        String sql = "SELECT * FROM pedido_item WHERE id_pedido = ? ORDER BY id";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ItemPedido item = new ItemPedido();
                item.setId(rs.getInt("id"));
                item.setProduto(produtoDAO.buscarPorId(rs.getInt("id_produto")));
                item.setQuantidade(rs.getBigDecimal("quantidade"));
                item.setPrecoUnitario(rs.getBigDecimal("preco_unitario"));
                item.setPercentualDesconto(rs.getBigDecimal("percentual_desconto"));
                p.adicionarItem(item);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao carregar os itens do pedido: " + e.getMessage(), e);
        }
    }

    /** Lista os pedidos sem os itens (só o cabeçalho e o nome do cliente). */
    @Override
    public List<Pedido> listarTodos() {
        return consultar(SELECT + "ORDER BY p.id DESC", null);
    }

    private List<Pedido> consultar(String sql, Object filtro) {
        List<Pedido> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro != null) {
                ps.setObject(1, filtro);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(montarPedido(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar pedidos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Pedido montarPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setDataEmissao(rs.getTimestamp("data_emissao").toLocalDateTime());
        p.setFormaPagamento(FormaPagamento.valueOf(rs.getString("forma_pagamento")));
        p.setStatus(StatusPedido.valueOf(rs.getString("status")));
        p.setDesconto(rs.getBigDecimal("desconto"));
        p.setObservacao(rs.getString("observacao"));
        p.setValorTotalGravado(rs.getBigDecimal("valor_total"));

        // aqui o cliente vem só com id e nome; o buscarPorId carrega o resto
        int idCliente = rs.getInt("id_cliente");
        if (idCliente != 0) {
            Cliente c = new Cliente();
            c.setId(idCliente);
            c.setNome(rs.getString("nome_cliente"));
            p.setCliente(c);
        }
        return p;
    }
}
