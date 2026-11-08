package erp.view;

import erp.controller.NotaFiscalController;
import erp.controller.PedidoController;
import erp.controller.ProdutoController;
import erp.dao.ClienteDAO;
import erp.exception.DAOException;
import erp.exception.ValidacaoException;
import erp.impressao.ImpressaoException;
import erp.model.Cliente;
import erp.model.FormaPagamento;
import erp.model.ItemPedido;
import erp.model.Pedido;
import erp.model.Produto;
import erp.model.StatusPedido;
import erp.util.Formatador;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Pedido de venda (inspirado no "Pedido de Clientes" do Panorama).
 * Monta os itens, confere estoque e crédito e, ao gravar, baixa o estoque.
 */
public class TelaPedido extends javax.swing.JDialog {

    private final PedidoController controller = new PedidoController();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private Pedido pedido;
    private Cliente cliente;
    /** Produto escolhido na linha "Adicionar produto". */
    private Produto produtoAtual;

    public TelaPedido(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configurar();
        novo();
    }

    private void configurar() {
        for (FormaPagamento f : FormaPagamento.values()) {
            cbForma.addItem(f);
        }
        tabelaItens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaItens.setRowHeight(22);
        DefaultTableCellRenderer direita = new DefaultTableCellRenderer();
        direita.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : new int[]{0, 4, 5, 6, 7}) {
            tabelaItens.getColumnModel().getColumn(col).setCellRenderer(direita);
        }
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void novo() {
        pedido = controller.novoPedido();
        cliente = null;
        txtNumero.setText("novo");
        txtData.setText(Formatador.dataHora(pedido.getDataEmissao()));
        chkConsumidorFinal.setSelected(false);
        txtCodCliente.setText("");
        txtNomeCliente.setText("");
        txtDocCliente.setText("");
        cbForma.setSelectedItem(FormaPagamento.DINHEIRO);
        txtObservacao.setText("");
        txtDesconto.setText("0,00");
        limparProduto();
        atualizarTela();
        txtCodCliente.requestFocus();
    }

    /** Mostra os itens, totais e habilita/desabilita botões conforme a situação. */
    private void atualizarTela() {
        DefaultTableModel modelo = (DefaultTableModel) tabelaItens.getModel();
        modelo.setRowCount(0);
        int n = 1;
        for (ItemPedido item : pedido.getItens()) {
            Produto p = item.getProduto();
            modelo.addRow(new Object[]{
                n++, p.getCodigo(), p.getDescricao(), p.getUnidade().name(),
                Formatador.quantidade(item.getQuantidade()), Formatador.decimal(item.getPrecoUnitario()),
                Formatador.quantidade(item.getPercentualDesconto()), Formatador.decimal(item.getSubtotal())
            });
        }
        lblItens.setText(pedido.getItens().size() + (pedido.getItens().size() == 1 ? " item" : " itens"));
        txtTotalProdutos.setText(Formatador.decimal(pedido.getTotalProdutos()));
        txtTotal.setText(Formatador.decimal(pedido.getValorTotal()));

        boolean emEdicao = pedido.getId() == 0;
        StatusPedido status = pedido.getStatus();
        lblStatus.setText(emEdicao ? "Novo" : status.getDescricao());
        lblStatus.setForeground(emEdicao ? new Color(0, 90, 160)
                : status == StatusPedido.CANCELADO ? new Color(190, 0, 0) : new Color(0, 130, 60));
        for (JComponent c : new JComponent[]{txtCodCliente, btnBuscarCliente, chkConsumidorFinal, txtCodProduto,
            btnBuscarProduto, txtQuantidade, txtDescItem, btnAdicionar, btnRemoverItem, cbForma, txtObservacao,
            txtDesconto, btnGravar}) {
            c.setEnabled(emEdicao);
        }
        btnCancelarPedido.setEnabled(!emEdicao && status != StatusPedido.CANCELADO);
        btnImprimir.setEnabled(!pedido.getItens().isEmpty());
        btnEmitirNota.setEnabled(!emEdicao && status == StatusPedido.ABERTO);
    }

    // ---------- cliente ----------

    private void buscarClientePorCodigo() {
        String texto = txtCodCliente.getText().trim();
        if (texto.isEmpty()) {
            selecionarCliente();
            return;
        }
        try {
            Cliente c = clienteDAO.buscarPorId(Integer.parseInt(texto));
            if (c == null || !c.isAtivo()) {
                Mensagens.aviso(this, "Cliente " + texto + " não encontrado ou inativo.");
                return;
            }
            definirCliente(c);
        } catch (NumberFormatException e) {
            Mensagens.aviso(this, "Digite o código do cliente (número) ou clique em Buscar.");
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void selecionarCliente() {
        ConsultaClientes consulta = new ConsultaClientes(null, true, true);
        consulta.setVisible(true);
        if (consulta.getClienteSelecionado() != null) {
            definirCliente(clienteDAO.buscarPorId(consulta.getClienteSelecionado().getId()));
        }
    }

    private void definirCliente(Cliente c) {
        cliente = c;
        chkConsumidorFinal.setSelected(false);
        txtCodCliente.setText(String.valueOf(c.getId()));
        txtNomeCliente.setText(c.getNome());
        txtDocCliente.setText(c.getCpfCnpj());
        txtCodProduto.requestFocus();
    }

    // ---------- itens ----------

    private void buscarProdutoPorCodigo() {
        if (txtCodProduto.getText().isBlank()) {
            selecionarProduto();
            return;
        }
        try {
            mostrarProduto(controller.buscarProduto(txtCodProduto.getText()));
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            txtCodProduto.selectAll();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void selecionarProduto() {
        ConsultaProdutos consulta = new ConsultaProdutos(null, true, true);
        consulta.setVisible(true);
        Produto p = consulta.getProdutoSelecionado();
        if (p != null) {
            if (!p.isAtivo()) {
                Mensagens.aviso(this, "O produto " + p.getDescricao() + " está inativo.");
                return;
            }
            mostrarProduto(p);
        }
    }

    private void mostrarProduto(Produto p) {
        produtoAtual = p;
        txtCodProduto.setText(p.getCodigo());
        txtDescProduto.setText(p.getDescricao() + "  (estoque: " + Formatador.quantidade(p.getEstoque())
                + " " + p.getUnidade().name() + ")");
        txtPreco.setText(Formatador.decimal(p.getPrecoVenda()));
        txtQuantidade.setText("1");
        txtDescItem.setText("0");
        txtQuantidade.requestFocus();
        txtQuantidade.selectAll();
    }

    private void limparProduto() {
        produtoAtual = null;
        txtCodProduto.setText("");
        txtDescProduto.setText("");
        txtPreco.setText("");
        txtQuantidade.setText("");
        txtDescItem.setText("");
    }

    private void adicionarItem() {
        if (produtoAtual == null) {
            Mensagens.aviso(this, "Escolha um produto pelo código ou pelo botão Buscar.");
            txtCodProduto.requestFocus();
            return;
        }
        try {
            BigDecimal qtd = ProdutoController.converter(txtQuantidade.getText(), "Quantidade", "quantidade");
            BigDecimal desc = ProdutoController.converter(txtDescItem.getText(), "% Desconto", "desconto");
            controller.adicionarItem(pedido, produtoAtual, qtd, desc);
            limparProduto();
            atualizarTela();
            txtCodProduto.requestFocus();
        } catch (ValidacaoException e) { // inclui EstoqueInsuficienteException
            Mensagens.aviso(this, e.getMessage());
            txtQuantidade.requestFocus();
            txtQuantidade.selectAll();
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void removerItem() {
        int linha = tabelaItens.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Selecione o item que deseja remover.");
            return;
        }
        try {
            controller.removerItem(pedido, pedido.getItens().get(linha));
            aplicarDesconto();
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
        }
    }

    private void aplicarDesconto() {
        try {
            controller.definirDesconto(pedido,
                    ProdutoController.converter(txtDesconto.getText(), "Desconto", "descontoPedido"));
        } catch (ValidacaoException e) {
            pedido.setDesconto(BigDecimal.ZERO);
            txtDesconto.setText("0,00");
            Mensagens.aviso(this, e.getMessage());
        }
        atualizarTela();
    }

    // ---------- ações do pedido ----------

    private void gravar() {
        try {
            if (!chkConsumidorFinal.isSelected() && cliente == null) {
                throw new ValidacaoException("Escolha o cliente ou marque \"Venda a consumidor final\".", "cliente");
            }
            controller.definirDesconto(pedido,
                    ProdutoController.converter(txtDesconto.getText(), "Desconto", "descontoPedido"));
            controller.gravar(pedido, chkConsumidorFinal.isSelected() ? null : cliente,
                    (FormaPagamento) cbForma.getSelectedItem(), txtObservacao.getText().trim());
            txtNumero.setText(String.valueOf(pedido.getId()));
            atualizarTela();
            if (Mensagens.confirmar(this, "Pedido " + pedido.getId() + " gravado e estoque baixado.\n"
                    + "Deseja emitir a nota fiscal agora?")) {
                emitirNota();
            }
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
            if ("cliente".equals(e.getCampo())) {
                txtCodCliente.requestFocus();
            }
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void abrir() {
        String numero = JOptionPane.showInputDialog(this, "Número do pedido:", "Abrir pedido", JOptionPane.QUESTION_MESSAGE);
        if (numero == null || numero.isBlank()) {
            return;
        }
        try {
            Pedido p = controller.buscarPedido(Integer.parseInt(numero.trim()));
            if (p == null) {
                Mensagens.aviso(this, "Pedido " + numero + " não encontrado.");
                return;
            }
            mostrarPedido(p);
        } catch (NumberFormatException e) {
            Mensagens.aviso(this, "Digite só o número do pedido.");
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    /** Mostra um pedido já gravado (somente leitura). */
    public void mostrarPedido(Pedido p) {
        pedido = p;
        cliente = p.getCliente();
        txtNumero.setText(String.valueOf(p.getId()));
        txtData.setText(Formatador.dataHora(p.getDataEmissao()));
        chkConsumidorFinal.setSelected(cliente == null);
        txtCodCliente.setText(cliente == null ? "" : String.valueOf(cliente.getId()));
        txtNomeCliente.setText(cliente == null ? "CONSUMIDOR FINAL" : cliente.getNome());
        txtDocCliente.setText(cliente == null ? "" : cliente.getCpfCnpj());
        cbForma.setSelectedItem(p.getFormaPagamento());
        txtObservacao.setText(p.getObservacao() == null ? "" : p.getObservacao());
        txtDesconto.setText(Formatador.decimal(p.getDesconto()));
        limparProduto();
        atualizarTela();
    }

    private void cancelarPedido() {
        if (!Mensagens.confirmar(this, "Cancelar o pedido " + pedido.getId() + "?\nO estoque dos produtos será devolvido"
                + (pedido.getStatus() == StatusPedido.FATURADO ? " e a nota fiscal será cancelada." : "."))) {
            return;
        }
        try {
            controller.cancelar(pedido);
            atualizarTela();
            Mensagens.info(this, "Pedido cancelado.");
        } catch (ValidacaoException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (DAOException e) {
            Mensagens.erro(this, e);
        }
    }

    private void imprimir() {
        try {
            String arquivo = new NotaFiscalController().imprimir(pedido);
            Mensagens.info(this, "Pedido enviado para a impressora.\nArquivo: " + arquivo);
        } catch (ImpressaoException e) {
            Mensagens.erro(this, e);
        }
    }

    private void emitirNota() {
        new TelaNotaFiscal(null, true, pedido.getId()).setVisible(true);
        try {
            mostrarPedido(controller.buscarPedido(pedido.getId()));
        } catch (DAOException e) {
            Mensagens.erro(this, e);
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

        pnlPrincipal = new javax.swing.JPanel();
        lblNumero = new javax.swing.JLabel();
        txtNumero = new javax.swing.JTextField();
        lblData = new javax.swing.JLabel();
        txtData = new javax.swing.JTextField();
        chkConsumidorFinal = new javax.swing.JCheckBox();
        lblStatus = new javax.swing.JLabel();
        lblCliente = new javax.swing.JLabel();
        txtCodCliente = new javax.swing.JTextField();
        btnBuscarCliente = new javax.swing.JButton();
        txtNomeCliente = new javax.swing.JTextField();
        lblDocCliente = new javax.swing.JLabel();
        txtDocCliente = new javax.swing.JTextField();
        pnlItem = new javax.swing.JPanel();
        lblCodProduto = new javax.swing.JLabel();
        txtCodProduto = new javax.swing.JTextField();
        btnBuscarProduto = new javax.swing.JButton();
        lblDescProduto = new javax.swing.JLabel();
        txtDescProduto = new javax.swing.JTextField();
        lblPreco = new javax.swing.JLabel();
        txtPreco = new javax.swing.JTextField();
        lblQuantidade = new javax.swing.JLabel();
        txtQuantidade = new javax.swing.JTextField();
        lblDescItem = new javax.swing.JLabel();
        txtDescItem = new javax.swing.JTextField();
        btnAdicionar = new javax.swing.JButton();
        scrollItens = new javax.swing.JScrollPane();
        tabelaItens = new javax.swing.JTable();
        btnRemoverItem = new javax.swing.JButton();
        lblItens = new javax.swing.JLabel();
        lblForma = new javax.swing.JLabel();
        cbForma = new javax.swing.JComboBox<>();
        lblObservacao = new javax.swing.JLabel();
        txtObservacao = new javax.swing.JTextField();
        lblDesconto = new javax.swing.JLabel();
        txtDesconto = new javax.swing.JTextField();
        lblTotalProdutos = new javax.swing.JLabel();
        txtTotalProdutos = new javax.swing.JTextField();
        lblTotal = new javax.swing.JLabel();
        txtTotal = new javax.swing.JTextField();
        separador = new javax.swing.JSeparator();
        btnNovo = new javax.swing.JButton();
        btnAbrir = new javax.swing.JButton();
        btnGravar = new javax.swing.JButton();
        btnCancelarPedido = new javax.swing.JButton();
        btnImprimir = new javax.swing.JButton();
        btnEmitirNota = new javax.swing.JButton();
        btnSair = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pedido de venda");
        setResizable(false);

        pnlPrincipal.setPreferredSize(new java.awt.Dimension(960, 625));
        pnlPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblNumero.setForeground(new java.awt.Color(204, 0, 0));
        lblNumero.setText("Número");
        pnlPrincipal.add(lblNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 15, -1, -1));

        txtNumero.setEditable(false);
        txtNumero.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtNumero, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 35, 90, 28));

        lblData.setText("Data de emissão");
        pnlPrincipal.add(lblData, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 15, -1, -1));

        txtData.setEditable(false);
        pnlPrincipal.add(txtData, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 35, 140, 28));

        chkConsumidorFinal.setText("Venda a consumidor final (sem cliente)");
        chkConsumidorFinal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkConsumidorFinalActionPerformed(evt);
            }
        });
        pnlPrincipal.add(chkConsumidorFinal, new org.netbeans.lib.awtextra.AbsoluteConstraints(275, 37, -1, -1));

        lblStatus.setFont(new java.awt.Font("Segoe UI", 3, 20)); // NOI18N
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStatus.setText("Novo");
        lblStatus.setBorder(javax.swing.BorderFactory.createTitledBorder("Situação"));
        pnlPrincipal.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(745, 20, 200, 44));

        lblCliente.setForeground(new java.awt.Color(204, 0, 0));
        lblCliente.setText("Cliente");
        pnlPrincipal.add(lblCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 72, -1, -1));

        txtCodCliente.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCodCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodClienteKeyPressed(evt);
            }
        });
        pnlPrincipal.add(txtCodCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 92, 90, 28));

        btnBuscarCliente.setText("Buscar");
        btnBuscarCliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarClienteActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 92, 80, 28));

        txtNomeCliente.setEditable(false);
        pnlPrincipal.add(txtNomeCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(195, 92, 450, 28));

        lblDocCliente.setText("CPF / CNPJ");
        pnlPrincipal.add(lblDocCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(655, 72, -1, -1));

        txtDocCliente.setEditable(false);
        pnlPrincipal.add(txtDocCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(655, 92, 290, 28));

        pnlItem.setBorder(javax.swing.BorderFactory.createTitledBorder("Adicionar produto"));
        pnlItem.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCodProduto.setText("Código");
        pnlItem.add(lblCodProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 20, -1, -1));

        txtCodProduto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodProdutoKeyPressed(evt);
            }
        });
        pnlItem.add(txtCodProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 40, 90, 28));

        btnBuscarProduto.setText("Buscar");
        btnBuscarProduto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarProdutoActionPerformed(evt);
            }
        });
        pnlItem.add(btnBuscarProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(107, 40, 80, 28));

        lblDescProduto.setText("Descrição");
        pnlItem.add(lblDescProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 20, -1, -1));

        txtDescProduto.setEditable(false);
        pnlItem.add(txtDescProduto, new org.netbeans.lib.awtextra.AbsoluteConstraints(192, 40, 330, 28));

        lblPreco.setText("Preço unit.");
        pnlItem.add(lblPreco, new org.netbeans.lib.awtextra.AbsoluteConstraints(527, 20, -1, -1));

        txtPreco.setEditable(false);
        txtPreco.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlItem.add(txtPreco, new org.netbeans.lib.awtextra.AbsoluteConstraints(527, 40, 95, 28));

        lblQuantidade.setText("Quantidade");
        pnlItem.add(lblQuantidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 20, -1, -1));

        txtQuantidade.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtQuantidade.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtQuantidadeKeyPressed(evt);
            }
        });
        pnlItem.add(txtQuantidade, new org.netbeans.lib.awtextra.AbsoluteConstraints(627, 40, 90, 28));

        lblDescItem.setText("% Desc.");
        pnlItem.add(lblDescItem, new org.netbeans.lib.awtextra.AbsoluteConstraints(722, 20, -1, -1));

        txtDescItem.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtDescItem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescItemKeyPressed(evt);
            }
        });
        pnlItem.add(txtDescItem, new org.netbeans.lib.awtextra.AbsoluteConstraints(722, 40, 70, 28));

        btnAdicionar.setText("Adicionar");
        btnAdicionar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdicionarActionPerformed(evt);
            }
        });
        pnlItem.add(btnAdicionar, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 40, 125, 28));

        pnlPrincipal.add(pnlItem, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 940, 82));

        tabelaItens.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Item", "Código", "Descrição", "Un", "Quantidade", "Preço unit.", "% Desc.", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelaItens.getTableHeader().setReorderingAllowed(false);
        scrollItens.setViewportView(tabelaItens);
        if (tabelaItens.getColumnModel().getColumnCount() > 0) {
            tabelaItens.getColumnModel().getColumn(0).setPreferredWidth(40);
            tabelaItens.getColumnModel().getColumn(1).setPreferredWidth(70);
            tabelaItens.getColumnModel().getColumn(2).setPreferredWidth(320);
            tabelaItens.getColumnModel().getColumn(3).setPreferredWidth(40);
            tabelaItens.getColumnModel().getColumn(4).setPreferredWidth(90);
            tabelaItens.getColumnModel().getColumn(5).setPreferredWidth(90);
            tabelaItens.getColumnModel().getColumn(6).setPreferredWidth(70);
            tabelaItens.getColumnModel().getColumn(7).setPreferredWidth(100);
        }

        pnlPrincipal.add(scrollItens, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 940, 230));

        btnRemoverItem.setText("Remover item");
        btnRemoverItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoverItemActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnRemoverItem, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 456, 130, 28));

        lblItens.setText("0 itens");
        pnlPrincipal.add(lblItens, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 462, 300, -1));

        lblForma.setForeground(new java.awt.Color(204, 0, 0));
        lblForma.setText("Forma de pagamento");
        pnlPrincipal.add(lblForma, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 495, -1, -1));

        pnlPrincipal.add(cbForma, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 515, 200, 28));

        lblObservacao.setText("Observação");
        pnlPrincipal.add(lblObservacao, new org.netbeans.lib.awtextra.AbsoluteConstraints(225, 495, -1, -1));

        pnlPrincipal.add(txtObservacao, new org.netbeans.lib.awtextra.AbsoluteConstraints(225, 515, 380, 28));

        lblDesconto.setText("Desconto R$");
        pnlPrincipal.add(lblDesconto, new org.netbeans.lib.awtextra.AbsoluteConstraints(615, 495, -1, -1));

        txtDesconto.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtDesconto.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtDescontoFocusLost(evt);
            }
        });
        pnlPrincipal.add(txtDesconto, new org.netbeans.lib.awtextra.AbsoluteConstraints(615, 515, 100, 28));

        lblTotalProdutos.setText("Produtos R$");
        pnlPrincipal.add(lblTotalProdutos, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 495, -1, -1));

        txtTotalProdutos.setEditable(false);
        txtTotalProdutos.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        pnlPrincipal.add(txtTotalProdutos, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 515, 100, 28));

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTotal.setText("R$ Total");
        pnlPrincipal.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(825, 495, -1, -1));

        txtTotal.setEditable(false);
        txtTotal.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotal.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        pnlPrincipal.add(txtTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(825, 515, 120, 28));

        pnlPrincipal.add(separador, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 560, 940, 10));

        btnNovo.setText("Novo");
        btnNovo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNovoActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnNovo, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 575, 100, 34));

        btnAbrir.setText("Abrir pedido");
        btnAbrir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnAbrir, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 575, 115, 34));

        btnGravar.setText("Gravar");
        btnGravar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGravarActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnGravar, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 575, 100, 34));

        btnCancelarPedido.setText("Cancelar pedido");
        btnCancelarPedido.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarPedidoActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnCancelarPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(435, 575, 130, 34));

        btnImprimir.setText("Imprimir");
        btnImprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImprimirActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnImprimir, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 575, 100, 34));

        btnEmitirNota.setText("Emitir nota");
        btnEmitirNota.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEmitirNotaActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnEmitirNota, new org.netbeans.lib.awtextra.AbsoluteConstraints(675, 575, 110, 34));

        btnSair.setText("Sair");
        btnSair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSairActionPerformed(evt);
            }
        });
        pnlPrincipal.add(btnSair, new org.netbeans.lib.awtextra.AbsoluteConstraints(845, 575, 100, 34));

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void chkConsumidorFinalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkConsumidorFinalActionPerformed
        if (chkConsumidorFinal.isSelected()) {
            cliente = null;
            txtCodCliente.setText("");
            txtNomeCliente.setText("CONSUMIDOR FINAL");
            txtDocCliente.setText("");
            txtCodProduto.requestFocus();
        } else {
            txtNomeCliente.setText("");
        }
    }//GEN-LAST:event_chkConsumidorFinalActionPerformed

    private void txtCodClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodClienteKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarClientePorCodigo();
        }
    }//GEN-LAST:event_txtCodClienteKeyPressed

    private void btnBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarClienteActionPerformed
        selecionarCliente();
    }//GEN-LAST:event_btnBuscarClienteActionPerformed

    private void txtCodProdutoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodProdutoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarProdutoPorCodigo();
        }
    }//GEN-LAST:event_txtCodProdutoKeyPressed

    private void btnBuscarProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarProdutoActionPerformed
        selecionarProduto();
    }//GEN-LAST:event_btnBuscarProdutoActionPerformed

    private void txtQuantidadeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtQuantidadeKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescItem.requestFocus();
            txtDescItem.selectAll();
        }
    }//GEN-LAST:event_txtQuantidadeKeyPressed

    private void txtDescItemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescItemKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            adicionarItem();
        }
    }//GEN-LAST:event_txtDescItemKeyPressed

    private void btnAdicionarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdicionarActionPerformed
        adicionarItem();
    }//GEN-LAST:event_btnAdicionarActionPerformed

    private void btnRemoverItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoverItemActionPerformed
        removerItem();
    }//GEN-LAST:event_btnRemoverItemActionPerformed

    private void txtDescontoFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDescontoFocusLost
        if (pedido.getId() == 0) {
            aplicarDesconto();
        }
    }//GEN-LAST:event_txtDescontoFocusLost

    private void btnNovoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNovoActionPerformed
        novo();
    }//GEN-LAST:event_btnNovoActionPerformed

    private void btnAbrirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbrirActionPerformed
        abrir();
    }//GEN-LAST:event_btnAbrirActionPerformed

    private void btnGravarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGravarActionPerformed
        gravar();
    }//GEN-LAST:event_btnGravarActionPerformed

    private void btnCancelarPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarPedidoActionPerformed
        cancelarPedido();
    }//GEN-LAST:event_btnCancelarPedidoActionPerformed

    private void btnImprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprimirActionPerformed
        imprimir();
    }//GEN-LAST:event_btnImprimirActionPerformed

    private void btnEmitirNotaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEmitirNotaActionPerformed
        emitirNota();
    }//GEN-LAST:event_btnEmitirNotaActionPerformed

    private void btnSairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSairActionPerformed
        dispose();
    }//GEN-LAST:event_btnSairActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnAdicionar;
    private javax.swing.JButton btnBuscarCliente;
    private javax.swing.JButton btnBuscarProduto;
    private javax.swing.JButton btnCancelarPedido;
    private javax.swing.JButton btnEmitirNota;
    private javax.swing.JButton btnGravar;
    private javax.swing.JButton btnImprimir;
    private javax.swing.JButton btnNovo;
    private javax.swing.JButton btnRemoverItem;
    private javax.swing.JButton btnSair;
    private javax.swing.JComboBox<erp.model.FormaPagamento> cbForma;
    private javax.swing.JCheckBox chkConsumidorFinal;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblCodProduto;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblDescItem;
    private javax.swing.JLabel lblDescProduto;
    private javax.swing.JLabel lblDesconto;
    private javax.swing.JLabel lblDocCliente;
    private javax.swing.JLabel lblForma;
    private javax.swing.JLabel lblItens;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblObservacao;
    private javax.swing.JLabel lblPreco;
    private javax.swing.JLabel lblQuantidade;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalProdutos;
    private javax.swing.JPanel pnlItem;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JScrollPane scrollItens;
    private javax.swing.JSeparator separador;
    private javax.swing.JTable tabelaItens;
    private javax.swing.JTextField txtCodCliente;
    private javax.swing.JTextField txtCodProduto;
    private javax.swing.JTextField txtData;
    private javax.swing.JTextField txtDescItem;
    private javax.swing.JTextField txtDescProduto;
    private javax.swing.JTextField txtDesconto;
    private javax.swing.JTextField txtDocCliente;
    private javax.swing.JTextField txtNomeCliente;
    private javax.swing.JTextField txtNumero;
    private javax.swing.JTextField txtObservacao;
    private javax.swing.JTextField txtPreco;
    private javax.swing.JTextField txtQuantidade;
    private javax.swing.JTextField txtTotal;
    private javax.swing.JTextField txtTotalProdutos;
    // End of variables declaration//GEN-END:variables
}
