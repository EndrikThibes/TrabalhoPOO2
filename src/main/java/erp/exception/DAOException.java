package erp.exception;

/**
 * Erro de acesso ao banco. Embrulha a SQLException numa exceção não checada
 * com uma mensagem que pode ser mostrada ao usuário.
 */
public class DAOException extends RuntimeException {

    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public DAOException(String mensagem) {
        super(mensagem);
    }
}
