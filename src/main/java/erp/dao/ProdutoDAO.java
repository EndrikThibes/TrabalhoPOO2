package erp.dao;

import erp.model.Categoria;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.model.Unidade;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProdutoDAO extends AbstractDAO<Produto> {

    @Override
    protected String getTabela() {
        return "produto";
    }

    @Override
    protected String getSelectBase() {
        return "SELECT t.*, f.razao_social AS forn_razao, f.nome_fantasia AS forn_fantasia "
                + "FROM produto t LEFT JOIN fornecedor f ON f.id = t.id_fornecedor";
    }

    @Override
    protected String getOrdenacao() {
        return "t.descricao";
    }

    @Override
    protected Produto mapear(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setDescricao(rs.getString("descricao"));
        p.setUnidade(getEnum(rs, "unidade", Unidade.class));
        p.setCategoria(getEnum(rs, "categoria", Categoria.class));
        int idFornecedor = rs.getInt("id_fornecedor");
        if (!rs.wasNull()) {
            Fornecedor f = new Fornecedor();
            f.setId(idFornecedor);
            f.setRazaoSocial(rs.getString("forn_razao"));
            f.setNomeFantasia(rs.getString("forn_fantasia"));
            p.setFornecedor(f);
        }
        p.setPrecoCusto(rs.getBigDecimal("preco_custo"));
        p.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        p.setEstoque(rs.getBigDecimal("estoque"));
        p.setEstoqueMinimo(rs.getBigDecimal("estoque_minimo"));
        p.setAtivo(rs.getBoolean("ativo"));
        return p;
    }

    @Override
    public void inserir(Produto p) {
        int id = inserirRetornandoId("INSERT INTO produto (codigo, descricao, unidade, categoria, id_fornecedor, "
                + "preco_custo, preco_venda, estoque, estoque_minimo, ativo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                p.getCodigo(), p.getDescricao(), p.getUnidade(), p.getCategoria(), idFornecedor(p),
                p.getPrecoCusto(), p.getPrecoVenda(), p.getEstoque(), p.getEstoqueMinimo(), p.isAtivo());
        p.setId(id);
    }

    /** Atualiza o cadastro. O estoque não muda aqui: só por venda, entrada ou ajustarEstoque. */
    @Override
    public void atualizar(Produto p) {
        executar("UPDATE produto SET codigo = ?, descricao = ?, unidade = ?, categoria = ?, id_fornecedor = ?, "
                + "preco_custo = ?, preco_venda = ?, estoque_minimo = ?, ativo = ? WHERE id = ?",
                p.getCodigo(), p.getDescricao(), p.getUnidade(), p.getCategoria(), idFornecedor(p),
                p.getPrecoCusto(), p.getPrecoVenda(), p.getEstoqueMinimo(), p.isAtivo(), p.getId());
    }

    /** Ajuste manual de estoque (inventário). */
    public void ajustarEstoque(int idProduto, java.math.BigDecimal novoEstoque) {
        executar("UPDATE produto SET estoque = ? WHERE id = ?", novoEstoque, idProduto);
    }

    private static Integer idFornecedor(Produto p) {
        return p.getFornecedor() == null || p.getFornecedor().getId() == 0 ? null : p.getFornecedor().getId();
    }

    public Produto buscarPorCodigo(String codigo) {
        List<Produto> lista = consultar(getSelectBase() + " WHERE t.codigo = ?", codigo.trim());
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<Produto> buscarPorDescricao(String texto, boolean incluirInativos) {
        return consultar(getSelectBase() + " WHERE t.descricao LIKE ?" + (incluirInativos ? "" : " AND t.ativo = TRUE")
                + " ORDER BY t.descricao", "%" + texto.trim() + "%");
    }

    public List<Produto> buscarPorCodigoParcial(String codigo, boolean incluirInativos) {
        return consultar(getSelectBase() + " WHERE t.codigo LIKE ?" + (incluirInativos ? "" : " AND t.ativo = TRUE")
                + " ORDER BY t.codigo", codigo.trim() + "%");
    }

    public List<Produto> listarPorCategoria(Categoria categoria, boolean incluirInativos) {
        return consultar(getSelectBase() + " WHERE t.categoria = ?" + (incluirInativos ? "" : " AND t.ativo = TRUE")
                + " ORDER BY t.descricao", categoria);
    }

    public List<Produto> listarAtivos() {
        return consultar(getSelectBase() + " WHERE t.ativo = TRUE ORDER BY t.descricao");
    }

    /** Produtos ativos com estoque igual ou abaixo do mínimo. */
    public List<Produto> listarEstoqueBaixo() {
        return consultar(getSelectBase() + " WHERE t.ativo = TRUE AND t.estoque <= t.estoque_minimo "
                + "ORDER BY t.categoria, t.descricao");
    }

    public boolean existeCodigo(String codigo, int ignorarId) {
        return !consultar(getSelectBase() + " WHERE t.codigo = ? AND t.id <> ?", codigo.trim(), ignorarId).isEmpty();
    }
}
