package erp.util;

/**
 * Dados fixos da loja (cliente do projeto) e do sistema.
 * Ficam centralizados aqui para aparecerem iguais no título, na nota e nos relatórios.
 */
public final class Empresa {

    public static final String NOME_SISTEMA = "E.D.E Sistema";
    public static final String VERSAO = "1.0";

    public static final String NOME_LOJA = "JC Materiais de Construção";
    public static final String PROPRIETARIO = "Clodoaldo Vitorino Pereira";
    // Dados fictícios só para a nota simulada; troque pelos reais se o cliente quiser.
    public static final String CNPJ_LOJA = "12.345.678/0001-95";
    public static final String ENDERECO_LOJA = "Rua Principal, 100 - Centro";

    private Empresa() {
        // classe utilitária: não deve ser instanciada
    }
}
