package erp.view;

import erp.controller.FornecedorController;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.model.Endereco;
import erp.model.Fornecedor;
import erp.util.Estados;
import erp.util.Formatador;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Fornecedores: consulta e cadastro na mesma janela, separados em abas (JTabbedPane).
 * Dois cliques na tabela abrem o fornecedor na aba Cadastro.
 */
public class TelaFornecedores extends javax.swing.JDialog {

    private final FornecedorController controller = new FornecedorController();
    private List<Fornecedor> todos = new ArrayList<>();
    private List<Fornecedor> exibidos = new ArrayList<>();
    private Fornecedor fornecedor = new Fornecedor();

    public TelaFornecedores(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurar();
        carregarLista();
        limpar();
        abas.setSelectedIndex(0);
    }

    private void configurar() {
        for (String uf : Estados.UFS) {
            cbUf.addItem(uf);
        }
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        // Excluir só faz sentido na aba Cadastro
        abas.addChangeListener(e -> btnExcluir.setEnabled(abas.getSelectedIndex() == 1 && fornecedor.getId() != 0));
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void carregarLista() {
        try {
            todos = controller.listarTodos();
            filtrar();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void filtrar() {
        exibidos = controller.filtrar(todos, txtPesquisa.getText(), chkInativos.isSelected());
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        for (Fornecedor f : exibidos) {
            Endereco e = f.getEndereco();
            modelo.addRow(new Object[]{
                f.getId(), f.getRazaoSocial(), f.getNomeFantasia(), f.getCpfCnpj(), f.getTelefone(),
                e.getCidade() == null ? "" : e.getCidade() + "/" + nulo(e.getUf())
            });
        }
        lblTotal.setText(exibidos.size() + (exibidos.size() == 1 ? " fornecedor" : " fornecedores"));
    }

    private void abrirSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione um fornecedor na tabela.");
            return;
        }
        mostrar(exibidos.get(tabela.convertRowIndexToModel(linha)).getId());
        abas.setSelectedIndex(1);
    }

    private void mostrar(int id) {
        try {
            Fornecedor f = controller.buscarPorId(id);
            if (f == null) {
                return;
            }
            fornecedor = f;
            txtId.setText(String.valueOf(f.getId()));
            chkAtivo.setSelected(f.isAtivo());
            txtRazao.setText(f.getRazaoSocial());
            txtFantasia.setText(nulo(f.getNomeFantasia()));
            txtCnpj.setText(f.getCpfCnpj());
            txtIe.setText(nulo(f.getInscricaoEstadual()));
            txtTelefone.setText(nulo(f.getTelefone()));
            txtContato.setText(nulo(f.getContato()));
            txtEmail.setText(nulo(f.getEmail()));
            mostrarEndereco(f.getEndereco());
            btnExcluir.setEnabled(true);
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void limpar() {
        fornecedor = new Fornecedor();
        txtId.setText("novo");
        chkAtivo.setSelected(true);
        txtRazao.setText("");
        txtFantasia.setText("");
        txtCnpj.setText("");
        txtIe.setText("");
        txtTelefone.setText("");
        txtContato.setText("");
        txtEmail.setText("");
        mostrarEndereco(new Endereco());
        btnExcluir.setEnabled(false);
    }

    private void gravar() {
        try {
            fornecedor.setAtivo(chkAtivo.isSelected());
            fornecedor.setRazaoSocial(txtRazao.getText().trim());
            fornecedor.setNomeFantasia(txtFantasia.getText().trim());
            fornecedor.setCpfCnpj(txtCnpj.getText().trim());
            fornecedor.setInscricaoEstadual(txtIe.getText().trim());
            fornecedor.setTelefone(txtTelefone.getText().trim());
            fornecedor.setContato(txtContato.getText().trim());
            fornecedor.setEmail(txtEmail.getText().trim());
            lerEndereco(fornecedor.getEndereco());
            boolean novo = fornecedor.getId() == 0;
            controller.salvar(fornecedor);
            Mensagens.info(this, novo ? "Fornecedor cadastrado com o número " + fornecedor.getId() + "."
                    : "Fornecedor atualizado.");
            mostrar(fornecedor.getId());
            carregarLista();
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            switch (e.getCampo() == null ? "" : e.getCampo()) {
                case "nome":
                    txtRazao.requestFocus();
                    break;
                case "documento":
                    txtCnpj.requestFocus();
                    break;
                case "email":
                    txtEmail.requestFocus();
                    break;
                case "cidade":
                    txtCidade.requestFocus();
                    break;
                default:
                    break;
            }
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void excluir() {
        if (fornecedor.getId() == 0
                || !Mensagens.confirmar(this, "Excluir o fornecedor " + fornecedor.getRazaoSocial() + "?")) {
            return;
        }
        try {
            controller.excluir(fornecedor);
            Mensagens.info(this, "Fornecedor excluído.");
            limpar();
            carregarLista();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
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

        pnlPrincipal = new javax.swing.JPanel();
        abas = new javax.swing.JTabbedPane();
        pnlConsulta = new javax.swing.JPanel();
        lblPesquisa = new javax.swing.JLabel();
        txtPesquisa = new javax.swing.JTextField();
        chkInativos = new javax.swing.JCheckBox();
        scrollTabela = new javax.swing.JScrollPane();
        tabela = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();
        btnAbrir = new javax.swing.JButton();
        pnlCadastro = new javax.swing.JPanel();
        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        chkAtivo = new javax.swing.JCheckBox();
        lblRazao = new javax.swing.JLabel();
        txtRazao = new javax.swing.JTextField();
        lblFantasia = new javax.swing.JLabel();
        txtFantasia = new javax.swing.JTextField();
        lblCnpj = new javax.swing.JLabel();
        txtCnpj = new javax.swing.JTextField();
        lblIe = new javax.swing.JLabel();
        txtIe = new javax.swing.JTextField();
        lblTelefone = new javax.swing.JLabel();
        txtTelefone = new javax.swing.JTextField();
        lblContato = new javax.swing.JLabel();
        txtContato = new javax.swing.JTextField();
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
        btnNovo = new javax.swing.JButton();
        btnGravar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Fornecedores");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(820, 560));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());


        pnlConsulta.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblPesquisa.setText("Pesquisar");
        pnlConsulta.add(lblPesquisa, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 16, -1, -1));

        txtPesquisa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPesquisaKeyReleased(evt);
            }
        });
        pnlConsulta.add(txtPesquisa, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 10, 400, 28));

        chkInativos.setText("Listar inativos");
        chkInativos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkInativosActionPerformed(evt);
            }
        });
        pnlConsulta.add(chkInativos, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 13, -1, -1));

        tabela.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cód.", "Razão social", "Nome fantasia", "CNPJ", "Telefone", "Cidade"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelaMouseClicked(evt);
            }
        });
        scrollTabela.setViewportView(tabela);
        if (tabela.getColumnModel().getColumnCount() > 0) {
            tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
            tabela.getColumnModel().getColumn(1).setPreferredWidth(240);
            tabela.getColumnModel().getColumn(2).setPreferredWidth(150);
            tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
            tabela.getColumnModel().getColumn(4).setPreferredWidth(110);
            tabela.getColumnModel().getColumn(5).setPreferredWidth(120);
        }

        pnlConsulta.add(scrollTabela, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 775, 355));

        lblTotal.setText("0 fornecedores");
        pnlConsulta.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 420, 300, -1));

        btnAbrir.setText("Abrir cadastro");
        btnAbrir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirActionPerformed(evt);
            }
        });
        pnlConsulta.add(btnAbrir, new org.netbeans.lib.awtextra.AbsoluteConstraints(655, 413, 130, 32));

        abas.addTab("Consulta", pnlConsulta);

        pnlCadastro.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblId.setText("Cadastro");
        pnlCadastro.add(lblId, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        txtId.setEditable(false);
        txtId.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlCadastro.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 35, 80, 28));

        chkAtivo.setSelected(true);
        chkAtivo.setText("Ativo");
        pnlCadastro.add(chkAtivo, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 37, -1, -1));

        lblRazao.setForeground(new java.awt.Color(204, 0, 0));
        lblRazao.setText("Razão social");
        pnlCadastro.add(lblRazao, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 72, -1, -1));

        pnlCadastro.add(txtRazao, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 92, 450, 28));

        lblFantasia.setText("Nome fantasia");
        pnlCadastro.add(lblFantasia, new org.netbeans.lib.awtextra.AbsoluteConstraints(475, 72, -1, -1));

        pnlCadastro.add(txtFantasia, new org.netbeans.lib.awtextra.AbsoluteConstraints(475, 92, 300, 28));

        lblCnpj.setForeground(new java.awt.Color(204, 0, 0));
        lblCnpj.setText("CNPJ");
        pnlCadastro.add(lblCnpj, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 129, -1, -1));

        txtCnpj.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtCnpjFocusLost(evt);
            }
        });
        pnlCadastro.add(txtCnpj, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 149, 180, 28));

        lblIe.setText("Inscrição estadual");
        pnlCadastro.add(lblIe, new org.netbeans.lib.awtextra.AbsoluteConstraints(205, 129, -1, -1));

        pnlCadastro.add(txtIe, new org.netbeans.lib.awtextra.AbsoluteConstraints(205, 149, 150, 28));

        lblTelefone.setText("Telefone");
        pnlCadastro.add(lblTelefone, new org.netbeans.lib.awtextra.AbsoluteConstraints(365, 129, -1, -1));

        pnlCadastro.add(txtTelefone, new org.netbeans.lib.awtextra.AbsoluteConstraints(365, 149, 150, 28));

        lblContato.setText("Contato (vendedor)");
        pnlCadastro.add(lblContato, new org.netbeans.lib.awtextra.AbsoluteConstraints(525, 129, -1, -1));

        pnlCadastro.add(txtContato, new org.netbeans.lib.awtextra.AbsoluteConstraints(525, 149, 250, 28));

        lblEmail.setText("E-mail");
        pnlCadastro.add(lblEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 186, -1, -1));

        pnlCadastro.add(txtEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 206, 760, 28));

        pnlEndereco.setBorder(javax.swing.BorderFactory.createTitledBorder("Endereço"));
        pnlEndereco.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCep.setText("CEP");
        pnlEndereco.add(lblCep, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 22, -1, -1));

        pnlEndereco.add(txtCep, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 42, 100, 28));

        lblLogradouro.setText("Logradouro (rua, avenida)");
        pnlEndereco.add(lblLogradouro, new org.netbeans.lib.awtextra.AbsoluteConstraints(122, 22, -1, -1));

        pnlEndereco.add(txtLogradouro, new org.netbeans.lib.awtextra.AbsoluteConstraints(122, 42, 470, 28));

        lblNumero.setText("Número");
        pnlEndereco.add(lblNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(602, 22, -1, -1));

        pnlEndereco.add(txtNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(602, 42, 153, 28));

        lblComplemento.setText("Complemento");
        pnlEndereco.add(lblComplemento, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 77, -1, -1));

        pnlEndereco.add(txtComplemento, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 97, 170, 28));

        lblBairro.setText("Bairro");
        pnlEndereco.add(lblBairro, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 77, -1, -1));

        pnlEndereco.add(txtBairro, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 97, 210, 28));

        lblCidade.setForeground(new java.awt.Color(204, 0, 0));
        lblCidade.setText("Cidade");
        pnlEndereco.add(lblCidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(412, 77, -1, -1));

        pnlEndereco.add(txtCidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(412, 97, 250, 28));

        lblUf.setText("UF");
        pnlEndereco.add(lblUf, new org.netbeans.lib.awtextra.AbsoluteConstraints(672, 77, -1, -1));

        pnlEndereco.add(cbUf, new org.netbeans.lib.awtextra.AbsoluteConstraints(672, 97, 83, 28));

        pnlCadastro.add(pnlEndereco, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 245, 770, 140));

        lblAviso.setText("Campos em vermelho são obrigatórios.");
        lblAviso.setForeground(new java.awt.Color(110, 110, 110));
        pnlCadastro.add(lblAviso, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 400, 500, -1));

        abas.addTab("Cadastro", pnlCadastro);

        pnlPrincipal.add(abas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 800, 490));

        btnNovo.setText("Novo");
        btnNovo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNovoActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnNovo, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 512, 100, 34));

        btnGravar.setText("Gravar");
        btnGravar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGravarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnGravar, new org.netbeans.lib.awtextra.AbsoluteConstraints(495, 512, 100, 34));

        btnExcluir.setText("Excluir");
        btnExcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcluirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnExcluir, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 512, 100, 34));

        btnSair.setText("Sair");
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnSair, new org.netbeans.lib.awtextra.AbsoluteConstraints(705, 512, 100, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtPesquisaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPesquisaKeyReleased
        filtrar();
    }//GEN-LAST:event_txtPesquisaKeyReleased

    private void chkInativosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInativosActionPerformed
        filtrar();
    }//GEN-LAST:event_chkInativosActionPerformed

    private void tabelaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelaMouseClicked
        if (evt.getClickCount() == 2) {
            abrirSelecionado();
        }
    }//GEN-LAST:event_tabelaMouseClicked

    private void btnAbrirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbrirActionPerformed
        abrirSelecionado();
    }//GEN-LAST:event_btnAbrirActionPerformed

    private void txtCnpjFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCnpjFocusLost
        txtCnpj.setText(Formatador.documento(txtCnpj.getText().trim()));
    }//GEN-LAST:event_txtCnpjFocusLost

    private void btnNovoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNovoActionPerformed
        limpar();
        abas.setSelectedIndex(1);
        txtRazao.requestFocus();
    }//GEN-LAST:event_btnNovoActionPerformed

    private void btnGravarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGravarActionPerformed
        if (abas.getSelectedIndex() == 0) {
            abas.setSelectedIndex(1);
        }
        gravar();
    }//GEN-LAST:event_btnGravarActionPerformed

    private void btnExcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcluirActionPerformed
        excluir();
    }//GEN-LAST:event_btnExcluirActionPerformed

    private void btnSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSairActionPerformed
        dispose();
    }//GEN-LAST:event_btnSairActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane abas;
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnExcluir;
    private javax.swing.JButton btnGravar;
    private javax.swing.JButton btnNovo;
    private javax.swing.JButton btnSair;
    private javax.swing.JComboBox<String> cbUf;
    private javax.swing.JCheckBox chkAtivo;
    private javax.swing.JCheckBox chkInativos;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblBairro;
    private javax.swing.JLabel lblCep;
    private javax.swing.JLabel lblCidade;
    private javax.swing.JLabel lblCnpj;
    private javax.swing.JLabel lblComplemento;
    private javax.swing.JLabel lblContato;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFantasia;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblIe;
    private javax.swing.JLabel lblLogradouro;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblPesquisa;
    private javax.swing.JLabel lblRazao;
    private javax.swing.JLabel lblTelefone;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblUf;
    private javax.swing.JPanel pnlCadastro;
    private javax.swing.JPanel pnlConsulta;
    private javax.swing.JPanel pnlEndereco;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JScrollPane scrollTabela;
    private javax.swing.JTable tabela;
    private javax.swing.JTextField txtBairro;
    private javax.swing.JTextField txtCep;
    private javax.swing.JTextField txtCidade;
    private javax.swing.JTextField txtCnpj;
    private javax.swing.JTextField txtComplemento;
    private javax.swing.JTextField txtContato;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFantasia;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtIe;
    private javax.swing.JTextField txtLogradouro;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtPesquisa;
    private javax.swing.JTextField txtRazao;
    private javax.swing.JTextField txtTelefone;
    // End of variables declaration//GEN-END:variables
}
