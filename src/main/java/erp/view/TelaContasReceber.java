package erp.view;

import erp.controller.ContasReceberController;
import erp.exception.DAOException;
import erp.model.Parcela;
import erp.util.Formatador;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Contas a receber SIMULADO (mock), só para a apresentação: as parcelas
 * são geradas em memória a partir dos pedidos no crediário.
 */
public class TelaContasReceber extends javax.swing.JDialog {

    private final ContasReceberController controller = new ContasReceberController();
    private List<Parcela> todas = new ArrayList<>();
    private List<Parcela> exibidas = new ArrayList<>();

    public TelaContasReceber(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurar();
        carregar();
    }

    private void configurar() {
        tabelaParcelas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaParcelas.setRowHeight(22);
        tabelaParcelas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
                    boolean foco, int linha, int coluna) {
                super.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
                Parcela p = exibidas.get(linha);
                setHorizontalAlignment(coluna == 4 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (!selecionado) {
                    if (p.getSituacao() == Parcela.Situacao.VENCIDA) {
                        setForeground(new Color(200, 0, 0)); // vermelho
                    } else if (p.getSituacao() == Parcela.Situacao.PAGA) {
                        setForeground(new Color(0, 130, 60)); // verde
                    } else {
                        setForeground(Color.BLACK);
                    }
                }
                return this;
            }
        });
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void carregar() {
        try {
            todas = controller.carregar();
            filtrar();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void filtrar() {
        exibidas = new ArrayList<>();
        for (Parcela p : todas) {
            if (rbTodas.isSelected()
                    || (rbAbertas.isSelected() && p.getSituacao() != Parcela.Situacao.PAGA)
                    || (rbVencidas.isSelected() && p.getSituacao() == Parcela.Situacao.VENCIDA)) {
                exibidas.add(p);
            }
        }
        DefaultTableModel modelo = (DefaultTableModel) tabelaParcelas.getModel();
        modelo.setRowCount(0);
        for (Parcela p : exibidas) {
            modelo.addRow(new Object[]{
                p.getPedido().getId(),
                p.getPedido().getCliente() == null ? "" : p.getPedido().getCliente().getNome(),
                p.getNumero() + "/" + p.getTotalParcelas(),
                Formatador.data(p.getVencimento()), Formatador.decimal(p.getValor()),
                p.getSituacao().name().charAt(0) + p.getSituacao().name().substring(1).toLowerCase()
            });
        }
        DefaultTableModel modeloClientes = (DefaultTableModel) tabelaClientes.getModel();
        modeloClientes.setRowCount(0);
        for (Map.Entry<String, BigDecimal> e : controller.totalEmAbertoPorCliente().entrySet()) {
            modeloClientes.addRow(new Object[]{e.getKey(), Formatador.decimal(e.getValue())});
        }
        lblTotalAberto.setText("Total em aberto: " + Formatador.moeda(controller.totalEmAberto()));
    }

    private void registrarPagamento() {
        int linha = tabelaParcelas.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione uma parcela.");
            return;
        }
        Parcela p = exibidas.get(linha);
        if (p.isPaga()) {
            Mensagens.aviso(this, "Esta parcela já está paga.");
            return;
        }
        if (Mensagens.confirmar(this, "Registrar o pagamento de " + Formatador.moeda(p.getValor()) + "?\n(simulado: não grava no banco)")) {
            controller.registrarPagamento(p);
            filtrar();
        }
    }

    /**
     * Método criado pelo editor visual do NetBeans (aba Design).
     * Não mexer aqui no código: ele é gerado de novo toda vez que a tela muda.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoFiltro = new javax.swing.ButtonGroup();
        pnlPrincipal = new javax.swing.JPanel();
        lblAviso = new javax.swing.JLabel();
        lblMostrar = new javax.swing.JLabel();
        rbTodas = new javax.swing.JRadioButton();
        rbAbertas = new javax.swing.JRadioButton();
        rbVencidas = new javax.swing.JRadioButton();
        scrollParcelas = new javax.swing.JScrollPane();
        tabelaParcelas = new javax.swing.JTable();
        lblPorCliente = new javax.swing.JLabel();
        scrollClientes = new javax.swing.JScrollPane();
        tabelaClientes = new javax.swing.JTable();
        lblTotalAberto = new javax.swing.JLabel();
        btnPagar = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Contas a receber (simulado)");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(900, 540));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblAviso.setText("Módulo simulado: parcelas geradas das vendas no crediário (3x a cada 30 dias). Pagamentos não são gravados no banco.");
        lblAviso.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblAviso, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, 870, -1));

        lblMostrar.setText("Mostrar");
        pnlPrincipal.add(lblMostrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 47, -1, -1));

        grupoFiltro.add(rbTodas);
        rbTodas.setSelected(true);
        rbTodas.setText("Todas");
        rbTodas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbTodasActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbTodas, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 43, -1, -1));

        grupoFiltro.add(rbAbertas);
        rbAbertas.setText("Em aberto");
        rbAbertas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbAbertasActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbAbertas, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 43, -1, -1));

        grupoFiltro.add(rbVencidas);
        rbVencidas.setText("Vencidas");
        rbVencidas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbVencidasActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbVencidas, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 43, -1, -1));

        tabelaParcelas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Pedido", "Cliente", "Parcela", "Vencimento", "Valor R$", "Situação"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelaParcelas.getTableHeader().setReorderingAllowed(false);
        scrollParcelas.setViewportView(tabelaParcelas);
        if (tabelaParcelas.getColumnModel().getColumnCount() > 0) {
            tabelaParcelas.getColumnModel().getColumn(0).setPreferredWidth(50);
            tabelaParcelas.getColumnModel().getColumn(1).setPreferredWidth(170);
            tabelaParcelas.getColumnModel().getColumn(2).setPreferredWidth(60);
            tabelaParcelas.getColumnModel().getColumn(3).setPreferredWidth(85);
            tabelaParcelas.getColumnModel().getColumn(4).setPreferredWidth(80);
            tabelaParcelas.getColumnModel().getColumn(5).setPreferredWidth(70);
        }

        pnlPrincipal.add(scrollParcelas, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 75, 560, 400));

        lblPorCliente.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPorCliente.setText("Em aberto por cliente");
        pnlPrincipal.add(lblPorCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(585, 47, -1, -1));

        tabelaClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cliente", "Total R$"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelaClientes.getTableHeader().setReorderingAllowed(false);
        scrollClientes.setViewportView(tabelaClientes);
        if (tabelaClientes.getColumnModel().getColumnCount() > 0) {
            tabelaClientes.getColumnModel().getColumn(0).setPreferredWidth(200);
            tabelaClientes.getColumnModel().getColumn(1).setPreferredWidth(90);
        }

        pnlPrincipal.add(scrollClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(585, 75, 305, 330));

        lblTotalAberto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalAberto.setText("Total em aberto: R$ 0,00");
        pnlPrincipal.add(lblTotalAberto, new org.netbeans.lib.awtextra.AbsoluteConstraints(585, 420, 305, -1));

        btnPagar.setText("Registrar pagamento");
        btnPagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnPagar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 490, 180, 34));

        btnFechar.setText("Fechar");
        btnFechar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFecharActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnFechar, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 490, 100, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void rbTodasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbTodasActionPerformed
        filtrar();
    }//GEN-LAST:event_rbTodasActionPerformed

    private void rbAbertasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbAbertasActionPerformed
        filtrar();
    }//GEN-LAST:event_rbAbertasActionPerformed

    private void rbVencidasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbVencidasActionPerformed
        filtrar();
    }//GEN-LAST:event_rbVencidasActionPerformed

    private void btnPagarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagarActionPerformed
        registrarPagamento();
    }//GEN-LAST:event_btnPagarActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnFechar;
    private javax.swing.JButton btnPagar;
    private javax.swing.ButtonGroup grupoFiltro;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblMostrar;
    private javax.swing.JLabel lblPorCliente;
    private javax.swing.JLabel lblTotalAberto;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JRadioButton rbAbertas;
    private javax.swing.JRadioButton rbTodas;
    private javax.swing.JRadioButton rbVencidas;
    private javax.swing.JScrollPane scrollClientes;
    private javax.swing.JScrollPane scrollParcelas;
    private javax.swing.JTable tabelaClientes;
    private javax.swing.JTable tabelaParcelas;
    // End of variables declaration//GEN-END:variables
}
