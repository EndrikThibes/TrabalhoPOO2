package erp;

import erp.util.ConnectionFactory;
import erp.util.Empresa;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada do sistema. Confere a conexão com o banco e abre a primeira tela.
 */
public class Main {

    public static void main(String[] args) {
        try {
            // Nimbus: visual padrão que o NetBeans também usa nos JFrame Form
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // se não der, segue com o visual padrão do Java
        }

        SwingUtilities.invokeLater(() -> {
            if (!ConnectionFactory.testarConexao()) {
                JOptionPane.showMessageDialog(null,
                        "Não foi possível conectar ao MySQL.\n"
                        + "1. Ligue o MySQL (XAMPP ou MySQL Server).\n"
                        + "2. Rode o arquivo banco/script.sql.\n"
                        + "3. Confira usuário e senha em src/main/resources/db.properties.",
                        Empresa.NOME_SISTEMA, JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            // A tela de login entra na etapa 2.
            JOptionPane.showMessageDialog(null,
                    "Conexão com o banco OK.\nAs telas chegam na próxima etapa.",
                    Empresa.NOME_SISTEMA, JOptionPane.INFORMATION_MESSAGE);
        });
    }
}
