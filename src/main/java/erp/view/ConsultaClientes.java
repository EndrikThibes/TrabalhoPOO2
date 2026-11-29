package erp.view;

import erp.controller.ClienteController;
import erp.controller.ClienteController.TipoPesquisa;
import erp.exception.DAOException;
import erp.model.Cliente;
import erp.util.Formatador;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Consulta de clientes: pesquisa por nome ou CPF/CNPJ, filtro por cidade
 * (lista de cidades vem de um Set) e ordenação por Comparators.
 */
public class ConsultaClientes extends javax.swing.JDialog {

    private final ClienteController controller = new ClienteController();
    private List<Cliente> todos = new ArrayList<>();
    private List<Cliente> exibidos = new ArrayList<>();
    private final boolean modoSelecao;
    private Cliente clienteSelecionado;
    /** Evita filtrar enquanto os combos ainda estão sendo preenchidos. */
    private boolean carregando = true;

    public ConsultaClientes(java.awt.Frame parent, boolean modal) {
        this(parent, modal, false);
    }

    /**
     * @param modoSelecao true quando outra tela (ex.: pedido) quer escolher um cliente
     */
    public ConsultaClientes(java.awt.Frame parent, boolean modal, boolean modoSelecao) {
        super(parent, modal);
        this.modoSelecao = modoSelecao;
        initComponents();
        configurar();
        carregar();
    }

    private void configurar() {
        for (String opcao : controller.getOpcoesOrdenacao()) {
            cbOrdenacao.addItem(opcao);
        }
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
                    boolean foco, int linha, int coluna) {
                super.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
                Cliente c = exibidos.get(t.convertRowIndexToModel(linha));
                setHorizontalAlignment(coluna == 0 || coluna == 6 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (!selecionado) {
                    setForeground(c.isAtivo() ? Color.BLACK : Color.GRAY);
                }
                return this;
            }
        });
        btnSelecionar.setVisible(modoSelecao);
        getRootPane().registerKeyboardAction(e -> { rbNome.setSelected(true); txtPesquisa.requestFocus(); filtrar(); },
                KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> { rbDocumento.setSelected(true); txtPesquisa.requestFocus(); filtrar(); },
                KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> { chkInativos.setSelected(!chkInativos.isSelected()); filtrar(); },
                KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void carregar() {
        try {
            carregando = true;
            Object cidadeAtual = cbCidade.getSelectedItem();
            todos = controller.listarTodos();
            cbCidade.removeAllItems();
            cbCidade.addItem("Todas");
            for (String cidade : controller.listarCidades()) { // TreeSet: sem repetição e em ordem
                cbCidade.addItem(cidade);
            }
            if (cidadeAtual != null) {
                cbCidade.setSelectedItem(cidadeAtual);
            }
            carregando = false;
            filtrar();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void filtrar() {
        if (carregando) {
            return;
        }
        String cidade = cbCidade.getSelectedIndex() <= 0 ? null : (String) cbCidade.getSelectedItem();
        exibidos = controller.filtrar(todos, txtPesquisa.getText(),
                rbDocumento.isSelected() ? TipoPesquisa.DOCUMENTO : TipoPesquisa.NOME,
                cidade, chkInativos.isSelected(), (String) cbOrdenacao.getSelectedItem());
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        for (Cliente c : exibidos) {
            String cidadeUf = c.getEndereco().getCidade() == null ? ""
                    : c.getEndereco().getCidade() + "/" + (c.getEndereco().getUf() == null ? "" : c.getEndereco().getUf());
            modelo.addRow(new Object[]{
                c.getId(), c.getNome(), String.valueOf(c.getTipoPessoa().getCodigo()), c.getCpfCnpj(),
                c.getTelefone(), cidadeUf, Formatador.decimal(c.getLimiteCredito())
            });
        }
        lblTotal.setText(exibidos.size() + (exibidos.size() == 1 ? " cliente" : " clientes"));
    }

    private Cliente getClienteDaLinhaSelecionada() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : exibidos.get(tabela.convertRowIndexToModel(linha));
    }

    private void editarSelecionado() {
        Cliente c = getClienteDaLinhaSelecionada();
        if (c == null) {
            Mensagens.aviso(this, "Selecione um cliente na tabela.");
            return;
        }
        new CadastroCliente(null, true, c.getId()).setVisible(true);
        carregar();
    }

    private void selecionar() {
        clienteSelecionado = getClienteDaLinhaSelecionada();
        if (clienteSelecionado == null) {
            Mensagens.aviso(this, "Selecione um cliente na tabela.");
            return;
        }
        dispose();
    }

    /** Cliente escolhido no modo seleção (ou null). */
    public Cliente getClienteSelecionado() {
        return clienteSelecionado;
    }

    private void abrirSelecaoOuEdicao() {
        if (modoSelecao) {
            selecionar();
        } else {
            editarSelecionado();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoPesquisa = new javax.swing.ButtonGroup();
        pnlPrincipal = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        rbNome = new javax.swing.JRadioButton();
        rbDocumento = new javax.swing.JRadioButton();
        txtPesquisa = new javax.swing.JTextField();
        lblCidadeFiltro = new javax.swing.JLabel();
        cbCidade = new javax.swing.JComboBox<>();
        chkInativos = new javax.swing.JCheckBox();
        lblOrdenar = new javax.swing.JLabel();
        cbOrdenacao = new javax.swing.JComboBox<>();
        scrollTabela = new javax.swing.JScrollPane();
        tabela = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();
        lblLegenda = new javax.swing.JLabel();
        btnNovo = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnSelecionar = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Consulta de clientes");

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(900, 560));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlFiltros.setBorder(javax.swing.BorderFactory.createTitledBorder("Pesquisar"));
        pnlFiltros.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        grupoPesquisa.add(rbNome);
        rbNome.setSelected(true);
        rbNome.setText("Nome (F2)");
        rbNome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbNomeActionPerformed(evt);
            }
        });
        pnlFiltros.add(rbNome, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 22, -1, -1));

        grupoPesquisa.add(rbDocumento);
        rbDocumento.setText("CPF/CNPJ (F5)");
        rbDocumento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbDocumentoActionPerformed(evt);
            }
        });
        pnlFiltros.add(rbDocumento, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 22, -1, -1));

        txtPesquisa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPesquisaKeyReleased(evt);
            }
        });
        pnlFiltros.add(txtPesquisa, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 20, 330, 28));

        lblCidadeFiltro.setText("Cidade");
        pnlFiltros.add(lblCidadeFiltro, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 26, -1, -1));

        cbCidade.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbCidadeActionPerformed(evt);
            }
        });
        pnlFiltros.add(cbCidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(665, 20, 200, 28));

        chkInativos.setText("Listar inativos (F6)");
        chkInativos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkInativosActionPerformed(evt);
            }
        });
        pnlFiltros.add(chkInativos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 58, -1, -1));

        lblOrdenar.setText("Ordenar por");
        pnlFiltros.add(lblOrdenar, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 62, -1, -1));

        cbOrdenacao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbOrdenacaoActionPerformed(evt);
            }
        });
        pnlFiltros.add(cbOrdenacao, new org.netbeans.lib.awtextra.AbsoluteConstraints(665, 56, 200, 28));

        pnlPrincipal.add(pnlFiltros, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 880, 95));

        tabela.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cód.", "Nome / Razão social", "Tipo", "CPF / CNPJ", "Telefone", "Cidade", "Limite R$"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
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
        tabela.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tabelaKeyPressed(evt);
            }
        });
        scrollTabela.setViewportView(tabela);
        if (tabela.getColumnModel().getColumnCount() > 0) {
            tabela.getColumnModel().getColumn(0).setPreferredWidth(45);
            tabela.getColumnModel().getColumn(1).setPreferredWidth(260);
            tabela.getColumnModel().getColumn(2).setPreferredWidth(40);
            tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
            tabela.getColumnModel().getColumn(4).setPreferredWidth(110);
            tabela.getColumnModel().getColumn(5).setPreferredWidth(140);
            tabela.getColumnModel().getColumn(6).setPreferredWidth(90);
        }

        pnlPrincipal.add(scrollTabela, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 115, 880, 380));

        lblTotal.setText("0 clientes");
        pnlPrincipal.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 512, 300, -1));

        lblLegenda.setText("Cinza = inativo");
        lblLegenda.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblLegenda, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 532, 300, -1));

        btnNovo.setText("Novo");
        btnNovo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNovoActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnNovo, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 510, 100, 34));

        btnEditar.setText("Editar");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(575, 510, 100, 34));

        btnSelecionar.setText("Selecionar");
        btnSelecionar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelecionarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnSelecionar, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 510, 100, 34));

        btnFechar.setText("Fechar");
        btnFechar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFecharActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnFechar, new org.netbeans.lib.awtextra.AbsoluteConstraints(785, 510, 100, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void rbNomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbNomeActionPerformed
        filtrar();
        txtPesquisa.requestFocus();
    }//GEN-LAST:event_rbNomeActionPerformed

    private void rbDocumentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbDocumentoActionPerformed
        filtrar();
        txtPesquisa.requestFocus();
    }//GEN-LAST:event_rbDocumentoActionPerformed

    private void txtPesquisaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPesquisaKeyReleased
        filtrar();
    }//GEN-LAST:event_txtPesquisaKeyReleased

    private void cbCidadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbCidadeActionPerformed
        filtrar();
    }//GEN-LAST:event_cbCidadeActionPerformed

    private void chkInativosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInativosActionPerformed
        filtrar();
    }//GEN-LAST:event_chkInativosActionPerformed

    private void cbOrdenacaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbOrdenacaoActionPerformed
        filtrar();
    }//GEN-LAST:event_cbOrdenacaoActionPerformed

    private void tabelaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelaMouseClicked
        if (evt.getClickCount() == 2) {
            abrirSelecaoOuEdicao();
        }
    }//GEN-LAST:event_tabelaMouseClicked

    private void tabelaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tabelaKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            evt.consume();
            abrirSelecaoOuEdicao();
        }
    }//GEN-LAST:event_tabelaKeyPressed

    private void btnNovoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNovoActionPerformed
        new CadastroCliente(null, true, null).setVisible(true);
        carregar();
    }//GEN-LAST:event_btnNovoActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        editarSelecionado();
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnSelecionarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelecionarActionPerformed
        selecionar();
    }//GEN-LAST:event_btnSelecionarActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnFechar;
    private javax.swing.JButton btnNovo;
    private javax.swing.JButton btnSelecionar;
    private javax.swing.JComboBox<String> cbCidade;
    private javax.swing.JComboBox<String> cbOrdenacao;
    private javax.swing.JCheckBox chkInativos;
    private javax.swing.ButtonGroup grupoPesquisa;
    private javax.swing.JLabel lblCidadeFiltro;
    private javax.swing.JLabel lblLegenda;
    private javax.swing.JLabel lblOrdenar;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JRadioButton rbDocumento;
    private javax.swing.JRadioButton rbNome;
    private javax.swing.JScrollPane scrollTabela;
    private javax.swing.JTable tabela;
    private javax.swing.JTextField txtPesquisa;
    // End of variables declaration//GEN-END:variables
}
