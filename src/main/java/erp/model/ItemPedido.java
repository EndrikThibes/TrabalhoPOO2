package erp.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ItemPedido {

    private int id;
    private Produto produto;
    private BigDecimal quantidade = BigDecimal.ONE;
    private BigDecimal precoUnitario = BigDecimal.ZERO;
    /** Desconto do item em %. */
    private BigDecimal percentualDesconto = BigDecimal.ZERO;

    public ItemPedido() {
    }

    public ItemPedido(Produto produto, BigDecimal quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = produto.getPrecoVenda();
    }

    /** quantidade x preço, menos o desconto do item. */
    public BigDecimal getSubtotal() {
        BigDecimal bruto = quantidade.multiply(precoUnitario);
        BigDecimal desconto = bruto.multiply(percentualDesconto)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return bruto.subtract(desconto).setScale(2, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
    public BigDecimal getPercentualDesconto() { return percentualDesconto; }
    public void setPercentualDesconto(BigDecimal percentualDesconto) { this.percentualDesconto = percentualDesconto; }
}
