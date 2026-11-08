package erp.view;

import erp.controller.ProdutoController;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.model.Categoria;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.model.Unidade;
import erp.util.Formatador;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Cadastro de produtos: código, descrição, unidade, categoria, fornecedor,
 * preços (com cálculo de markup) e estoque.
 */
public class CadastroProduto extends javax.swing.JDialog {

    private final ProdutoController controller = new ProdutoController();
    /** Produto em edição; id 0 = produto novo. */
    private Produto produto = new Produto();

    public CadastroProduto(java.awt.Frame parent, boolean modal, Integer idProduto) {
        super(parent, modal);
        initComponents();
        configurar();
        if (idProduto != null) {
            carregar(idProduto);
        } else {
            limpar();
        }
    }

    private void configurar() {
        for (Unidade u : Unidade.values()) {
            cbUnidade.addItem(u);
        }
        for (Categoria c : Categoria.values()) {
            cbCategoria.addItem(c);
        }
        cbFornecedor.addItem("(nenhum)");
        try {
            for (Fornecedor f : controller.listarFornecedores()) {
                cbFornecedor.addItem(f);
            }
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void carregar(int id) {
        try {
            Produto p = controller.buscarPorId(id);
            if (p == null) {
                Mensagens.aviso(this, "Produto não encontrado.");
                limpar();
                return;
            }
            produto = p;
            txtId.setText(String.valueOf(p.getId()));
            txtCodigo.setText(p.getCodigo());
            txtDescricao.setText(p.getDescricao());
            chkAtivo.setSelected(p.isAtivo());
            cbUnidade.setSelectedItem(p.getUnidade());
            cbCategoria.setSelectedItem(p.getCategoria());
            cbFornecedor.setSelectedIndex(0);
            if (p.getFornecedor() != null) {
                for (int i = 1; i < cbFornecedor.getItemCount(); i++) {
                    if (((Fornecedor) cbFornecedor.getItemAt(i)).getId() == p.getFornecedor().getId()) {
                        cbFornecedor.setSelectedIndex(i);
                    }
                }
            }
            txtPrecoCusto.setText(Formatador.decimal(p.getPrecoCusto()));
            txtPrecoVenda.setText(Formatador.decimal(p.getPrecoVenda()));
            txtMarkup.setText(Formatador.decimal(p.calcularMarkup()));
            txtEstoque.setText(Formatador.quantidade(p.getEstoque()));
            txtEstoque.setEditable(false); // estoque de produto já gravado só muda por venda/entrada
            txtEstoqueMinimo.setText(Formatador.quantidade(p.getEstoqueMinimo()));
            btnExcluir.setEnabled(true);
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void limpar() {
        produto = new Produto();
        txtId.setText("novo");
        txtCodigo.setText("");
        txtDescricao.setText("");
        chkAtivo.setSelected(true);
        cbUnidade.setSelectedItem(Unidade.UN);
        cbCategoria.setSelectedIndex(0);
        cbFornecedor.setSelectedIndex(0);
        txtPrecoCusto.setText("0,00");
        txtMarkup.setText("0,00");
        txtPrecoVenda.setText("0,00");
        txtEstoque.setText("0");
        txtEstoque.setEditable(true);
        txtEstoqueMinimo.setText("0");
        btnExcluir.setEnabled(false);
        txtCodigo.requestFocus();
    }

    /** Copia os campos da tela para o objeto Produto. */
    private void lerCampos() throws ValidacaoException {
        produto.setCodigo(txtCodigo.getText().trim());
        produto.setDescricao(txtDescricao.getText().trim());
        produto.setAtivo(chkAtivo.isSelected());
        produto.setUnidade((Unidade) cbUnidade.getSelectedItem());
        produto.setCategoria((Categoria) cbCategoria.getSelectedItem());
        Object f = cbFornecedor.getSelectedItem();
        produto.setFornecedor(f instanceof Fornecedor ? (Fornecedor) f : null);
        produto.setPrecoCusto(ProdutoController.converter(txtPrecoCusto.getText(), "Preço de custo", "precoCusto"));
        produto.setPrecoVenda(ProdutoController.converter(txtPrecoVenda.getText(), "Preço de venda", "precoVenda"));
        produto.setEstoqueMinimo(ProdutoController.converter(txtEstoqueMinimo.getText(), "Estoque mínimo", "estoqueMinimo"));
        if (produto.getId() == 0) {
            produto.setEstoque(ProdutoController.converter(txtEstoque.getText(), "Estoque atual", "estoque"));
        }
    }

    private void gravar() {
        try {
            lerCampos();
            boolean novo = produto.getId() == 0;
            controller.salvar(produto);
            Mensagens.info(this, novo ? "Produto cadastrado com o número " + produto.getId() + "."
                    : "Produto atualizado.");
            carregar(produto.getId());
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            focar(e.getCampo());
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void excluir() {
        if (produto.getId() == 0) {
            return;
        }
        if (!Mensagens.confirmar(this, "Excluir o produto " + produto.getDescricao() + "?")) {
            return;
        }
        try {
            controller.excluir(produto);
            Mensagens.info(this, "Produto excluído.");
            limpar();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    /** Coloca o cursor no campo que deu erro. */
    private void focar(String campo) {
        if (campo == null) {
            return;
        }
        switch (campo) {
            case "codigo":
                txtCodigo.requestFocus();
                break;
            case "descricao":
                txtDescricao.requestFocus();
                break;
            case "unidade":
                cbUnidade.requestFocus();
                break;
            case "categoria":
                cbCategoria.requestFocus();
                break;
            case "precoCusto":
                txtPrecoCusto.requestFocus();
                break;
            case "precoVenda":
                txtPrecoVenda.requestFocus();
                break;
            case "estoque":
                txtEstoque.requestFocus();
                break;
            default:
                txtEstoqueMinimo.requestFocus();
                break;
        }
    }

    /** Custo ou markup mudou: recalcula o preço de venda. */
    private void recalcularVenda() {
        try {
            BigDecimal custo = ProdutoController.converter(txtPrecoCusto.getText(), "Preço de custo", "precoCusto");
            BigDecimal markup = ProdutoController.converter(txtMarkup.getText(), "Markup", "markup");
            if (custo.signum() > 0) {
                txtPrecoVenda.setText(Formatador.decimal(Produto.precoPorMarkup(custo, markup)));
            }
        } catch (ValidacaoException e) {
            // valor inválido: o erro aparece ao gravar
        }
    }

    /** Preço de venda mudou: recalcula o markup. */
    private void recalcularMarkup() {
        try {
            Produto temp = new Produto();
            temp.setPrecoCusto(ProdutoController.converter(txtPrecoCusto.getText(), "Preço de custo", "precoCusto"));
            temp.setPrecoVenda(ProdutoController.converter(txtPrecoVenda.getText(), "Preço de venda", "precoVenda"));
            txtMarkup.setText(Formatador.decimal(temp.calcularMarkup()));
        } catch (ValidacaoException e) {
            // valor inválido: o erro aparece ao gravar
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
        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblCodigo = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        chkAtivo = new javax.swing.JCheckBox();
        lblDescricao = new javax.swing.JLabel();
        txtDescricao = new javax.swing.JTextField();
        lblUnidade = new javax.swing.JLabel();
        cbUnidade = new javax.swing.JComboBox<>();
        lblCategoria = new javax.swing.JLabel();
        cbCategoria = new javax.swing.JComboBox<>();
        lblFornecedor = new javax.swing.JLabel();
        cbFornecedor = new javax.swing.JComboBox<>();
        lblPrecoCusto = new javax.swing.JLabel();
        txtPrecoCusto = new javax.swing.JTextField();
        lblMarkup = new javax.swing.JLabel();
        txtMarkup = new javax.swing.JTextField();
        lblPrecoVenda = new javax.swing.JLabel();
        txtPrecoVenda = new javax.swing.JTextField();
        lblEstoque = new javax.swing.JLabel();
        txtEstoque = new javax.swing.JTextField();
        lblEstoqueMinimo = new javax.swing.JLabel();
        txtEstoqueMinimo = new javax.swing.JTextField();
        lblAviso = new javax.swing.JLabel();
        btnGravar = new javax.swing.JButton();
        btnExcluir = new javax.swing.JButton();
        btnLimpar = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Cadastro de produtos");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(720, 340));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblId.setText("Cadastro");
        pnlPrincipal.add(lblId, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        txtId.setEditable(false);
        txtId.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 35, 80, 28));

        lblCodigo.setForeground(new java.awt.Color(204, 0, 0));
        lblCodigo.setText("Código");
        pnlPrincipal.add(lblCodigo, new org.netbeans.lib.awtextra.AbsoluteConstraints(105, 15, -1, -1));

        pnlPrincipal.add(txtCodigo, new org.netbeans.lib.awtextra.AbsoluteConstraints(105, 35, 130, 28));

        chkAtivo.setSelected(true);
        chkAtivo.setText("Ativo");
        pnlPrincipal.add(chkAtivo, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 37, -1, -1));

        lblDescricao.setForeground(new java.awt.Color(204, 0, 0));
        lblDescricao.setText("Descrição do produto");
        pnlPrincipal.add(lblDescricao, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 72, -1, -1));

        pnlPrincipal.add(txtDescricao, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 92, 690, 28));

        lblUnidade.setForeground(new java.awt.Color(204, 0, 0));
        lblUnidade.setText("Unidade");
        pnlPrincipal.add(lblUnidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 129, -1, -1));

        pnlPrincipal.add(cbUnidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 149, 170, 28));

        lblCategoria.setForeground(new java.awt.Color(204, 0, 0));
        lblCategoria.setText("Categoria");
        pnlPrincipal.add(lblCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(195, 129, -1, -1));

        pnlPrincipal.add(cbCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(195, 149, 230, 28));

        lblFornecedor.setText("Fornecedor");
        pnlPrincipal.add(lblFornecedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(435, 129, -1, -1));

        pnlPrincipal.add(cbFornecedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(435, 149, 270, 28));

        lblPrecoCusto.setText("Preço de custo");
        pnlPrincipal.add(lblPrecoCusto, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 186, -1, -1));

        txtPrecoCusto.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtPrecoCusto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtPrecoCustoFocusLost(evt);
            }
        });
        pnlPrincipal.add(txtPrecoCusto, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 206, 120, 28));

        lblMarkup.setText("Markup %");
        pnlPrincipal.add(lblMarkup, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 186, -1, -1));

        txtMarkup.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtMarkup.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtMarkupFocusLost(evt);
            }
        });
        pnlPrincipal.add(txtMarkup, new org.netbeans.lib.awtextra.AbsoluteConstraints(145, 206, 90, 28));

        lblPrecoVenda.setForeground(new java.awt.Color(204, 0, 0));
        lblPrecoVenda.setText("Preço de venda");
        pnlPrincipal.add(lblPrecoVenda, new org.netbeans.lib.awtextra.AbsoluteConstraints(245, 186, -1, -1));

        txtPrecoVenda.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtPrecoVenda.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtPrecoVendaFocusLost(evt);
            }
        });
        pnlPrincipal.add(txtPrecoVenda, new org.netbeans.lib.awtextra.AbsoluteConstraints(245, 206, 120, 28));

        lblEstoque.setText("Estoque atual");
        pnlPrincipal.add(lblEstoque, new org.netbeans.lib.awtextra.AbsoluteConstraints(395, 186, -1, -1));

        txtEstoque.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtEstoque, new org.netbeans.lib.awtextra.AbsoluteConstraints(395, 206, 140, 28));

        lblEstoqueMinimo.setText("Estoque mínimo");
        pnlPrincipal.add(lblEstoqueMinimo, new org.netbeans.lib.awtextra.AbsoluteConstraints(555, 186, -1, -1));

        txtEstoqueMinimo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtEstoqueMinimo, new org.netbeans.lib.awtextra.AbsoluteConstraints(555, 206, 150, 28));

        lblAviso.setText("Campos em vermelho são obrigatórios. Depois de gravado, o estoque só muda por venda ou entrada.");
        lblAviso.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblAviso, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 248, 690, -1));

        btnGravar.setText("Gravar");
        btnGravar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGravarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnGravar, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 290, 100, 34));

        btnExcluir.setText("Excluir");
        btnExcluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcluirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnExcluir, new org.netbeans.lib.awtextra.AbsoluteConstraints(395, 290, 100, 34));

        btnLimpar.setText("Limpar");
        btnLimpar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimparActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnLimpar, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 290, 100, 34));

        btnSair.setText("Sair");
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnSair, new org.netbeans.lib.awtextra.AbsoluteConstraints(605, 290, 100, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtPrecoCustoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPrecoCustoFocusLost
        recalcularVenda();
    }//GEN-LAST:event_txtPrecoCustoFocusLost

    private void txtMarkupFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtMarkupFocusLost
        recalcularVenda();
    }//GEN-LAST:event_txtMarkupFocusLost

    private void txtPrecoVendaFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPrecoVendaFocusLost
        recalcularMarkup();
    }//GEN-LAST:event_txtPrecoVendaFocusLost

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
    private javax.swing.JComboBox<erp.model.Categoria> cbCategoria;
    private javax.swing.JComboBox<Object> cbFornecedor;
    private javax.swing.JComboBox<erp.model.Unidade> cbUnidade;
    private javax.swing.JCheckBox chkAtivo;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblDescricao;
    private javax.swing.JLabel lblEstoque;
    private javax.swing.JLabel lblEstoqueMinimo;
    private javax.swing.JLabel lblFornecedor;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblMarkup;
    private javax.swing.JLabel lblPrecoCusto;
    private javax.swing.JLabel lblPrecoVenda;
    private javax.swing.JLabel lblUnidade;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtDescricao;
    private javax.swing.JTextField txtEstoque;
    private javax.swing.JTextField txtEstoqueMinimo;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtMarkup;
    private javax.swing.JTextField txtPrecoCusto;
    private javax.swing.JTextField txtPrecoVenda;
    // End of variables declaration//GEN-END:variables
}
