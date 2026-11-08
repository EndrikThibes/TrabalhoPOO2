package erp.dao;

import erp.exception.DAOException;
import erp.model.Cliente;
import erp.model.NotaFiscal;
import erp.model.Pedido;
import erp.model.StatusNota;
import erp.model.StatusPedido;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class NotaFiscalDAO extends AbstractDAO<NotaFiscal> {

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected String getTabela() {
        return "nota_fiscal";
    }

    @Override
    protected String getSelectBase() {
        return "SELECT t.*, c.nome AS cli_nome FROM nota_fiscal t "
                + "JOIN pedido p ON p.id = t.id_pedido LEFT JOIN cliente c ON c.id = p.id_cliente";
    }

    @Override
    protected String getOrdenacao() {
        return "t.serie, t.numero DESC";
    }

    @Override
    protected NotaFiscal mapear(ResultSet rs) throws SQLException {
        NotaFiscal nf = new NotaFiscal();
        nf.setId(rs.getInt("id"));
        nf.setNumero(rs.getInt("numero"));
        nf.setSerie(rs.getInt("serie"));
        nf.setDataEmissao(getDataHora(rs, "data_emissao"));
        nf.setValorTotal(rs.getBigDecimal("valor_total"));
        nf.setStatus(getEnum(rs, "status", StatusNota.class));
        Pedido resumo = new Pedido();
        resumo.setId(rs.getInt("id_pedido"));
        String nomeCliente = rs.getString("cli_nome");
        if (nomeCliente != null) {
            Cliente c = new Cliente();
            c.setNome(nomeCliente);
            resumo.setCliente(c);
        }
        nf.setPedido(resumo);
        return nf;
    }

    /** Nota completa, com o pedido e seus itens (para reimprimir). */
    @Override
    public NotaFiscal buscarPorId(int id) {
        NotaFiscal nf = super.buscarPorId(id);
        if (nf != null) {
            nf.setPedido(pedidoDAO.buscarPorId(nf.getPedido().getId()));
        }
        return nf;
    }

    public NotaFiscal buscarPorPedido(int idPedido) {
        List<NotaFiscal> lista = consultar(getSelectBase() + " WHERE t.id_pedido = ?", idPedido);
        return lista.isEmpty() ? null : buscarPorId(lista.get(0).getId());
    }

    /**
     * Emite a nota: pega o próximo número da série, grava e marca o pedido
     * como faturado, tudo na mesma transação.
     */
    @Override
    public void inserir(NotaFiscal nf) {
        Connection con = getConnection();
        try {
            con.setAutoCommit(false);
            int numero = proximoNumero(con, nf.getSerie());
            int id = inserirRetornandoId(con, "INSERT INTO nota_fiscal (numero, serie, id_pedido, data_emissao, "
                    + "valor_total, status) VALUES (?, ?, ?, ?, ?, ?)",
                    numero, nf.getSerie(), nf.getPedido().getId(), nf.getDataEmissao(), nf.getValorTotal(),
                    nf.getStatus());
            int linhas = executar(con, "UPDATE pedido SET status = ? WHERE id = ? AND status = ?",
                    StatusPedido.FATURADO, nf.getPedido().getId(), StatusPedido.ABERTO);
            if (linhas == 0) {
                throw new DAOException("O pedido " + nf.getPedido().getId() + " não está em aberto.");
            }
            con.commit();
            nf.setId(id);
            nf.setNumero(numero);
            nf.getPedido().setStatus(StatusPedido.FATURADO);
        } catch (SQLException e) {
            PedidoDAO.desfazer(con);
            throw traduzir(e);
        } catch (RuntimeException e) {
            PedidoDAO.desfazer(con);
            throw e;
        } finally {
            PedidoDAO.fechar(con);
        }
    }

    private int proximoNumero(Connection con, int serie) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(MAX(numero), 0) + 1 FROM nota_fiscal WHERE serie = ? FOR UPDATE")) {
            ps.setInt(1, serie);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Só o status muda depois de emitida. */
    @Override
    public void atualizar(NotaFiscal nf) {
        executar("UPDATE nota_fiscal SET status = ? WHERE id = ?", nf.getStatus(), nf.getId());
    }

    @Override
    public void excluir(int id) {
        throw new DAOException("Notas fiscais não são excluídas. Cancele o pedido.");
    }
}
