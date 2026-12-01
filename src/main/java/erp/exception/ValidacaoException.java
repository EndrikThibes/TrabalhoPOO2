package erp.exception;

public class ValidacaoException extends Exception {

    private final String campo;

    public ValidacaoException(String mensagem) {
        this(mensagem, null);
    }

    public ValidacaoException(String mensagem, String campo) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
