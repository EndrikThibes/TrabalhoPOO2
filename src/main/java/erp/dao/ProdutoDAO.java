package erp.dao;

import erp.exception.DAOException;
import erp.model.Categoria;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.model.Unidade;
import erp.util.ConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO implements GenericDAO<Produto> {

    // SELECT com o nome do fornecedor junto (LEFT JOIN porque o fornecedor é opcional)
    private static final String SELECT = "SELECT p.*, f.razao_social, f.nome_fantasia FROM produto p "
            + "LEFT JOIN fornecedor f ON f.id = p.id_fornecedor ";

    @Override
    public void inserir(Produto p) {
        String sql = "INSERT INTO produto (codigo, descricao, unidade, categoria, id_fornecedor, "
                + "preco_custo, preco_venda, estoque, estoque_minimo, ativo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setString(3, p.getUnidade().name());
            ps.setString(4, p.getCategoria().name());
            preencherFornecedor(ps, 5, p);
            ps.setBigDecimal(6, p.getPrecoCusto());
            ps.setBigDecimal(7, p.getPrecoVenda());
            ps.setBigDecimal(8, p.getEstoque());
            ps.setBigDecimal(9, p.getEstoqueMinimo());
            ps.setBoolean(10, p.isAtivo());
            ps.executeUpdate();

            // pega o id que o banco gerou (AUTO_INCREMENT)
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                p.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar produto: " + e.getMessage(), e);
        }
    }

    // o estoque não é alterado aqui: só muda por venda ou entrada de mercadoria
    @Override
    public void atualizar(Produto p) {
        String sql = "UPDATE produto SET codigo = ?, descricao = ?, unidade = ?, categoria = ?, id_fornecedor = ?, "
                + "preco_custo = ?, preco_venda = ?, estoque_minimo = ?, ativo = ? WHERE id = ?";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setString(3, p.getUnidade().name());
            ps.setString(4, p.getCategoria().name());
            preencherFornecedor(ps, 5, p);
            ps.setBigDecimal(6, p.getPrecoCusto());
            ps.setBigDecimal(7, p.getPrecoVenda());
            ps.setBigDecimal(8, p.getEstoqueMinimo());
            ps.setBoolean(9, p.isAtivo());
            ps.setInt(10, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar produto: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM produto WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Não foi possível excluir o produto. Ele pode estar em algum pedido; "
                    + "nesse caso, marque como inativo.", e);
        }
    }

    @Override
    public Produto buscarPorId(int id) {
        List<Produto> lista = consultar(SELECT + "WHERE p.id = ?", id);
        if (lista.isEmpty()) {
            return null;
        }
        return lista.get(0);
    }

    public Produto buscarPorCodigo(String codigo) {
        List<Produto> lista = consultar(SELECT + "WHERE p.codigo = ?", codigo.trim());
        if (lista.isEmpty()) {
            return null;
        }
        return lista.get(0);
    }

    @Override
    public List<Produto> listarTodos() {
        return consultar(SELECT + "ORDER BY p.descricao", null);
    }

    // produtos ativos com estoque igual ou abaixo do mínimo
    public List<Produto> listarEstoqueBaixo() {
        return consultar(SELECT + "WHERE p.ativo = TRUE AND p.estoque <= p.estoque_minimo "
                + "ORDER BY p.categoria, p.descricao", null);
    }

    // verifica se outro produto (com id diferente) já usa esse código
    public boolean existeCodigo(String codigo, int idIgnorado) {
        Produto outro = buscarPorCodigo(codigo);
        return outro != null && outro.getId() != idIgnorado;
    }

    // roda o SELECT e monta a lista de produtos (o filtro é opcional)
    private List<Produto> consultar(String sql, Object filtro) {
        List<Produto> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro != null) {
                ps.setObject(1, filtro);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(montarProduto(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar produtos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Produto montarProduto(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setDescricao(rs.getString("descricao"));
        p.setUnidade(Unidade.valueOf(rs.getString("unidade")));
        p.setCategoria(Categoria.valueOf(rs.getString("categoria")));
        p.setPrecoCusto(rs.getBigDecimal("preco_custo"));
        p.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        p.setEstoque(rs.getBigDecimal("estoque"));
        p.setEstoqueMinimo(rs.getBigDecimal("estoque_minimo"));
        p.setAtivo(rs.getBoolean("ativo"));

        int idFornecedor = rs.getInt("id_fornecedor");
        if (idFornecedor != 0) {
            Fornecedor f = new Fornecedor();
            f.setId(idFornecedor);
            f.setRazaoSocial(rs.getString("razao_social"));
            f.setNomeFantasia(rs.getString("nome_fantasia"));
            p.setFornecedor(f);
        }
        return p;
    }

    // o fornecedor é opcional: se não tiver, grava NULL
    private void preencherFornecedor(PreparedStatement ps, int posicao, Produto p) throws SQLException {
        if (p.getFornecedor() == null || p.getFornecedor().getId() == 0) {
            ps.setNull(posicao, Types.INTEGER);
        } else {
            ps.setInt(posicao, p.getFornecedor().getId());
        }
    }
}
