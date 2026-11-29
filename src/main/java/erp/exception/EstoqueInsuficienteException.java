package erp.exception;

import erp.model.Produto;
import java.math.BigDecimal;

/** Lançada quando a venda pede mais do que existe em estoque. */
public class EstoqueInsuficienteException extends ValidacaoException {

    private final Produto produto;
    private final BigDecimal solicitado;

    public EstoqueInsuficienteException(Produto produto, BigDecimal solicitado) {
        super("Estoque insuficiente para " + produto.getDescricao()
                + ". Disponível: " + produto.getEstoque().stripTrailingZeros().toPlainString()
                + " " + produto.getUnidade().name()
                + ", solicitado: " + solicitado.stripTrailingZeros().toPlainString(), "quantidade");
        this.produto = produto;
        this.solicitado = solicitado;
    }

    public Produto getProduto() {
        return produto;
    }

    public BigDecimal getSolicitado() {
        return solicitado;
    }
}
