package erp.view;

import erp.controller.ProdutoController;
import erp.exception.DAOException;
import erp.model.Categoria;
import erp.model.Produto;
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
 * Consulta de produtos (estilo "Consulta dos Produtos" do Panorama).
 * Pesquisa enquanto digita, filtra por categoria e ordena com Comparators.
 * Também serve para escolher um produto em outras telas (modo seleção).
 */
public class ConsultaProdutos extends javax.swing.JDialog {

    private final ProdutoController controller = new ProdutoController();
    /** Todos os produtos carregados do banco. */
    private List<Produto> todos = new ArrayList<>();
    /** Produtos que estão aparecendo na tabela, na mesma ordem das linhas. */
    private List<Produto> exibidos = new ArrayList<>();
    private final boolean modoSelecao;
    private Produto produtoSelecionado;

    public ConsultaProdutos(java.awt.Frame parent, boolean modal) {
        this(parent, modal, false);
    }

    /**
     * @param modoSelecao true quando outra tela (ex.: pedido) quer escolher um produto
     */
    public ConsultaProdutos(java.awt.Frame parent, boolean modal, boolean modoSelecao) {
        super(parent, modal);
        this.modoSelecao = modoSelecao;
        initComponents();
        configurar();
        carregar();
    }

    private void configurar() {
        cbCategoria.addItem("Todas");
        for (Categoria c : Categoria.values()) {
            cbCategoria.addItem(c);
        }
        for (String opcao : controller.getOpcoesOrdenacao()) {
            cbOrdenacao.addItem(opcao);
        }
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            // classe anônima: pinta a linha conforme o estoque e alinha números à direita
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
                    boolean foco, int linha, int coluna) {
                super.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
                Produto p = exibidos.get(t.convertRowIndexToModel(linha));
                setHorizontalAlignment(coluna >= 5 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (!selecionado) {
                    if (!p.isAtivo()) {
                        setForeground(Color.GRAY);
                    } else if (p.isEstoqueBaixo()) {
                        setForeground(new Color(200, 0, 0));
                    } else {
                        setForeground(Color.BLACK);
                    }
                }
                return this;
            }
        });
        btnSelecionar.setVisible(modoSelecao);
        // F2 e F3 trocam o tipo de pesquisa (atalhos como no Panorama)
        getRootPane().registerKeyboardAction(e -> { rbDescricao.setSelected(true); txtPesquisa.requestFocus(); },
                KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> { rbCodigo.setSelected(true); txtPesquisa.requestFocus(); },
                KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Busca os produtos no banco e aplica os filtros da tela. */
    private void carregar() {
        try {
            todos = controller.listarTodos();
            filtrar();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void filtrar() {
        Object cat = cbCategoria.getSelectedItem();
        exibidos = controller.filtrar(todos, txtPesquisa.getText(), rbCodigo.isSelected(),
                cat instanceof Categoria ? (Categoria) cat : null,
                chkInativos.isSelected(), chkEstoqueBaixo.isSelected(),
                (String) cbOrdenacao.getSelectedItem());
        DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
        modelo.setRowCount(0);
        for (Produto p : exibidos) {
            modelo.addRow(new Object[]{
                p.getCodigo(),
                p.getDescricao(),
                p.getUnidade().name(),
                p.getCategoria(),
                p.getFornecedor() == null ? "" : p.getFornecedor().toString(),
                Formatador.decimal(p.getPrecoCusto()),
                Formatador.decimal(p.getPrecoVenda()),
                Formatador.quantidade(p.getEstoque()),
                Formatador.quantidade(p.getEstoqueMinimo())
            });
        }
        lblTotal.setText(exibidos.size() + (exibidos.size() == 1 ? " produto" : " produtos"));
    }

    private Produto getProdutoDaLinhaSelecionada() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : exibidos.get(tabela.convertRowIndexToModel(linha));
    }

    private void editarSelecionado() {
        Produto p = getProdutoDaLinhaSelecionada();
        if (p == null) {
            Mensagens.aviso(this, "Selecione um produto na tabela.");
            return;
        }
        new CadastroProduto(null, true, p.getId()).setVisible(true);
        carregar();
    }

    private void selecionar() {
        produtoSelecionado = getProdutoDaLinhaSelecionada();
        if (produtoSelecionado == null) {
            Mensagens.aviso(this, "Selecione um produto na tabela.");
            return;
        }
        dispose();
    }

    /** Produto escolhido no modo seleção (ou null). */
    public Produto getProdutoSelecionado() {
        return produtoSelecionado;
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
        rbDescricao = new javax.swing.JRadioButton();
        rbCodigo = new javax.swing.JRadioButton();
        txtPesquisa = new javax.swing.JTextField();
        lblCategoria = new javax.swing.JLabel();
        cbCategoria = new javax.swing.JComboBox<>();
        chkInativos = new javax.swing.JCheckBox();
        chkEstoqueBaixo = new javax.swing.JCheckBox();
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
        setTitle("Consulta de produtos");

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(900, 560));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlFiltros.setBorder(javax.swing.BorderFactory.createTitledBorder("Pesquisar"));
        pnlFiltros.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        grupoPesquisa.add(rbDescricao);
        rbDescricao.setSelected(true);
        rbDescricao.setText("Descrição (F2)");
        rbDescricao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbDescricaoActionPerformed(evt);
            }
        });
        pnlFiltros.add(rbDescricao, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 22, -1, -1));

        grupoPesquisa.add(rbCodigo);
        rbCodigo.setText("Código (F3)");
        rbCodigo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbCodigoActionPerformed(evt);
            }
        });
        pnlFiltros.add(rbCodigo, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 22, -1, -1));

        txtPesquisa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPesquisaKeyReleased(evt);
            }
        });
        pnlFiltros.add(txtPesquisa, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 20, 330, 28));

        lblCategoria.setText("Categoria");
        pnlFiltros.add(lblCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 26, -1, -1));

        cbCategoria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbCategoriaActionPerformed(evt);
            }
        });
        pnlFiltros.add(cbCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(665, 20, 200, 28));

        chkInativos.setText("Listar inativos");
        chkInativos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkInativosActionPerformed(evt);
            }
        });
        pnlFiltros.add(chkInativos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 58, -1, -1));

        chkEstoqueBaixo.setText("Somente estoque baixo");
        chkEstoqueBaixo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkEstoqueBaixoActionPerformed(evt);
            }
        });
        pnlFiltros.add(chkEstoqueBaixo, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 58, -1, -1));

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
                "Código", "Descrição", "Un", "Categoria", "Fornecedor", "R$ Custo", "R$ Venda", "Estoque", "Est. mín."
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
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
            tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
            tabela.getColumnModel().getColumn(1).setPreferredWidth(230);
            tabela.getColumnModel().getColumn(2).setPreferredWidth(40);
            tabela.getColumnModel().getColumn(3).setPreferredWidth(160);
            tabela.getColumnModel().getColumn(4).setPreferredWidth(120);
            tabela.getColumnModel().getColumn(5).setPreferredWidth(70);
            tabela.getColumnModel().getColumn(6).setPreferredWidth(70);
            tabela.getColumnModel().getColumn(7).setPreferredWidth(70);
            tabela.getColumnModel().getColumn(8).setPreferredWidth(70);
        }

        pnlPrincipal.add(scrollTabela, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 115, 880, 380));

        lblTotal.setText("0 produtos");
        pnlPrincipal.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 512, 300, -1));

        lblLegenda.setText("Vermelho = estoque abaixo do mínimo   |   Cinza = inativo");
        lblLegenda.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblLegenda, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 532, 400, -1));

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

    private void rbDescricaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbDescricaoActionPerformed
        filtrar();
        txtPesquisa.requestFocus();
    }//GEN-LAST:event_rbDescricaoActionPerformed

    private void rbCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbCodigoActionPerformed
        filtrar();
        txtPesquisa.requestFocus();
    }//GEN-LAST:event_rbCodigoActionPerformed

    private void txtPesquisaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPesquisaKeyReleased
        filtrar();
    }//GEN-LAST:event_txtPesquisaKeyReleased

    private void cbCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbCategoriaActionPerformed
        filtrar();
    }//GEN-LAST:event_cbCategoriaActionPerformed

    private void chkInativosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInativosActionPerformed
        filtrar();
    }//GEN-LAST:event_chkInativosActionPerformed

    private void chkEstoqueBaixoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkEstoqueBaixoActionPerformed
        filtrar();
    }//GEN-LAST:event_chkEstoqueBaixoActionPerformed

    private void cbOrdenacaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbOrdenacaoActionPerformed
        filtrar();
    }//GEN-LAST:event_cbOrdenacaoActionPerformed

    private void tabelaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelaMouseClicked
        if (evt.getClickCount() == 2) {
            if (modoSelecao) {
                selecionar();
            } else {
                editarSelecionado();
            }
        }
    }//GEN-LAST:event_tabelaMouseClicked

    private void tabelaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tabelaKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            evt.consume();
            if (modoSelecao) {
                selecionar();
            } else {
                editarSelecionado();
            }
        }
    }//GEN-LAST:event_tabelaKeyPressed

    private void btnNovoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNovoActionPerformed
        new CadastroProduto(null, true, null).setVisible(true);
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
    private javax.swing.JComboBox<Object> cbCategoria;
    private javax.swing.JComboBox<String> cbOrdenacao;
    private javax.swing.JCheckBox chkEstoqueBaixo;
    private javax.swing.JCheckBox chkInativos;
    private javax.swing.ButtonGroup grupoPesquisa;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblLegenda;
    private javax.swing.JLabel lblOrdenar;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JRadioButton rbCodigo;
    private javax.swing.JRadioButton rbDescricao;
    private javax.swing.JScrollPane scrollTabela;
    private javax.swing.JTable tabela;
    private javax.swing.JTextField txtPesquisa;
    // End of variables declaration//GEN-END:variables
}
