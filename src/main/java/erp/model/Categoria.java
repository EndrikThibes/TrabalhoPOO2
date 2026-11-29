package erp.model;

/**
 * Categorias de produtos da loja. Ficam como enum (gravadas como texto no banco)
 * para não precisar de uma tabela auxiliar.
 */
public enum Categoria {
    BASICO("Básico (areia, brita, tijolo)"),
    CIMENTO_ARGAMASSA("Cimento e argamassa"),
    HIDRAULICA("Hidráulica"),
    ELETRICA("Elétrica"),
    TINTAS("Tintas e acessórios"),
    FERRAMENTAS("Ferramentas"),
    MADEIRA("Madeira"),
    FERRAGENS("Ferragens"),
    PISOS_REVESTIMENTOS("Pisos e revestimentos"),
    LOUCAS_METAIS("Louças e metais");

    private final String descricao;

    Categoria(String descricao) {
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
