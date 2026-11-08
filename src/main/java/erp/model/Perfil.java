package erp.model;

public enum Perfil {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
