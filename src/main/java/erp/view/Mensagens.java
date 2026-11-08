package erp.view;

import erp.exception.ValidacaoException;
import erp.util.Empresa;
import java.awt.Component;
import javax.swing.JOptionPane;

/** Caixas de mensagem padronizadas usadas por todas as telas. */
public final class Mensagens {

    private Mensagens() {
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, Empresa.NOME_SISTEMA, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, Empresa.NOME_SISTEMA, JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, Empresa.NOME_SISTEMA, JOptionPane.ERROR_MESSAGE);
    }

    /** Erro de validação é aviso (o usuário corrige); qualquer outro é erro. */
    public static void erro(Component pai, Exception e) {
        if (e instanceof ValidacaoException) {
            aviso(pai, e.getMessage());
        } else {
            erro(pai, e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    public static boolean confirmar(Component pai, String pergunta) {
        return JOptionPane.showConfirmDialog(pai, pergunta, Empresa.NOME_SISTEMA,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void emBreve(Component pai, String tela) {
        info(pai, "A tela \"" + tela + "\" entra numa próxima etapa do projeto.");
    }
}
