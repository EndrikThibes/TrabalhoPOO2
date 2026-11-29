package erp.dao;

import erp.exception.DAOException;
import erp.model.NotaFiscal;
import erp.model.Pedido;
import erp.model.StatusNota;
import erp.model.StatusPedido;
import erp.util.ConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class NotaFiscalDAO implements GenericDAO<NotaFiscal> {

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    /**
     * Emite a nota: pega o próximo número da série, grava a nota e marca o
     * pedido como faturado. Tudo na mesma transação.
     */
    @Override
    public void inserir(NotaFiscal nf) {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                int numero = proximoNumero(con, nf.getSerie());

                String sql = "INSERT INTO nota_fiscal (numero, serie, id_pedido, data_emissao, valor_total, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                int id;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, numero);
                    ps.setInt(2, nf.getSerie());
                    ps.setInt(3, nf.getPedido().getId());
                    ps.setTimestamp(4, Timestamp.valueOf(nf.getDataEmissao()));
                    ps.setBigDecimal(5, nf.getValorTotal());
                    ps.setString(6, nf.getStatus().name());
                    ps.executeUpdate();
                    ResultSet rs = ps.getGeneratedKeys();
                    rs.next();
                    id = rs.getInt(1);
                }

                try (PreparedStatement ps = con.prepareStatement("UPDATE pedido SET status = ? WHERE id = ?")) {
                    ps.setString(1, StatusPedido.FATURADO.name());
                    ps.setInt(2, nf.getPedido().getId());
                    ps.executeUpdate();
                }

                con.commit();
                nf.setId(id);
                nf.setNumero(numero);
                nf.getPedido().setStatus(StatusPedido.FATURADO);
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao emitir a nota: " + e.getMessage(), e);
        }
    }

    // maior número já usado na série + 1 (se não tiver nenhuma nota, MAX vem nulo e getInt devolve 0)
    private int proximoNumero(Connection con, int serie) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT MAX(numero) FROM nota_fiscal WHERE serie = ?")) {
            ps.setInt(1, serie);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) + 1;
        }
    }

    // depois de emitida, só o status da nota muda
    @Override
    public void atualizar(NotaFiscal nf) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("UPDATE nota_fiscal SET status = ? WHERE id = ?")) {
            ps.setString(1, nf.getStatus().name());
            ps.setInt(2, nf.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar a nota: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) {
        throw new DAOException("Notas fiscais não são excluídas. Cancele o pedido.");
    }

    /** Nota completa, com o pedido e os itens (para reimprimir). */
    @Override
    public NotaFiscal buscarPorId(int id) {
        List<NotaFiscal> lista = consultar("SELECT * FROM nota_fiscal WHERE id = ?", id);
        if (lista.isEmpty()) {
            return null;
        }
        NotaFiscal nf = lista.get(0);
        nf.setPedido(pedidoDAO.buscarPorId(nf.getPedido().getId()));
        return nf;
    }

    public NotaFiscal buscarPorPedido(int idPedido) {
        List<NotaFiscal> lista = consultar("SELECT * FROM nota_fiscal WHERE id_pedido = ?", idPedido);
        if (lista.isEmpty()) {
            return null;
        }
        NotaFiscal nf = lista.get(0);
        nf.setPedido(pedidoDAO.buscarPorId(idPedido));
        return nf;
    }

    @Override
    public List<NotaFiscal> listarTodos() {
        return consultar("SELECT * FROM nota_fiscal ORDER BY serie, numero DESC", null);
    }

    private List<NotaFiscal> consultar(String sql, Object filtro) {
        List<NotaFiscal> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro != null) {
                ps.setObject(1, filtro);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                NotaFiscal nf = new NotaFiscal();
                nf.setId(rs.getInt("id"));
                nf.setNumero(rs.getInt("numero"));
                nf.setSerie(rs.getInt("serie"));
                nf.setDataEmissao(rs.getTimestamp("data_emissao").toLocalDateTime());
                nf.setValorTotal(rs.getBigDecimal("valor_total"));
                nf.setStatus(StatusNota.valueOf(rs.getString("status")));
                // aqui o pedido vem só com o id; buscarPorId e buscarPorPedido carregam o resto
                Pedido pedido = new Pedido();
                pedido.setId(rs.getInt("id_pedido"));
                nf.setPedido(pedido);
                lista.add(nf);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar notas fiscais: " + e.getMessage(), e);
        }
        return lista;
    }
}
