package erp.view;

import erp.controller.ClienteController;
import erp.controller.ProdutoController;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.model.Cliente;
import erp.model.Endereco;
import erp.model.TipoPessoa;
import erp.util.Estados;
import erp.util.Formatador;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Cadastro de clientes (pessoa física ou jurídica) com endereço e limite de crédito.
 */
public class CadastroCliente extends javax.swing.JDialog {

    private final ClienteController controller = new ClienteController();
    private Cliente cliente = new Cliente();

    public CadastroCliente(java.awt.Frame parent, boolean modal, Integer idCliente) {
        super(parent, modal);
        initComponents();
        configurar();
        if (idCliente != null) {
            carregar(idCliente);
        } else {
            limpar();
        }
    }

    private void configurar() {
        for (String uf : Estados.UFS) {
            cbUf.addItem(uf);
        }
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Troca os rótulos conforme pessoa física ou jurídica. */
    private void atualizarTipo() {
        boolean fisica = rbFisica.isSelected();
        lblNome.setText(fisica ? "Nome do cliente" : "Razão social");
        lblDocumento.setText(fisica ? "CPF" : "CNPJ");
        lblRgIe.setText(fisica ? "RG" : "Inscrição estadual");
    }

    private void carregar(int id) {
        try {
            Cliente c = controller.buscarPorId(id);
            if (c == null) {
                Mensagens.aviso(this, "Cliente não encontrado.");
                limpar();
                return;
            }
            cliente = c;
            txtId.setText(String.valueOf(c.getId()));
            rbFisica.setSelected(c.getTipoPessoa() == TipoPessoa.FISICA);
            rbJuridica.setSelected(c.getTipoPessoa() == TipoPessoa.JURIDICA);
            atualizarTipo();
            chkAtivo.setSelected(c.isAtivo());
            txtDataCadastro.setText(Formatador.data(c.getDataCadastro()));
            txtNome.setText(c.getNome());
            txtDocumento.setText(c.getCpfCnpj());
            txtRgIe.setText(nulo(c.getRgIe()));
            txtTelefone.setText(nulo(c.getTelefone()));
            txtLimite.setText(Formatador.decimal(c.getLimiteCredito()));
            txtEmail.setText(nulo(c.getEmail()));
            mostrarEndereco(c.getEndereco());
            btnExcluir.setEnabled(true);
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void limpar() {
        cliente = new Cliente();
        txtId.setText("novo");
        rbFisica.setSelected(true);
        atualizarTipo();
        chkAtivo.setSelected(true);
        txtDataCadastro.setText(Formatador.data(LocalDate.now()));
        txtNome.setText("");
        txtDocumento.setText("");
        txtRgIe.setText("");
        txtTelefone.setText("");
        txtLimite.setText("0,00");
        txtEmail.setText("");
        mostrarEndereco(new Endereco());
        btnExcluir.setEnabled(false);
        txtNome.requestFocus();
    }

    private void lerCampos() throws ValidacaoException {
        cliente.setTipoPessoa(rbFisica.isSelected() ? TipoPessoa.FISICA : TipoPessoa.JURIDICA);
        cliente.setAtivo(chkAtivo.isSelected());
        cliente.setNome(txtNome.getText().trim());
        cliente.setCpfCnpj(txtDocumento.getText().trim());
        cliente.setRgIe(txtRgIe.getText().trim());
        cliente.setTelefone(txtTelefone.getText().trim());
        cliente.setEmail(txtEmail.getText().trim());
        cliente.setLimiteCredito(ProdutoController.converter(txtLimite.getText(), "Limite de crédito", "limite"));
        lerEndereco(cliente.getEndereco());
    }

    private void gravar() {
        try {
            lerCampos();
            boolean novo = cliente.getId() == 0;
            controller.salvar(cliente);
            Mensagens.info(this, novo ? "Cliente cadastrado com o número " + cliente.getId() + "." : "Cliente atualizado.");
            carregar(cliente.getId());
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            focar(e.getCampo());
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void excluir() {
        if (cliente.getId() == 0 || !Mensagens.confirmar(this, "Excluir o cliente " + cliente.getNome() + "?")) {
            return;
        }
        try {
            controller.excluir(cliente);
            Mensagens.info(this, "Cliente excluído.");
            limpar();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void focar(String campo) {
        if (campo == null) {
            return;
        }
        switch (campo) {
            case "nome":
                txtNome.requestFocus();
                break;
            case "documento":
                txtDocumento.requestFocus();
                break;
            case "email":
                txtEmail.requestFocus();
                break;
            case "cidade":
                txtCidade.requestFocus();
                break;
            default:
                txtLimite.requestFocus();
                break;
        }
    }

    private void lerEndereco(Endereco e) {
        e.setCep(txtCep.getText().trim());
        e.setLogradouro(txtLogradouro.getText().trim());
        e.setNumero(txtNumero.getText().trim());
        e.setComplemento(txtComplemento.getText().trim());
        e.setBairro(txtBairro.getText().trim());
        e.setCidade(txtCidade.getText().trim());
        e.setUf((String) cbUf.getSelectedItem());
    }

    private void mostrarEndereco(Endereco e) {
        txtCep.setText(nulo(e.getCep()));
        txtLogradouro.setText(nulo(e.getLogradouro()));
        txtNumero.setText(nulo(e.getNumero()));
        txtComplemento.setText(nulo(e.getComplemento()));
        txtBairro.setText(nulo(e.getBairro()));
        txtCidade.setText(nulo(e.getCidade()));
        cbUf.setSelectedItem(e.getUf() == null ? "SC" : e.getUf());
    }

    private static String nulo(String s) {
        return s == null ? "" : s;
    }

    /**
     * Método criado pelo editor visual do NetBeans (aba Design).
     * Não mexer aqui no código: ele é gerado de novo toda vez que a tela muda.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoTipo = new javax.swing.ButtonGroup();
        pnlPrincipal = new javax.swing.JPanel();
        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        rbFisica = new javax.swing.JRadioButton();
        rbJuridica = new javax.swing.JRadioButton();
        chkAtivo = new javax.swing.JCheckBox();
        lblDataCadastro = new javax.swing.JLabel();
        txtDataCadastro = new javax.swing.JTextField();
        lblNome = new javax.swing.JLabel();
        txtNome = new javax.swing.JTextField();
        lblDocumento = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        lblRgIe = new javax.swing.JLabel();
        txtRgIe = new javax.swing.JTextField();
        lblTelefone = new javax.swing.JLabel();
        txtTelefone = new javax.swing.JTextField();
        lblLimite = new javax.swing.JLabel();
        txtLimite = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        pnlEndereco = new javax.swing.JPanel();
        lblCep = new javax.swing.JLabel();
        txtCep = new javax.swing.JTextField();
        lblLogradouro = new javax.swing.JLabel();
        txtLogradouro = new javax.swing.JTextField();
        lblNumero = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        lblComplemento = new javax.swing.JLabel();
        txtComplemento = new javax.swing.JTextField();
        lblBairro = new javax.swing.JLabel();
        txtBairro = new javax.swing.JTextField();
        lblCidade = new javax.swing.JLabel();
        txtCidade = new javax.swing.JTextField();
        lblUf = new javax.swing.JLabel();
        cbUf = new javax.swing.JComboBox<>();
        lblAviso = new javax.swing.JLabel();
        btnGravar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        btnLimpar = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Cadastro de clientes");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(760, 470));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblId.setText("Cadastro");
        pnlPrincipal.add(lblId, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        txtId.setEditable(false);
        txtId.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 35, 80, 28));

        lblTipo.setText("Tipo de pessoa");
        pnlPrincipal.add(lblTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 15, -1, -1));

        grupoTipo.add(rbFisica);
        rbFisica.setSelected(true);
        rbFisica.setText("Física");
        rbFisica.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbFisicaActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbFisica, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 37, -1, -1));

        grupoTipo.add(rbJuridica);
        rbJuridica.setText("Jurídica");
        rbJuridica.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbJuridicaActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbJuridica, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 37, -1, -1));

        chkAtivo.setSelected(true);
        chkAtivo.setText("Ativo");
        pnlPrincipal.add(chkAtivo, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 37, -1, -1));

        lblDataCadastro.setText("Data de cadastro");
        pnlPrincipal.add(lblDataCadastro, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 15, -1, -1));

        txtDataCadastro.setEditable(false);
        pnlPrincipal.add(txtDataCadastro, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 35, 145, 28));

        lblNome.setForeground(new java.awt.Color(204, 0, 0));
        lblNome.setText("Nome do cliente");
        pnlPrincipal.add(lblNome, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 72, -1, -1));

        pnlPrincipal.add(txtNome, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 92, 730, 28));

        lblDocumento.setForeground(new java.awt.Color(204, 0, 0));
        lblDocumento.setText("CPF");
        pnlPrincipal.add(lblDocumento, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 129, -1, -1));

        txtDocumento.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtDocumentoFocusLost(evt);
            }
        });
        pnlPrincipal.add(txtDocumento, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 149, 180, 28));

        lblRgIe.setText("RG");
        pnlPrincipal.add(lblRgIe, new org.netbeans.lib.awtextra.AbsoluteConstraints(205, 129, -1, -1));

        pnlPrincipal.add(txtRgIe, new org.netbeans.lib.awtextra.AbsoluteConstraints(205, 149, 150, 28));

        lblTelefone.setText("Telefone");
        pnlPrincipal.add(lblTelefone, new org.netbeans.lib.awtextra.AbsoluteConstraints(365, 129, -1, -1));

        pnlPrincipal.add(txtTelefone, new org.netbeans.lib.awtextra.AbsoluteConstraints(365, 149, 150, 28));

        lblLimite.setText("Limite de crédito (R$)");
        pnlPrincipal.add(lblLimite, new org.netbeans.lib.awtextra.AbsoluteConstraints(525, 129, -1, -1));

        txtLimite.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtLimite, new org.netbeans.lib.awtextra.AbsoluteConstraints(525, 149, 220, 28));

        lblEmail.setText("E-mail");
        pnlPrincipal.add(lblEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 186, -1, -1));

        pnlPrincipal.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 206, 730, 28));

        pnlEndereco.setBorder(javax.swing.BorderFactory.createTitledBorder("Endereço"));
        pnlEndereco.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCep.setText("CEP");
        pnlEndereco.add(lblCep, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 22, -1, -1));

        pnlEndereco.add(txtCep, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 42, 100, 28));

        lblLogradouro.setText("Logradouro (rua, avenida)");
        pnlEndereco.add(lblLogradouro, new org.netbeans.lib.awtextra.AbsoluteConstraints(122, 22, -1, -1));

        pnlEndereco.add(txtLogradouro, new org.netbeans.lib.awtextra.AbsoluteConstraints(122, 42, 450, 28));

        lblNumero.setText("Número");
        pnlEndereco.add(lblNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(582, 22, -1, -1));

        pnlEndereco.add(txtNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(582, 42, 143, 28));

        lblComplemento.setText("Complemento");
        pnlEndereco.add(lblComplemento, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 77, -1, -1));

        pnlEndereco.add(txtComplemento, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 97, 170, 28));

        lblBairro.setText("Bairro");
        pnlEndereco.add(lblBairro, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 77, -1, -1));

        pnlEndereco.add(txtBairro, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 97, 210, 28));

        lblCidade.setForeground(new java.awt.Color(204, 0, 0));
        lblCidade.setText("Cidade");
        pnlEndereco.add(lblCidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(412, 77, -1, -1));

        pnlEndereco.add(txtCidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(412, 97, 240, 28));

        lblUf.setText("UF");
        pnlEndereco.add(lblUf, new org.netbeans.lib.awtextra.AbsoluteConstraints(662, 77, -1, -1));

        pnlEndereco.add(cbUf, new org.netbeans.lib.awtextra.AbsoluteConstraints(662, 97, 63, 28));

        pnlPrincipal.add(pnlEndereco, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 245, 740, 140));

        lblAviso.setText("Campos em vermelho são obrigatórios. O CPF/CNPJ é conferido pelos dígitos verificadores.");
        lblAviso.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblAviso, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 395, 730, -1));

        btnGravar.setText("Gravar");
        btnGravar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGravarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnGravar, new org.netbeans.lib.awtextra.AbsoluteConstraints(335, 422, 100, 34));

        btnExcluir.setText("Excluir");
        btnExcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcluirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnExcluir, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 422, 100, 34));

        btnLimpar.setText("Limpar");
        btnLimpar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnLimpar, new org.netbeans.lib.awtextra.AbsoluteConstraints(545, 422, 100, 34));

        btnSair.setText("Sair");
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnSair, new org.netbeans.lib.awtextra.AbsoluteConstraints(650, 422, 100, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void rbFisicaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbFisicaActionPerformed
        atualizarTipo();
    }//GEN-LAST:event_rbFisicaActionPerformed

    private void rbJuridicaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbJuridicaActionPerformed
        atualizarTipo();
    }//GEN-LAST:event_rbJuridicaActionPerformed

    private void txtDocumentoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDocumentoFocusLost
        txtDocumento.setText(Formatador.documento(txtDocumento.getText().trim()));
    }//GEN-LAST:event_txtDocumentoFocusLost

    private void btnGravarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGravarActionPerformed
        gravar();
    }//GEN-LAST:event_btnGravarActionPerformed

    private void btnExcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcluirActionPerformed
        excluir();
    }//GEN-LAST:event_btnExcluirActionPerformed

    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparActionPerformed
        limpar();
    }//GEN-LAST:event_btnLimparActionPerformed

    private void btnSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSairActionPerformed
        dispose();
    }//GEN-LAST:event_btnSairActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExcluir;
    private javax.swing.JButton btnGravar;
    private javax.swing.JButton btnLimpar;
    private javax.swing.JButton btnSair;
    private javax.swing.JComboBox<String> cbUf;
    private javax.swing.JCheckBox chkAtivo;
    private javax.swing.ButtonGroup grupoTipo;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblBairro;
    private javax.swing.JLabel lblCep;
    private javax.swing.JLabel lblCidade;
    private javax.swing.JLabel lblComplemento;
    private javax.swing.JLabel lblDataCadastro;
    private javax.swing.JLabel lblDocumento;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblLimite;
    private javax.swing.JLabel lblLogradouro;
    private javax.swing.JLabel lblNome;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblRgIe;
    private javax.swing.JLabel lblTelefone;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblUf;
    private javax.swing.JPanel pnlEndereco;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JRadioButton rbFisica;
    private javax.swing.JRadioButton rbJuridica;
    private javax.swing.JTextField txtBairro;
    private javax.swing.JTextField txtCep;
    private javax.swing.JTextField txtCidade;
    private javax.swing.JTextField txtComplemento;
    private javax.swing.JTextField txtDataCadastro;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtLimite;
    private javax.swing.JTextField txtLogradouro;
    private javax.swing.JTextField txtNome;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtRgIe;
    private javax.swing.JTextField txtTelefone;
    // End of variables declaration//GEN-END:variables
}
