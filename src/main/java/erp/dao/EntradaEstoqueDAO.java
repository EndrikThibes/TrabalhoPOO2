package erp.dao;

import erp.exception.DAOException;
import erp.model.EntradaEstoque;
import erp.model.Fornecedor;
import erp.model.Produto;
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

public class EntradaEstoqueDAO implements GenericDAO<EntradaEstoque> {

    /** Grava a entrada, soma no estoque e atualiza o preço de custo (em transação). */
    @Override
    public void inserir(EntradaEstoque e) {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = "INSERT INTO entrada_estoque (id_produto, id_fornecedor, quantidade, custo_unitario, data) "
                        + "VALUES (?, ?, ?, ?, ?)";
                int id;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, e.getProduto().getId());
                    if (e.getFornecedor() == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, e.getFornecedor().getId());
                    }
                    ps.setBigDecimal(3, e.getQuantidade());
                    ps.setBigDecimal(4, e.getCustoUnitario());
                    ps.setTimestamp(5, Timestamp.valueOf(e.getData()));
                    ps.executeUpdate();
                    ResultSet rs = ps.getGeneratedKeys();
                    rs.next();
                    id = rs.getInt(1);
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE produto SET estoque = estoque + ?, preco_custo = ? WHERE id = ?")) {
                    ps.setBigDecimal(1, e.getQuantidade());
                    ps.setBigDecimal(2, e.getCustoUnitario());
                    ps.setInt(3, e.getProduto().getId());
                    ps.executeUpdate();
                }

                con.commit();
                e.setId(id);
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erro ao registrar a entrada: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void atualizar(EntradaEstoque e) {
        throw new DAOException("Entradas de estoque não podem ser alteradas.");
    }

    @Override
    public void excluir(int id) {
        throw new DAOException("Entradas de estoque não podem ser excluídas.");
    }

    @Override
    public EntradaEstoque buscarPorId(int id) {
        for (EntradaEstoque e : listarTodos()) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
    }

    @Override
    public List<EntradaEstoque> listarTodos() {
        List<EntradaEstoque> lista = new ArrayList<>();
        String sql = "SELECT e.*, p.codigo, p.descricao, f.razao_social, f.nome_fantasia "
                + "FROM entrada_estoque e "
                + "JOIN produto p ON p.id = e.id_produto "
                + "LEFT JOIN fornecedor f ON f.id = e.id_fornecedor "
                + "ORDER BY e.data DESC";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                EntradaEstoque e = new EntradaEstoque();
                e.setId(rs.getInt("id"));
                e.setQuantidade(rs.getBigDecimal("quantidade"));
                e.setCustoUnitario(rs.getBigDecimal("custo_unitario"));
                e.setData(rs.getTimestamp("data").toLocalDateTime());

                Produto p = new Produto();
                p.setId(rs.getInt("id_produto"));
                p.setCodigo(rs.getString("codigo"));
                p.setDescricao(rs.getString("descricao"));
                e.setProduto(p);

                int idFornecedor = rs.getInt("id_fornecedor");
                if (idFornecedor != 0) {
                    Fornecedor f = new Fornecedor();
                    f.setId(idFornecedor);
                    f.setRazaoSocial(rs.getString("razao_social"));
                    f.setNomeFantasia(rs.getString("nome_fantasia"));
                    e.setFornecedor(f);
                }
                lista.add(e);
            }
        } catch (SQLException ex) {
            throw new DAOException("Erro ao consultar entradas: " + ex.getMessage(), ex);
        }
        return lista;
    }
}
