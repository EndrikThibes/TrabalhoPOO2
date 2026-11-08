package erp.model;

public enum TipoPessoa {
    FISICA('F', "Pessoa física", "CPF"),
    JURIDICA('J', "Pessoa jurídica", "CNPJ");

    private final char codigo;
    private final String descricao;
    private final String documento;

    TipoPessoa(char codigo, String descricao, String documento) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.documento = documento;
    }

    public char getCodigo() {
        return codigo;
    }

    public String getDocumento() {
        return documento;
    }

    /** Converte o código gravado no banco ('F' ou 'J') para o enum. */
    public static TipoPessoa porCodigo(char codigo) {
        for (TipoPessoa t : values()) {
            if (t.codigo == Character.toUpperCase(codigo)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de pessoa inválido: " + codigo);
    }

    @Override
    public String toString() {
        return descricao;
    }
}
