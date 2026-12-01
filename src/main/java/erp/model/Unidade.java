package erp.model;

public enum Unidade {
    UN("Unidade"),
    KG("Quilograma"),
    M("Metro"),
    M2("Metro quadrado"),
    M3("Metro cúbico"),
    SC("Saco"),
    L("Litro"),
    CX("Caixa"),
    PC("Peça"),
    MIL("Milheiro");

    private final String descricao;

    Unidade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return name() + " - " + descricao;
    }
}
