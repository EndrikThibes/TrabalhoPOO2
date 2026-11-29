package erp.view;

import erp.controller.LoginController;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.model.Usuario;
import erp.util.Empresa;

/**
 * Tela de login: confere usuário e senha na tabela usuario.
 * Usuários de exemplo: admin/admin e vendedor/1234.
 */
public class TelaLogin extends javax.swing.JDialog {

    private final LoginController controller = new LoginController();
    private Usuario usuarioAutenticado;

    public TelaLogin(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurar();
    }

    private void configurar() {
        setTitle("Acesso - " + Empresa.NOME_SISTEMA);
        lblSistema.setText(Empresa.NOME_SISTEMA);
        lblLoja.setText(Empresa.NOME_LOJA);
        Logo.aplicar(lblLogo, 64);
        Logo.aplicarIconeJanela(this);
        getRootPane().setDefaultButton(btnEntrar);
    }

    /** Usuário que entrou, ou null se a tela foi fechada sem login. */
    public Usuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }

    private void entrar() {
        try {
            usuarioAutenticado = controller.autenticar(txtUsuario.getText(), txtSenha.getPassword());
            dispose();
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            if ("fechar".equals(e.getCampo())) {
                dispose();
            } else if ("usuario".equals(e.getCampo())) {
                txtUsuario.requestFocus();
            } else {
                txtSenha.setText("");
                txtSenha.requestFocus();
            }
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    /**
     * Método criado pelo editor visual do NetBeans (aba Design).
     * Não mexer aqui no código: ele é gerado de novo toda vez que a tela muda.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPrincipal = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblSistema = new javax.swing.JLabel();
        lblLoja = new javax.swing.JLabel();
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblSenha = new javax.swing.JLabel();
        txtSenha = new javax.swing.JPasswordField();
        btnEntrar = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Acesso ao sistema");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(420, 300));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblLogo.setText("");
        pnlPrincipal.add(lblLogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 64, 64));

        lblSistema.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblSistema.setText("E.D.E Sistema");
        pnlPrincipal.add(lblSistema, new org.netbeans.lib.awtextra.AbsoluteConstraints(105, 24, 290, -1));

        lblLoja.setText("JC Materiais de Construção");
        pnlPrincipal.add(lblLoja, new org.netbeans.lib.awtextra.AbsoluteConstraints(107, 60, 290, -1));

        lblUsuario.setText("Usuário");
        pnlPrincipal.add(lblUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 105, -1, -1));

        pnlPrincipal.add(txtUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 125, 360, 30));

        lblSenha.setText("Senha");
        pnlPrincipal.add(lblSenha, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 165, -1, -1));

        txtSenha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSenhaActionPerformed(evt);
            }
        });
        pnlPrincipal.add(txtSenha, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 185, 360, 30));

        btnEntrar.setText("Entrar");
        btnEntrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEntrarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnEntrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 240, 95, 32));

        btnSair.setText("Sair");
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnSair, new org.netbeans.lib.awtextra.AbsoluteConstraints(295, 240, 95, 32));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtSenhaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSenhaActionPerformed
        entrar();
    }//GEN-LAST:event_txtSenhaActionPerformed

    private void btnEntrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEntrarActionPerformed
        entrar();
    }//GEN-LAST:event_btnEntrarActionPerformed

    private void btnSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSairActionPerformed
        usuarioAutenticado = null;
        dispose();
    }//GEN-LAST:event_btnSairActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEntrar;
    private javax.swing.JButton btnSair;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblLoja;
    private javax.swing.JLabel lblSenha;
    private javax.swing.JLabel lblSistema;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JPasswordField txtSenha;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
