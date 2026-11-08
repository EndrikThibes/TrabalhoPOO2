package erp.view;

import erp.controller.NotaFiscalController;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.impressao.ImpressaoException;
import erp.model.Imprimivel;
import erp.model.NotaFiscal;
import erp.model.Pedido;
import erp.model.StatusPedido;
import erp.util.Formatador;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;

/**
 * Emissão de nota fiscal SIMULADA. A loja é física: o sistema monta o cupom,
 * mostra a prévia e finge enviar para a impressora (barra de progresso + arquivo .txt).
 */
public class TelaNotaFiscal extends javax.swing.JDialog {

    private final NotaFiscalController controller = new NotaFiscalController();
    private List<Pedido> pedidos = new ArrayList<>();
    /** Pedido selecionado, já com itens carregados. */
    private Pedido pedidoAtual;
    /** Documento que aparece na prévia (nota, se já existir, senão o pedido). */
    private Imprimivel documentoAtual;
    private Timer timerImpressao;

    public TelaNotaFiscal(java.awt.Frame parent, boolean modal, Integer idPedido) {
        super(parent, modal);
        initComponents();
        configurar();
        if (idPedido != null) {
            rbTodos.setSelected(true);
        }
        carregar();
        if (idPedido != null) {
            selecionarPedido(idPedido);
        }
    }

    private void configurar() {
        tabelaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaPedidos.setRowHeight(22);
        lblImpressora.setText("Impressora: " + controller.getNomeImpressora());
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void carregar() {
        try {
            StatusPedido filtro = rbAbertos.isSelected() ? StatusPedido.ABERTO
                    : rbFaturados.isSelected() ? StatusPedido.FATURADO : null;
            pedidos = controller.listarPedidos(filtro);
            Map<Integer, String> notas = controller.mapaNotasPorPedido();
            javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tabelaPedidos.getModel();
            modelo.setRowCount(0);
            for (Pedido p : pedidos) {
                modelo.addRow(new Object[]{
                    p.getId(), Formatador.dataHora(p.getDataEmissao()),
                    p.getCliente() == null ? "CONSUMIDOR FINAL" : p.getCliente().getNome(),
                    p.getFormaPagamento(), Formatador.decimal(p.getValorTotal()), p.getStatus(), notas.getOrDefault(p.getId(), "")
                });
            }
            lblTotalPedidos.setText(pedidos.size() + (pedidos.size() == 1 ? " pedido" : " pedidos"));
            pedidoAtual = null;
            documentoAtual = null;
            txtPrevia.setText("");
            atualizarBotoes();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void selecionarPedido(int idPedido) {
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId() == idPedido) {
                tabelaPedidos.setRowSelectionInterval(i, i);
                mostrarPrevia();
            }
        }
    }

    private void mostrarPrevia() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            return;
        }
        try {
            pedidoAtual = controller.carregarPedido(pedidos.get(linha).getId());
            NotaFiscal nf = controller.buscarNota(pedidoAtual.getId());
            documentoAtual = nf != null ? nf : pedidoAtual; // polimorfismo: os dois são Imprimivel
            txtPrevia.setText(documentoAtual.gerarTextoImpressao());
            txtPrevia.setCaretPosition(0);
            atualizarBotoes();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void atualizarBotoes() {
        boolean imprimindo = timerImpressao != null && timerImpressao.isRunning();
        btnEmitir.setEnabled(!imprimindo && pedidoAtual != null && pedidoAtual.getStatus() == StatusPedido.ABERTO);
        btnReimprimir.setEnabled(!imprimindo && documentoAtual instanceof NotaFiscal);
    }

    private void emitir() {
        try {
            NotaFiscal nf = controller.emitir(pedidoAtual);
            documentoAtual = nf;
            txtPrevia.setText(nf.gerarTextoImpressao());
            txtPrevia.setCaretPosition(0);
            enviarParaImpressora(nf);
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    /** Simula o envio: a barra enche aos poucos e no fim o arquivo é gravado. */
    private void enviarParaImpressora(Imprimivel documento) {
        barraProgresso.setValue(0);
        lblSituacaoImpressao.setText("Enviando " + documento.getTituloImpressao() + " para a impressora...");
        timerImpressao = new Timer(30, e -> {
            int valor = barraProgresso.getValue() + 2;
            barraProgresso.setValue(Math.min(valor, 100));
            if (valor >= 100) {
                ((Timer) e.getSource()).stop();
                concluirImpressao(documento);
            }
        });
        timerImpressao.start();
        atualizarBotoes();
    }

    private void concluirImpressao(Imprimivel documento) {
        try {
            String arquivo = controller.imprimir(documento);
            lblSituacaoImpressao.setText(documento.getTituloImpressao() + " impressa.");
            Mensagens.info(this, documento.getTituloImpressao() + " impressa com sucesso.\nArquivo: " + arquivo);
        } catch (ImpressaoException e) {
            lblSituacaoImpressao.setText("Falha na impressão.");
            Mensagens.erro(this, e);
        }
        int idPedido = pedidoAtual == null ? 0 : pedidoAtual.getId();
        carregar();
        selecionarPedido(idPedido);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoFiltro = new javax.swing.ButtonGroup();
        pnlPrincipal = new javax.swing.JPanel();
        lblMostrar = new javax.swing.JLabel();
        rbAbertos = new javax.swing.JRadioButton();
        rbFaturados = new javax.swing.JRadioButton();
        rbTodos = new javax.swing.JRadioButton();
        scrollPedidos = new javax.swing.JScrollPane();
        tabelaPedidos = new javax.swing.JTable();
        lblTotalPedidos = new javax.swing.JLabel();
        lblPrevia = new javax.swing.JLabel();
        scrollPrevia = new javax.swing.JScrollPane();
        txtPrevia = new javax.swing.JTextArea();
        lblImpressora = new javax.swing.JLabel();
        barraProgresso = new javax.swing.JProgressBar();
        lblSituacaoImpressao = new javax.swing.JLabel();
        btnEmitir = new javax.swing.JButton();
        btnReimprimir = new javax.swing.JButton();
        btnFechar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Emissão de nota fiscal");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(980, 600));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblMostrar.setText("Mostrar");
        pnlPrincipal.add(lblMostrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 17, -1, -1));

        grupoFiltro.add(rbAbertos);
        rbAbertos.setSelected(true);
        rbAbertos.setText("Pedidos em aberto");
        rbAbertos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbAbertosActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbAbertos, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 13, -1, -1));

        grupoFiltro.add(rbFaturados);
        rbFaturados.setText("Faturados");
        rbFaturados.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbFaturadosActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbFaturados, new org.netbeans.lib.awtextra.AbsoluteConstraints(225, 13, -1, -1));

        grupoFiltro.add(rbTodos);
        rbTodos.setText("Todos");
        rbTodos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbTodosActionPerformed(evt);
            }
        });
        pnlPrincipal.add(rbTodos, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 13, -1, -1));

        tabelaPedidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Pedido", "Data", "Cliente", "Pagamento", "Total R$", "Situação", "NF"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelaPedidos.getTableHeader().setReorderingAllowed(false);
        tabelaPedidos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelaPedidosMouseClicked(evt);
            }
        });
        tabelaPedidos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tabelaPedidosKeyReleased(evt);
            }
        });
        scrollPedidos.setViewportView(tabelaPedidos);
        if (tabelaPedidos.getColumnModel().getColumnCount() > 0) {
            tabelaPedidos.getColumnModel().getColumn(0).setPreferredWidth(50);
            tabelaPedidos.getColumnModel().getColumn(1).setPreferredWidth(110);
            tabelaPedidos.getColumnModel().getColumn(2).setPreferredWidth(170);
            tabelaPedidos.getColumnModel().getColumn(3).setPreferredWidth(100);
            tabelaPedidos.getColumnModel().getColumn(4).setPreferredWidth(80);
            tabelaPedidos.getColumnModel().getColumn(5).setPreferredWidth(75);
            tabelaPedidos.getColumnModel().getColumn(6).setPreferredWidth(50);
        }

        pnlPrincipal.add(scrollPedidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 45, 540, 490));

        lblTotalPedidos.setText("0 pedidos");
        pnlPrincipal.add(lblTotalPedidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 545, 300, -1));

        lblPrevia.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPrevia.setText("Prévia do documento");
        pnlPrincipal.add(lblPrevia, new org.netbeans.lib.awtextra.AbsoluteConstraints(565, 17, -1, -1));

        txtPrevia.setEditable(false);
        txtPrevia.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        scrollPrevia.setViewportView(txtPrevia);

        pnlPrincipal.add(scrollPrevia, new org.netbeans.lib.awtextra.AbsoluteConstraints(565, 45, 405, 400));

        lblImpressora.setText("Impressora:");
        pnlPrincipal.add(lblImpressora, new org.netbeans.lib.awtextra.AbsoluteConstraints(565, 455, 405, -1));

        barraProgresso.setStringPainted(true);
        pnlPrincipal.add(barraProgresso, new org.netbeans.lib.awtextra.AbsoluteConstraints(565, 478, 405, 22));

        lblSituacaoImpressao.setText("Pronta");
        lblSituacaoImpressao.setForeground(new java.awt.Color(110, 110, 110));
        pnlPrincipal.add(lblSituacaoImpressao, new org.netbeans.lib.awtextra.AbsoluteConstraints(565, 505, 405, -1));

        btnEmitir.setText("Emitir nota fiscal");
        btnEmitir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEmitirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnEmitir, new org.netbeans.lib.awtextra.AbsoluteConstraints(565, 545, 160, 34));

        btnReimprimir.setText("Reimprimir");
        btnReimprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReimprimirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnReimprimir, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 545, 115, 34));

        btnFechar.setText("Fechar");
        btnFechar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFecharActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnFechar, new org.netbeans.lib.awtextra.AbsoluteConstraints(855, 545, 115, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void rbAbertosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbAbertosActionPerformed
        carregar();
    }//GEN-LAST:event_rbAbertosActionPerformed

    private void rbFaturadosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbFaturadosActionPerformed
        carregar();
    }//GEN-LAST:event_rbFaturadosActionPerformed

    private void rbTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbTodosActionPerformed
        carregar();
    }//GEN-LAST:event_rbTodosActionPerformed

    private void tabelaPedidosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelaPedidosMouseClicked
        mostrarPrevia();
    }//GEN-LAST:event_tabelaPedidosMouseClicked

    private void tabelaPedidosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tabelaPedidosKeyReleased
        mostrarPrevia();
    }//GEN-LAST:event_tabelaPedidosKeyReleased

    private void btnEmitirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEmitirActionPerformed
        emitir();
    }//GEN-LAST:event_btnEmitirActionPerformed

    private void btnReimprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReimprimirActionPerformed
        if (documentoAtual != null) {
            enviarParaImpressora(documentoAtual);
        }
    }//GEN-LAST:event_btnReimprimirActionPerformed

    private void btnFecharActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFecharActionPerformed
        if (timerImpressao != null && timerImpressao.isRunning()) {
            Mensagens.aviso(this, "Aguarde terminar a impressão.");
            return;
        }
        dispose();
    }//GEN-LAST:event_btnFecharActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JProgressBar barraProgresso;
    private javax.swing.JButton btnEmitir;
    private javax.swing.JButton btnFechar;
    private javax.swing.JButton btnReimprimir;
    private javax.swing.ButtonGroup grupoFiltro;
    private javax.swing.JLabel lblImpressora;
    private javax.swing.JLabel lblMostrar;
    private javax.swing.JLabel lblPrevia;
    private javax.swing.JLabel lblSituacaoImpressao;
    private javax.swing.JLabel lblTotalPedidos;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JRadioButton rbAbertos;
    private javax.swing.JRadioButton rbFaturados;
    private javax.swing.JRadioButton rbTodos;
    private javax.swing.JScrollPane scrollPedidos;
    private javax.swing.JScrollPane scrollPrevia;
    private javax.swing.JTable tabelaPedidos;
    private javax.swing.JTextArea txtPrevia;
    // End of variables declaration//GEN-END:variables
}
