package erp.impressao;

import erp.model.Imprimivel;

/**
 * Abstração da impressora. Hoje só existe a simulada, mas uma impressora
 * térmica de verdade poderia implementar esta mesma interface.
 */
public interface Impressora {

    String getNome();

    // envia o documento para impressão e retorna onde ele foi parar (ex.: caminho do arquivo)
    String imprimir(Imprimivel documento) throws ImpressaoException;
}
