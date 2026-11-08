package erp.view;

import erp.model.Usuario;
import erp.util.Empresa;
import erp.util.Formatador;
import erp.util.Sessao;
import java.time.LocalDate;
import javax.swing.JFrame;

/**
 * Janela principal: menu no topo, atalhos à esquerda e barra de status embaixo.
 */
public class TelaPrincipal extends javax.swing.JFrame {

    public TelaPrincipal() {
        initComponents();
        configurar();
    }

    private void configurar() {
        setTitle(Empresa.NOME_SISTEMA + " - " + Empresa.NOME_LOJA);
        lblFundo.setText(Empresa.NOME_SISTEMA);
        Logo.aplicar(lblFundo, 220);
        Logo.aplicarIconeJanela(this);
        Usuario u = Sessao.getUsuarioLogado();
        lblUsuarioLogado.setText(" Usuário: " + (u == null ? "-" : u.getNome() + " (" + u.getPerfil() + ")"));
        lblInfo.setText(Empresa.NOME_LOJA + "  |  " + Formatador.data(LocalDate.now()) + " ");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    private void abrirConsultaProdutos() {
        new ConsultaProdutos(this, true).setVisible(true);
    }

    private void abrirCadastroProduto() {
        new CadastroProduto(this, true, null).setVisible(true);
    }

    private void abrirClientes() {
        new ConsultaClientes(this, true).setVisible(true);
    }

    private void abrirFornecedores() {
        new TelaFornecedores(this, true).setVisible(true);
    }

    private void trocarUsuario() {
        if (Mensagens.confirmar(this, "Deseja sair e entrar com outro usuário?")) {
            Sessao.encerrar();
            dispose();
            erp.Main.abrirLogin();
        }
    }

    private void sair() {
        if (Mensagens.confirmar(this, "Deseja fechar o sistema?")) {
            System.exit(0);
        }
    }

    /**
     * Método criado pelo editor visual do NetBeans (aba Design).
     * Não mexer aqui no código: ele é gerado de novo toda vez que a tela muda.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlAtalhos = new javax.swing.JPanel();
        btnProdutos = new javax.swing.JButton();
        btnClientes = new javax.swing.JButton();
        btnFornecedores = new javax.swing.JButton();
        btnPedido = new javax.swing.JButton();
        btnNotaFiscal = new javax.swing.JButton();
        btnEntrada = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        lblFundo = new javax.swing.JLabel();
        pnlStatus = new javax.swing.JPanel();
        lblUsuarioLogado = new javax.swing.JLabel();
        lblInfo = new javax.swing.JLabel();
        barraMenu = new javax.swing.JMenuBar();
        mnuCadastros = new javax.swing.JMenu();
        mniClientes = new javax.swing.JMenuItem();
        mniFornecedores = new javax.swing.JMenuItem();
        mniProdutos = new javax.swing.JMenuItem();
        mnuEstoque = new javax.swing.JMenu();
        mniConsultaProdutos = new javax.swing.JMenuItem();
        mniEntrada = new javax.swing.JMenuItem();
        sepEstoque = new javax.swing.JPopupMenu.Separator();
        mniEstoqueBaixo = new javax.swing.JMenuItem();
        mnuVendas = new javax.swing.JMenu();
        mniPedido = new javax.swing.JMenuItem();
        mniNotaFiscal = new javax.swing.JMenuItem();
        sepVendas = new javax.swing.JPopupMenu.Separator();
        mniContasReceber = new javax.swing.JMenuItem();
        mnuSistema = new javax.swing.JMenu();
        mniSobre = new javax.swing.JMenuItem();
        mniTrocarUsuario = new javax.swing.JMenuItem();
        sepSistema = new javax.swing.JPopupMenu.Separator();
        mniSair = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("E.D.E Sistema - JC Materiais de Construção");
        setMinimumSize(new java.awt.Dimension(900, 600));

        pnlAtalhos.setBorder(javax.swing.BorderFactory.createTitledBorder("Atalhos"));
        pnlAtalhos.setPreferredSize(new java.awt.Dimension(180, 400));
        pnlAtalhos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnProdutos.setText("Produtos");
        btnProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProdutosActionPerformed(evt);
            }
        });
        pnlAtalhos.add(btnProdutos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 160, 36));

        btnClientes.setText("Clientes");
        btnClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClientesActionPerformed(evt);
            }
        });
        pnlAtalhos.add(btnClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 74, 160, 36));

        btnFornecedores.setText("Fornecedores");
        btnFornecedores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFornecedoresActionPerformed(evt);
            }
        });
        pnlAtalhos.add(btnFornecedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 118, 160, 36));

        btnPedido.setText("Pedido de venda");
        btnPedido.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPedidoActionPerformed(evt);
            }
        });
        pnlAtalhos.add(btnPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 162, 160, 36));

        btnNotaFiscal.setText("Nota fiscal");
        btnNotaFiscal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNotaFiscalActionPerformed(evt);
            }
        });
        pnlAtalhos.add(btnNotaFiscal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 206, 160, 36));

        btnEntrada.setText("Entrada de mercadoria");
        btnEntrada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEntradaActionPerformed(evt);
            }
        });
        pnlAtalhos.add(btnEntrada, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 250, 160, 36));

        getContentPane().add(pnlAtalhos, java.awt.BorderLayout.LINE_START);

        pnlCentro.setBackground(new java.awt.Color(236, 240, 245));
        pnlCentro.setLayout(new java.awt.BorderLayout());

        lblFundo.setFont(new java.awt.Font("Segoe UI", 1, 40)); // NOI18N
        lblFundo.setForeground(new java.awt.Color(90, 105, 125));
        lblFundo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFundo.setText("E.D.E Sistema");
        lblFundo.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblFundo.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        pnlCentro.add(lblFundo, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlCentro, java.awt.BorderLayout.CENTER);

        pnlStatus.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlStatus.setLayout(new java.awt.BorderLayout());

        lblUsuarioLogado.setText("Usuário:");
        pnlStatus.add(lblUsuarioLogado, java.awt.BorderLayout.LINE_START);

        lblInfo.setText("JC Materiais de Construção");
        pnlStatus.add(lblInfo, java.awt.BorderLayout.LINE_END);

        getContentPane().add(pnlStatus, java.awt.BorderLayout.PAGE_END);

        mnuCadastros.setText("Cadastros");
        mniClientes.setText("Clientes");
        mniClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniClientesActionPerformed(evt);
            }
        });
        mnuCadastros.add(mniClientes);

        mniFornecedores.setText("Fornecedores");
        mniFornecedores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniFornecedoresActionPerformed(evt);
            }
        });
        mnuCadastros.add(mniFornecedores);

        mniProdutos.setText("Produtos");
        mniProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniProdutosActionPerformed(evt);
            }
        });
        mnuCadastros.add(mniProdutos);

        barraMenu.add(mnuCadastros);

        mnuEstoque.setText("Estoque");
        mniConsultaProdutos.setText("Consulta de produtos");
        mniConsultaProdutos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniConsultaProdutosActionPerformed(evt);
            }
        });
        mnuEstoque.add(mniConsultaProdutos);

        mniEntrada.setText("Entrada de mercadoria");
        mniEntrada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniEntradaActionPerformed(evt);
            }
        });
        mnuEstoque.add(mniEntrada);

        mnuEstoque.add(sepEstoque);
        mniEstoqueBaixo.setText("Relatório de estoque baixo");
        mniEstoqueBaixo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniEstoqueBaixoActionPerformed(evt);
            }
        });
        mnuEstoque.add(mniEstoqueBaixo);

        barraMenu.add(mnuEstoque);

        mnuVendas.setText("Vendas");
        mniPedido.setText("Pedido de venda");
        mniPedido.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniPedidoActionPerformed(evt);
            }
        });
        mnuVendas.add(mniPedido);

        mniNotaFiscal.setText("Emissão de nota fiscal");
        mniNotaFiscal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniNotaFiscalActionPerformed(evt);
            }
        });
        mnuVendas.add(mniNotaFiscal);

        mnuVendas.add(sepVendas);
        mniContasReceber.setText("Contas a receber");
        mniContasReceber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniContasReceberActionPerformed(evt);
            }
        });
        mnuVendas.add(mniContasReceber);

        barraMenu.add(mnuVendas);

        mnuSistema.setText("Sistema");
        mniSobre.setText("Sobre");
        mniSobre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniSobreActionPerformed(evt);
            }
        });
        mnuSistema.add(mniSobre);

        mniTrocarUsuario.setText("Trocar usuário");
        mniTrocarUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniTrocarUsuarioActionPerformed(evt);
            }
        });
        mnuSistema.add(mniTrocarUsuario);

        mnuSistema.add(sepSistema);
        mniSair.setText("Sair");
        mniSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mniSairActionPerformed(evt);
            }
        });
        mnuSistema.add(mniSair);

        barraMenu.add(mnuSistema);

        setJMenuBar(barraMenu);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnProdutosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProdutosActionPerformed
        abrirConsultaProdutos();
    }//GEN-LAST:event_btnProdutosActionPerformed

    private void btnClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientesActionPerformed
        abrirClientes();
    }//GEN-LAST:event_btnClientesActionPerformed

    private void btnFornecedoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFornecedoresActionPerformed
        abrirFornecedores();
    }//GEN-LAST:event_btnFornecedoresActionPerformed

    private void btnPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPedidoActionPerformed
        new TelaPedido(this, true).setVisible(true);
    }//GEN-LAST:event_btnPedidoActionPerformed

    private void btnNotaFiscalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNotaFiscalActionPerformed
        new TelaNotaFiscal(this, true, null).setVisible(true);
    }//GEN-LAST:event_btnNotaFiscalActionPerformed

    private void btnEntradaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEntradaActionPerformed
        new TelaEntradaMercadoria(this, true).setVisible(true);
    }//GEN-LAST:event_btnEntradaActionPerformed

    private void mniClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniClientesActionPerformed
        abrirClientes();
    }//GEN-LAST:event_mniClientesActionPerformed

    private void mniFornecedoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniFornecedoresActionPerformed
        abrirFornecedores();
    }//GEN-LAST:event_mniFornecedoresActionPerformed

    private void mniProdutosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniProdutosActionPerformed
        abrirCadastroProduto();
    }//GEN-LAST:event_mniProdutosActionPerformed

    private void mniConsultaProdutosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniConsultaProdutosActionPerformed
        abrirConsultaProdutos();
    }//GEN-LAST:event_mniConsultaProdutosActionPerformed

    private void mniEntradaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniEntradaActionPerformed
        new TelaEntradaMercadoria(this, true).setVisible(true);
    }//GEN-LAST:event_mniEntradaActionPerformed

    private void mniEstoqueBaixoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniEstoqueBaixoActionPerformed
        new TelaEstoqueBaixo(this, true).setVisible(true);
    }//GEN-LAST:event_mniEstoqueBaixoActionPerformed

    private void mniPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniPedidoActionPerformed
        new TelaPedido(this, true).setVisible(true);
    }//GEN-LAST:event_mniPedidoActionPerformed

    private void mniNotaFiscalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniNotaFiscalActionPerformed
        new TelaNotaFiscal(this, true, null).setVisible(true);
    }//GEN-LAST:event_mniNotaFiscalActionPerformed

    private void mniContasReceberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniContasReceberActionPerformed
        new TelaContasReceber(this, true).setVisible(true);
    }//GEN-LAST:event_mniContasReceberActionPerformed

    private void mniSobreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniSobreActionPerformed
        Mensagens.info(this, Empresa.NOME_SISTEMA + " " + Empresa.VERSAO + "\n"
                + "ERP da " + Empresa.NOME_LOJA + "\n"
                + "Cliente: " + Empresa.PROPRIETARIO + "\n\n"
                + "Trabalho de Desenvolvimento Orientado a Objetos II\n"
                + "Endrik, Domenik e Eduardo");
    }//GEN-LAST:event_mniSobreActionPerformed

    private void mniTrocarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniTrocarUsuarioActionPerformed
        trocarUsuario();
    }//GEN-LAST:event_mniTrocarUsuarioActionPerformed

    private void mniSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mniSairActionPerformed
        sair();
    }//GEN-LAST:event_mniSairActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuBar barraMenu;
    private javax.swing.JButton btnClientes;
    private javax.swing.JButton btnEntrada;
    private javax.swing.JButton btnFornecedores;
    private javax.swing.JButton btnNotaFiscal;
    private javax.swing.JButton btnPedido;
    private javax.swing.JButton btnProdutos;
    private javax.swing.JLabel lblFundo;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblUsuarioLogado;
    private javax.swing.JMenuItem mniClientes;
    private javax.swing.JMenuItem mniConsultaProdutos;
    private javax.swing.JMenuItem mniContasReceber;
    private javax.swing.JMenuItem mniEntrada;
    private javax.swing.JMenuItem mniEstoqueBaixo;
    private javax.swing.JMenuItem mniFornecedores;
    private javax.swing.JMenuItem mniNotaFiscal;
    private javax.swing.JMenuItem mniPedido;
    private javax.swing.JMenuItem mniProdutos;
    private javax.swing.JMenuItem mniSair;
    private javax.swing.JMenuItem mniSobre;
    private javax.swing.JMenuItem mniTrocarUsuario;
    private javax.swing.JMenu mnuCadastros;
    private javax.swing.JMenu mnuEstoque;
    private javax.swing.JMenu mnuSistema;
    private javax.swing.JMenu mnuVendas;
    private javax.swing.JPanel pnlAtalhos;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPopupMenu.Separator sepEstoque;
    private javax.swing.JPopupMenu.Separator sepSistema;
    private javax.swing.JPopupMenu.Separator sepVendas;
    // End of variables declaration//GEN-END:variables
}
