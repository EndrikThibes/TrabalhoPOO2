package erp.impressao;

public class ImpressaoException extends Exception {

    public ImpressaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
