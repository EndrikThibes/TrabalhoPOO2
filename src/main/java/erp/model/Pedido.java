package erp.model;

import erp.util.Empresa;
import erp.util.Formatador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido implements Imprimivel {

    private int id;
    private Cliente cliente;
    private LocalDateTime dataEmissao = LocalDateTime.now();
    private FormaPagamento formaPagamento = FormaPagamento.DINHEIRO;
    private StatusPedido status = StatusPedido.ABERTO;
    /** Desconto em R$ no total do pedido. */
    private BigDecimal desconto = BigDecimal.ZERO;
    private String observacao;
    /** Total lido do banco nas listagens (que não carregam os itens). */
    private BigDecimal valorTotalGravado;
    private final List<ItemPedido> itens = new ArrayList<>();

    public void adicionarItem(ItemPedido item) {
        itens.add(item);
    }

    public void removerItem(ItemPedido item) {
        itens.remove(item);
    }

    /** Lista somente leitura: itens só entram e saem pelos métodos acima. */
    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public BigDecimal getTotalProdutos() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public BigDecimal getValorTotal() {
        if (itens.isEmpty() && valorTotalGravado != null) {
            return valorTotalGravado;
        }
        return getTotalProdutos().subtract(desconto).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTituloImpressao() {
        return "Pedido " + id;
    }

    @Override
    public String gerarTextoImpressao() {
        StringBuilder sb = new StringBuilder();
        sb.append(Formatador.centralizar(Empresa.NOME_LOJA)).append('\n');
        sb.append(Formatador.centralizar("PEDIDO DE VENDA Nº " + id)).append('\n');
        sb.append(Formatador.linha()).append('\n');
        sb.append("Data: ").append(Formatador.dataHora(dataEmissao)).append('\n');
        if (cliente != null) {
            sb.append("Cliente: ").append(cliente.getNome()).append('\n');
        }
        sb.append(Formatador.linha()).append('\n');
        Formatador.itensCupom(sb, itens);
        sb.append(Formatador.linha()).append('\n');
        sb.append(Formatador.colunas("Total produtos", Formatador.moeda(getTotalProdutos()))).append('\n');
        sb.append(Formatador.colunas("Desconto", Formatador.moeda(desconto))).append('\n');
        sb.append(Formatador.colunas("TOTAL", Formatador.moeda(getValorTotal()))).append('\n');
        sb.append("Pagamento: ").append(formaPagamento).append('\n');
        sb.append(Formatador.linha()).append('\n');
        sb.append(Formatador.centralizar("DOCUMENTO SEM VALOR FISCAL")).append('\n');
        return sb.toString();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public LocalDateTime getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDateTime dataEmissao) { this.dataEmissao = dataEmissao; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido status) { this.status = status; }
    public BigDecimal getDesconto() { return desconto; }
    public void setDesconto(BigDecimal desconto) { this.desconto = desconto; }
    public String getObservacao() { return observacao; }
    public void setValorTotalGravado(BigDecimal valorTotalGravado) { this.valorTotalGravado = valorTotalGravado; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
