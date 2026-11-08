package erp.view;

import erp.controller.EstoqueController;
import erp.controller.ProdutoController;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.model.EntradaEstoque;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.util.Formatador;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Entrada de mercadoria comprada de um fornecedor: soma no estoque e atualiza o custo.
 */
public class TelaEntradaMercadoria extends javax.swing.JDialog {

    private final EstoqueController controller = new EstoqueController();
    private Produto produto;

    public TelaEntradaMercadoria(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurar();
        limpar();
        carregarEntradas();
    }

    private void configurar() {
        cbFornecedor.addItem("(sem fornecedor)");
        try {
            for (Fornecedor f : controller.listarFornecedores()) {
                cbFornecedor.addItem(f);
            }
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
        DefaultTableCellRenderer direita = new DefaultTableCellRenderer();
        direita.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : new int[]{4, 5, 6}) {
            tabela.getColumnModel().getColumn(col).setCellRenderer(direita);
        }
        tabela.setRowHeight(22);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void carregarEntradas() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
            modelo.setRowCount(0);
            int n = 0;
            for (EntradaEstoque e : controller.listarEntradas()) {
                modelo.addRow(new Object[]{
                    Formatador.dataHora(e.getData()), e.getProduto().getCodigo(), e.getProduto().getDescricao(),
                    e.getFornecedor() == null ? "" : e.getFornecedor().toString(),
                    Formatador.quantidade(e.getQuantidade()), Formatador.decimal(e.getCustoUnitario()),
                    Formatador.decimal(e.getValorTotal())
                });
                n++;
            }
            lblTotalEntradas.setText(n + (n == 1 ? " entrada" : " entradas"));
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void buscarProduto() {
        if (txtCodProduto.getText().isBlank()) {
            ConsultaProdutos consulta = new ConsultaProdutos(null, true, true);
            consulta.setVisible(true);
            if (consulta.getProdutoSelecionado() != null) {
                mostrarProduto(consulta.getProdutoSelecionado().getCodigo());
            }
        } else {
            mostrarProduto(txtCodProduto.getText());
        }
    }

    private void mostrarProduto(String codigo) {
        try {
            produto = controller.buscarProduto(codigo);
            txtCodProduto.setText(produto.getCodigo());
            txtDescProduto.setText(produto.getDescricao());
            txtEstoqueAtual.setText(Formatador.quantidade(produto.getEstoque()) + " " + produto.getUnidade().name());
            txtCustoAtual.setText(Formatador.decimal(produto.getPrecoCusto()));
            txtCusto.setText(Formatador.decimal(produto.getPrecoCusto()));
            if (produto.getFornecedor() != null) {
                for (int i = 1; i < cbFornecedor.getItemCount(); i++) {
                    if (((Fornecedor) cbFornecedor.getItemAt(i)).getId() == produto.getFornecedor().getId()) {
                        cbFornecedor.setSelectedIndex(i);
                    }
                }
            }
            txtQuantidade.requestFocus();
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void calcularTotal() {
        try {
            BigDecimal qtd = ProdutoController.converter(txtQuantidade.getText(), "Quantidade", "quantidade");
            BigDecimal custo = ProdutoController.converter(txtCusto.getText(), "Custo", "custo");
            txtTotalEntrada.setText(Formatador.decimal(qtd.multiply(custo)));
        } catch (ValidacaoException e) {
            txtTotalEntrada.setText("");
        }
    }

    private void registrar() {
        try {
            Object f = cbFornecedor.getSelectedItem();
            EntradaEstoque e = controller.registrarEntrada(produto, f instanceof Fornecedor ? (Fornecedor) f : null,
                    ProdutoController.converter(txtQuantidade.getText(), "Quantidade", "quantidade"),
                    ProdutoController.converter(txtCusto.getText(), "Custo unitário", "custo"));
            Mensagens.info(this, "Entrada registrada. Novo estoque de " + produto.getDescricao() + ": "
                    + Formatador.quantidade(produto.getEstoque().add(e.getQuantidade())) + " " + produto.getUnidade().name());
            limpar();
            carregarEntradas();
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            if ("produto".equals(e.getCampo())) {
                txtCodProduto.requestFocus();
            } else if ("custo".equals(e.getCampo())) {
                txtCusto.requestFocus();
            } else {
                txtQuantidade.requestFocus();
            }
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void limpar() {
        produto = null;
        cbFornecedor.setSelectedIndex(0);
        for (javax.swing.JTextField campo : new javax.swing.JTextField[]{txtCodProduto, txtDescProduto, txtEstoqueAtual,
            txtCustoAtual, txtQuantidade, txtCusto, txtTotalEntrada}) {
            campo.setText("");
        }
        txtCodProduto.requestFocus();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPrincipal = new javax.swing.JPanel();
        pnlEntrada = new javax.swing.JPanel();
        lblFornecedor = new javax.swing.JLabel();
        cbFornecedor = new javax.swing.JComboBox<>();
        lblCodProduto = new javax.swing.JLabel();
        txtCodProduto = new javax.swing.JTextField();
        btnBuscarProduto = new javax.swing.JButton();
        lblDescProduto = new javax.swing.JLabel();
        txtDescProduto = new javax.swing.JTextField();
        lblEstoqueAtual = new javax.swing.JLabel();
        txtEstoqueAtual = new javax.swing.JTextField();
        lblCustoAtual = new javax.swing.JLabel();
        txtCustoAtual = new javax.swing.JTextField();
        lblQuantidade = new javax.swing.JLabel();
        txtQuantidade = new javax.swing.JTextField();
        lblCusto = new javax.swing.JLabel();
        txtCusto = new javax.swing.JTextField();
        lblTotalEntrada = new javax.swing.JLabel();
        txtTotalEntrada = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        lblUltimas = new javax.swing.JLabel();
        scrollTabela = new javax.swing.JScrollPane();
        tabela = new javax.swing.JTable();
        lblTotalEntradas = new javax.swing.JLabel();
        btnLimpar = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Entrada de mercadoria");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(900, 550));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlEntrada.setBorder(javax.swing.BorderFactory.createTitledBorder("Nova entrada"));
        pnlEntrada.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblFornecedor.setText("Fornecedor");
        pnlEntrada.add(lblFornecedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 22, -1, -1));

        pnlEntrada.add(cbFornecedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 42, 300, 28));

        lblCodProduto.setForeground(new java.awt.Color(204, 0, 0));
        lblCodProduto.setText("Produto");
        pnlEntrada.add(lblCodProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(322, 22, -1, -1));

        txtCodProduto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodProdutoKeyPressed(evt);
            }
        });
        pnlEntrada.add(txtCodProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(322, 42, 90, 28));

        btnBuscarProduto.setText("Buscar");
        btnBuscarProduto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarProdutoActionPerformed(evt);
            }
        });
        pnlEntrada.add(btnBuscarProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(417, 42, 80, 28));

        lblDescProduto.setText("Descrição");
        pnlEntrada.add(lblDescProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 22, -1, -1));

        txtDescProduto.setEditable(false);
        pnlEntrada.add(txtDescProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 42, 365, 28));

        lblEstoqueAtual.setText("Estoque atual");
        pnlEntrada.add(lblEstoqueAtual, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 80, -1, -1));

        txtEstoqueAtual.setEditable(false);
        txtEstoqueAtual.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlEntrada.add(txtEstoqueAtual, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 100, 120, 28));

        lblCustoAtual.setText("Custo atual");
        pnlEntrada.add(lblCustoAtual, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 80, -1, -1));

        txtCustoAtual.setEditable(false);
        txtCustoAtual.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlEntrada.add(txtCustoAtual, new org.netbeans.lib.awtextra.AbsoluteConstraints(142, 100, 110, 28));

        lblQuantidade.setForeground(new java.awt.Color(204, 0, 0));
        lblQuantidade.setText("Quantidade");
        pnlEntrada.add(lblQuantidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(262, 80, -1, -1));

        txtQuantidade.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtQuantidade.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtQuantidadeFocusLost(evt);
            }
        });
        pnlEntrada.add(txtQuantidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(262, 100, 110, 28));

        lblCusto.setForeground(new java.awt.Color(204, 0, 0));
        lblCusto.setText("Custo unitário");
        pnlEntrada.add(lblCusto, new org.netbeans.lib.awtextra.AbsoluteConstraints(382, 80, -1, -1));

        txtCusto.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCusto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtCustoFocusLost(evt);
            }
        });
        pnlEntrada.add(txtCusto, new org.netbeans.lib.awtextra.AbsoluteConstraints(382, 100, 110, 28));

        lblTotalEntrada.setText("Total da entrada");
        pnlEntrada.add(lblTotalEntrada, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 80, -1, -1));

        txtTotalEntrada.setEditable(false);
        txtTotalEntrada.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlEntrada.add(txtTotalEntrada, new org.netbeans.lib.awtextra.AbsoluteConstraints(502, 100, 130, 28));

        btnRegistrar.setText("Registrar entrada");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        pnlEntrada.add(btnRegistrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(697, 98, 170, 32));

        pnlPrincipal.add(pnlEntrada, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 880, 150));

        lblUltimas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUltimas.setText("Últimas entradas");
        pnlPrincipal.add(lblUltimas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 172, -1, -1));

        tabela.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Data", "Código", "Produto", "Fornecedor", "Quantidade", "Custo un.", "Total"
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
        scrollTabela.setViewportView(tabela);
        if (tabela.getColumnModel().getColumnCount() > 0) {
            tabela.getColumnModel().getColumn(0).setPreferredWidth(110);
            tabela.getColumnModel().getColumn(1).setPreferredWidth(60);
            tabela.getColumnModel().getColumn(2).setPreferredWidth(250);
            tabela.getColumnModel().getColumn(3).setPreferredWidth(150);
            tabela.getColumnModel().getColumn(4).setPreferredWidth(75);
            tabela.getColumnModel().getColumn(5).setPreferredWidth(80);
            tabela.getColumnModel().getColumn(6).setPreferredWidth(90);
        }

        pnlPrincipal.add(scrollTabela, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 195, 880, 300));

        lblTotalEntradas.setText("0 entradas");
        pnlPrincipal.add(lblTotalEntradas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 510, 300, -1));

        btnLimpar.setText("Limpar");
        btnLimpar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnLimpar, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 505, 100, 34));

        btnFechar.setText("Fechar");
        btnFechar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFecharActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnFechar, new org.netbeans.lib.awtextra.AbsoluteConstraints(785, 505, 105, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodProdutoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodProdutoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarProduto();
        }
    }//GEN-LAST:event_txtCodProdutoKeyPressed

    private void btnBuscarProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarProdutoActionPerformed
        buscarProduto();
    }//GEN-LAST:event_btnBuscarProdutoActionPerformed

    private void txtQuantidadeFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtQuantidadeFocusLost
        calcularTotal();
    }//GEN-LAST:event_txtQuantidadeFocusLost

    private void txtCustoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCustoFocusLost
        calcularTotal();
    }//GEN-LAST:event_txtCustoFocusLost

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        registrar();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnLimparActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimparActionPerformed
        limpar();
    }//GEN-LAST:event_btnLimparActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscarProduto;
    private javax.swing.JButton btnFechar;
    private javax.swing.JButton btnLimpar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<Object> cbFornecedor;
    private javax.swing.JLabel lblCodProduto;
    private javax.swing.JLabel lblCusto;
    private javax.swing.JLabel lblCustoAtual;
    private javax.swing.JLabel lblDescProduto;
    private javax.swing.JLabel lblEstoqueAtual;
    private javax.swing.JLabel lblFornecedor;
    private javax.swing.JLabel lblQuantidade;
    private javax.swing.JLabel lblTotalEntrada;
    private javax.swing.JLabel lblTotalEntradas;
    private javax.swing.JLabel lblUltimas;
    private javax.swing.JPanel pnlEntrada;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JScrollPane scrollTabela;
    private javax.swing.JTable tabela;
    private javax.swing.JTextField txtCodProduto;
    private javax.swing.JTextField txtCusto;
    private javax.swing.JTextField txtCustoAtual;
    private javax.swing.JTextField txtDescProduto;
    private javax.swing.JTextField txtEstoqueAtual;
    private javax.swing.JTextField txtQuantidade;
    private javax.swing.JTextField txtTotalEntrada;
    // End of variables declaration//GEN-END:variables
}
