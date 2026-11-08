package erp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Parcela de uma venda no crediário. Não é gravada no banco: o módulo de
 * contas a receber é simulado (mock) a partir dos pedidos.
 */
public class Parcela implements Comparable<Parcela> {

    public enum Situacao { ABERTA, VENCIDA, PAGA }

    private final Pedido pedido;
    private final int numero;
    private final int totalParcelas;
    private final LocalDate vencimento;
    private final BigDecimal valor;
    private boolean paga;

    public Parcela(Pedido pedido, int numero, int totalParcelas, LocalDate vencimento, BigDecimal valor) {
        this.pedido = pedido;
        this.numero = numero;
        this.totalParcelas = totalParcelas;
        this.vencimento = vencimento;
        this.valor = valor;
    }

    public Situacao getSituacao() {
        if (paga) {
            return Situacao.PAGA;
        }
        return vencimento.isBefore(LocalDate.now()) ? Situacao.VENCIDA : Situacao.ABERTA;
    }

    /** Ordem natural: vencimento mais próximo primeiro. */
    @Override
    public int compareTo(Parcela outra) {
        return vencimento.compareTo(outra.vencimento);
    }

    public Pedido getPedido() { return pedido; }
    public int getNumero() { return numero; }
    public int getTotalParcelas() { return totalParcelas; }
    public LocalDate getVencimento() { return vencimento; }
    public BigDecimal getValor() { return valor; }
    public boolean isPaga() { return paga; }
    public void setPaga(boolean paga) { this.paga = paga; }
}
