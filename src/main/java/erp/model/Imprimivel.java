package erp.model;

/**
 * Qualquer documento que pode ser enviado para a impressora (pedido, nota fiscal).
 * A impressora não precisa saber qual documento é: usa polimorfismo.
 */
public interface Imprimivel {

    /** Título curto do documento, usado no nome do arquivo e na janela de impressão. */
    String getTituloImpressao();

    /** Texto do documento já formatado para uma impressora de cupom (48 colunas). */
    String gerarTextoImpressao();
}
