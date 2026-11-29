package erp.exception;

/**
 * Erro de regra de negócio ou de preenchimento (campo obrigatório, CPF inválido...).
 * É checked: quem chama o controller é obrigado a tratar e mostrar a mensagem.
 */
public class ValidacaoException extends Exception {

    private final String campo;

    public ValidacaoException(String mensagem) {
        this(mensagem, null);
    }

    public ValidacaoException(String mensagem, String campo) {
        super(mensagem);
        this.campo = campo;
    }

    /** Nome do campo com problema, para a tela poder dar foco nele (pode ser null). */
    public String getCampo() {
        return campo;
    }
}
