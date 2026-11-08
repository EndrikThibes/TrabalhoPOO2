package erp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Recebimento de mercadoria de um fornecedor (soma no estoque). */
public class EntradaEstoque {

    private int id;
    private Produto produto;
    private Fornecedor fornecedor;
    private BigDecimal quantidade = BigDecimal.ZERO;
    private BigDecimal custoUnitario = BigDecimal.ZERO;
    private LocalDateTime data = LocalDateTime.now();

    public BigDecimal getValorTotal() {
        return quantidade.multiply(custoUnitario);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public Fornecedor getFornecedor() { return fornecedor; }
    public void setFornecedor(Fornecedor fornecedor) { this.fornecedor = fornecedor; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public BigDecimal getCustoUnitario() { return custoUnitario; }
    public void setCustoUnitario(BigDecimal custoUnitario) { this.custoUnitario = custoUnitario; }
    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
}
