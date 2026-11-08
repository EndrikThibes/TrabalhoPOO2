package erp.model;

public enum StatusNota {
    EMITIDA("Emitida"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusNota(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
