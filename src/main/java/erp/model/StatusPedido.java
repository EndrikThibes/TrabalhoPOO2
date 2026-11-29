package erp.model;

public enum StatusPedido {
    /** Pedido gravado, estoque já baixado, aguardando nota. */
    ABERTO("Aberto"),
    /** Nota fiscal emitida. */
    FATURADO("Faturado"),
    /** Pedido cancelado, estoque devolvido. */
    CANCELADO("Cancelado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
