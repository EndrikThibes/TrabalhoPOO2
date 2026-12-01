package erp.impressao;

import erp.model.Imprimivel;

public interface Impressora {

    String getNome();

    String imprimir(Imprimivel documento) throws ImpressaoException;
}
