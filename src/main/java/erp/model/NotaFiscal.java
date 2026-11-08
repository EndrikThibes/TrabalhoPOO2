package erp.model;

import erp.util.Empresa;
import erp.util.Formatador;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Nota fiscal simulada. A loja é física, então o sistema só "imprime" a nota
 * numa impressora simulada; não existe envio para a SEFAZ.
 */
public class NotaFiscal implements Imprimivel {

    private int id;
    private int numero;
    private int serie = 1;
    private Pedido pedido;
    private LocalDateTime dataEmissao = LocalDateTime.now();
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private StatusNota status = StatusNota.EMITIDA;

    public NotaFiscal() {
    }

    public NotaFiscal(Pedido pedido) {
        this.pedido = pedido;
        this.valorTotal = pedido.getValorTotal();
    }

    @Override
    public String getTituloImpressao() {
        return "NF " + serie + "-" + numero;
    }

    @Override
    public String gerarTextoImpressao() {
        StringBuilder sb = new StringBuilder();
        sb.append(Formatador.centralizar(Empresa.NOME_LOJA)).append('\n');
        sb.append(Formatador.centralizar("CNPJ " + Empresa.CNPJ_LOJA)).append('\n');
        sb.append(Formatador.centralizar(Empresa.ENDERECO_LOJA)).append('\n');
        sb.append(Formatador.linha()).append('\n');
        sb.append(Formatador.centralizar("NOTA FISCAL DE VENDA")).append('\n');
        sb.append(Formatador.colunas("Série " + serie + "  Nº " + String.format("%06d", numero),
                Formatador.dataHora(dataEmissao))).append('\n');
        sb.append(Formatador.linha()).append('\n');
        Cliente cliente = pedido.getCliente();
        if (cliente != null) {
            sb.append("Cliente: ").append(cliente.getNome()).append('\n');
            sb.append(cliente.getTipoPessoa().getDocumento()).append(": ")
                    .append(Formatador.documento(cliente.getCpfCnpj())).append('\n');
        } else {
            sb.append("Consumidor final").append('\n');
        }
        sb.append("Pedido: ").append(pedido.getId()).append('\n');
        sb.append(Formatador.linha()).append('\n');
        Formatador.itensCupom(sb, pedido.getItens());
        sb.append(Formatador.linha()).append('\n');
        sb.append(Formatador.colunas("Total produtos", Formatador.moeda(pedido.getTotalProdutos()))).append('\n');
        sb.append(Formatador.colunas("Desconto", Formatador.moeda(pedido.getDesconto()))).append('\n');
        sb.append(Formatador.colunas("VALOR TOTAL", Formatador.moeda(valorTotal))).append('\n');
        sb.append("Forma de pagamento: ").append(pedido.getFormaPagamento()).append('\n');
        sb.append(Formatador.linha()).append('\n');
        sb.append(Formatador.centralizar("Obrigado pela preferência!")).append('\n');
        sb.append(Formatador.centralizar(Empresa.NOME_SISTEMA)).append('\n');
        return sb.toString();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public int getSerie() { return serie; }
    public void setSerie(int serie) { this.serie = serie; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public LocalDateTime getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDateTime dataEmissao) { this.dataEmissao = dataEmissao; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public StatusNota getStatus() { return status; }
    public void setStatus(StatusNota status) { this.status = status; }
}
