package erp.dao;

import erp.exception.DAOException;
import erp.model.EntradaEstoque;
import erp.model.Fornecedor;
import erp.model.Produto;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EntradaEstoqueDAO extends AbstractDAO<EntradaEstoque> {

    @Override
    protected String getTabela() {
        return "entrada_estoque";
    }

    @Override
    protected String getSelectBase() {
        return "SELECT t.*, p.codigo AS prod_codigo, p.descricao AS prod_descricao, "
                + "f.razao_social AS forn_razao, f.nome_fantasia AS forn_fantasia FROM entrada_estoque t "
                + "JOIN produto p ON p.id = t.id_produto LEFT JOIN fornecedor f ON f.id = t.id_fornecedor";
    }

    @Override
    protected String getOrdenacao() {
        return "t.data DESC";
    }

    @Override
    protected EntradaEstoque mapear(ResultSet rs) throws SQLException {
        EntradaEstoque e = new EntradaEstoque();
        e.setId(rs.getInt("id"));
        Produto p = new Produto();
        p.setId(rs.getInt("id_produto"));
        p.setCodigo(rs.getString("prod_codigo"));
        p.setDescricao(rs.getString("prod_descricao"));
        e.setProduto(p);
        int idFornecedor = rs.getInt("id_fornecedor");
        if (!rs.wasNull()) {
            Fornecedor f = new Fornecedor();
            f.setId(idFornecedor);
            f.setRazaoSocial(rs.getString("forn_razao"));
            f.setNomeFantasia(rs.getString("forn_fantasia"));
            e.setFornecedor(f);
        }
        e.setQuantidade(rs.getBigDecimal("quantidade"));
        e.setCustoUnitario(rs.getBigDecimal("custo_unitario"));
        e.setData(getDataHora(rs, "data"));
        return e;
    }

    /** Grava a entrada, soma no estoque e atualiza o preço de custo (transação). */
    @Override
    public void inserir(EntradaEstoque e) {
        Connection con = getConnection();
        try {
            con.setAutoCommit(false);
            int id = inserirRetornandoId(con, "INSERT INTO entrada_estoque (id_produto, id_fornecedor, quantidade, "
                    + "custo_unitario, data) VALUES (?, ?, ?, ?, ?)",
                    e.getProduto().getId(), e.getFornecedor() == null ? null : e.getFornecedor().getId(),
                    e.getQuantidade(), e.getCustoUnitario(), e.getData());
            executar(con, "UPDATE produto SET estoque = estoque + ?, preco_custo = ? WHERE id = ?",
                    e.getQuantidade(), e.getCustoUnitario(), e.getProduto().getId());
            con.commit();
            e.setId(id);
        } catch (SQLException ex) {
            PedidoDAO.desfazer(con);
            throw traduzir(ex);
        } catch (RuntimeException ex) {
            PedidoDAO.desfazer(con);
            throw ex;
        } finally {
            PedidoDAO.fechar(con);
        }
    }

    @Override
    public void atualizar(EntradaEstoque e) {
        throw new DAOException("Entradas de estoque não são alteradas. Faça um ajuste de estoque no produto.");
    }

    @Override
    public void excluir(int id) {
        throw new DAOException("Entradas de estoque não são excluídas. Faça um ajuste de estoque no produto.");
    }

    public List<EntradaEstoque> listarPorProduto(int idProduto) {
        return consultar(getSelectBase() + " WHERE t.id_produto = ? ORDER BY t.data DESC", idProduto);
    }
}
