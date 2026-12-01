package erp;

import erp.util.ConnectionFactory;
import erp.view.TelaLogin;
import erp.view.TelaPrincipal;
import erp.util.Empresa;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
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
            abrirLogin();
        });
    }

    public static void abrirLogin() {
        TelaLogin login = new TelaLogin(null, true);
        login.setVisible(true);
        if (login.getUsuarioAutenticado() != null) {
            new TelaPrincipal().setVisible(true);
        } else {
            System.exit(0);
        }
    }
}
