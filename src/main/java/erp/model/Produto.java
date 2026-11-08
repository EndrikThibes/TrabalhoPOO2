package erp.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Produto implements Comparable<Produto> {

    private int id;
    private String codigo;
    private String descricao;
    private Unidade unidade = Unidade.UN;
    private Categoria categoria = Categoria.BASICO;
    private Fornecedor fornecedor;
    private BigDecimal precoCusto = BigDecimal.ZERO;
    private BigDecimal precoVenda = BigDecimal.ZERO;
    private BigDecimal estoque = BigDecimal.ZERO;
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;
    private boolean ativo = true;

    /** Markup em %: quanto o preço de venda está acima do custo. */
    public BigDecimal calcularMarkup() {
        if (precoCusto == null || precoCusto.signum() == 0 || precoVenda == null) {
            return BigDecimal.ZERO;
        }
        return precoVenda.subtract(precoCusto)
                .multiply(BigDecimal.valueOf(100))
                .divide(precoCusto, 2, RoundingMode.HALF_UP);
    }

    /** Preço de venda sugerido a partir do custo e de um markup em %. */
    public static BigDecimal precoPorMarkup(BigDecimal custo, BigDecimal markupPercentual) {
        BigDecimal fator = BigDecimal.ONE.add(markupPercentual.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        return custo.multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isEstoqueBaixo() {
        return estoque.compareTo(estoqueMinimo) <= 0;
    }

    public boolean temEstoque(BigDecimal quantidade) {
        return estoque.compareTo(quantidade) >= 0;
    }

    /** Ordem natural: descrição em ordem alfabética. */
    @Override
    public int compareTo(Produto outro) {
        return String.CASE_INSENSITIVE_ORDER.compare(descricao, outro.descricao);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Unidade getUnidade() { return unidade; }
    public void setUnidade(Unidade unidade) { this.unidade = unidade; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Fornecedor getFornecedor() { return fornecedor; }
    public void setFornecedor(Fornecedor fornecedor) { this.fornecedor = fornecedor; }
    public BigDecimal getPrecoCusto() { return precoCusto; }
    public void setPrecoCusto(BigDecimal precoCusto) { this.precoCusto = precoCusto; }
    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }
    public BigDecimal getEstoque() { return estoque; }
    public void setEstoque(BigDecimal estoque) { this.estoque = estoque; }
    public BigDecimal getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(BigDecimal estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produto)) {
            return false;
        }
        Produto outro = (Produto) o;
        return id != 0 ? id == outro.id : Objects.equals(codigo, outro.codigo);
    }

    @Override
    public int hashCode() {
        return id != 0 ? Integer.hashCode(id) : Objects.hashCode(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + descricao;
    }
}
