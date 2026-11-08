package erp.model;

public enum FormaPagamento {
    DINHEIRO("Dinheiro", false),
    PIX("PIX", false),
    CARTAO_DEBITO("Cartão de débito", false),
    CARTAO_CREDITO("Cartão de crédito", false),
    CREDIARIO("Crediário (a prazo)", true);

    private final String descricao;
    private final boolean aPrazo;

    FormaPagamento(String descricao, boolean aPrazo) {
        this.descricao = descricao;
        this.aPrazo = aPrazo;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Indica se a venda gera parcelas em contas a receber. */
    public boolean isAPrazo() {
        return aPrazo;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
