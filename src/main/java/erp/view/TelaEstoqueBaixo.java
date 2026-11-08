package erp.view;

import erp.controller.EstoqueController;
import erp.exception.DAOException;
import erp.impressao.ImpressaoException;
import erp.model.Categoria;
import erp.model.Produto;
import erp.model.RelatorioEstoqueBaixo;
import erp.util.Formatador;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Relatório de reposição: produtos abaixo do estoque mínimo, agrupados por categoria (Map).
 */
public class TelaEstoqueBaixo extends javax.swing.JDialog {

    private final EstoqueController controller = new EstoqueController();
    private RelatorioEstoqueBaixo relatorio;

    public TelaEstoqueBaixo(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurar();
        gerar();
    }

    private void configurar() {
        DefaultTableCellRenderer direita = new DefaultTableCellRenderer();
        direita.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : new int[]{4, 5, 6}) {
            tabela.getColumnModel().getColumn(col).setCellRenderer(direita);
        }
        tabela.setRowHeight(22);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void gerar() {
        try {
            relatorio = controller.gerarRelatorioEstoqueBaixo();
            DefaultTableModel modelo = (DefaultTableModel) tabela.getModel();
            modelo.setRowCount(0);
            StringBuilder resumo = new StringBuilder();
            for (Map.Entry<Categoria, List<Produto>> grupo : relatorio.getProdutosPorCategoria().entrySet()) {
                boolean primeiro = true;
                for (Produto p : grupo.getValue()) {
                    modelo.addRow(new Object[]{
                        primeiro ? grupo.getKey().getDescricao() : "",
                        p.getCodigo(), p.getDescricao(), p.getFornecedor() == null ? "" : p.getFornecedor().toString(),
                        Formatador.quantidade(p.getEstoque()), Formatador.quantidade(p.getEstoqueMinimo()),
                        Formatador.quantidade(p.getEstoqueMinimo().subtract(p.getEstoque()).max(java.math.BigDecimal.ZERO))
                    });
                    primeiro = false;
                }
                resumo.append(grupo.getKey().getDescricao()).append(": ").append(grupo.getValue().size()).append("   ");
            }
            lblResumo.setText(relatorio.getTotalProdutos() == 0 ? "Nenhum produto abaixo do mínimo."
                    : relatorio.getTotalProdutos() + " produtos para repor.   " + resumo);
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void imprimir() {
        try {
            Mensagens.info(this, "Relatório enviado para a impressora.\nArquivo: " + controller.imprimir(relatorio));
        } catch (ImpressaoException e) {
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
        lblTitulo = new javax.swing.JLabel();
        lblResumo = new javax.swing.JLabel();
        scrollTabela = new javax.swing.JScrollPane();
        tabela = new javax.swing.JTable();
        btnAtualizar = new javax.swing.JButton();
        btnImprimir = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Relatório de estoque baixo");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(860, 540));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTitulo.setText("Produtos com estoque igual ou abaixo do mínimo");
        pnlPrincipal.add(lblTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        lblResumo.setText("");
        lblResumo.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblResumo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 45, 830, -1));

        tabela.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Categoria", "Código", "Descrição", "Fornecedor", "Estoque", "Mínimo", "Repor"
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
            tabela.getColumnModel().getColumn(0).setPreferredWidth(150);
            tabela.getColumnModel().getColumn(1).setPreferredWidth(60);
            tabela.getColumnModel().getColumn(2).setPreferredWidth(240);
            tabela.getColumnModel().getColumn(3).setPreferredWidth(130);
            tabela.getColumnModel().getColumn(4).setPreferredWidth(70);
            tabela.getColumnModel().getColumn(5).setPreferredWidth(70);
            tabela.getColumnModel().getColumn(6).setPreferredWidth(70);
        }

        pnlPrincipal.add(scrollTabela, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 840, 400));

        btnAtualizar.setText("Atualizar");
        btnAtualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtualizarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnAtualizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 488, 100, 34));

        btnImprimir.setText("Imprimir");
        btnImprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImprimirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnImprimir, new org.netbeans.lib.awtextra.AbsoluteConstraints(635, 488, 100, 34));

        btnFechar.setText("Fechar");
        btnFechar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFecharActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnFechar, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 488, 110, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAtualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtualizarActionPerformed
        gerar();
    }//GEN-LAST:event_btnAtualizarActionPerformed

    private void btnImprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprimirActionPerformed
        imprimir();
    }//GEN-LAST:event_btnImprimirActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtualizar;
    private javax.swing.JButton btnFechar;
    private javax.swing.JButton btnImprimir;
    private javax.swing.JLabel lblResumo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JScrollPane scrollTabela;
    private javax.swing.JTable tabela;
    // End of variables declaration//GEN-END:variables
}
