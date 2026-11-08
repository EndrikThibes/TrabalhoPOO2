package erp.controller;

import erp.dao.PedidoDAO;
import erp.model.Cliente;
import erp.model.FormaPagamento;
import erp.model.Parcela;
import erp.model.Pedido;
import erp.model.StatusPedido;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Contas a receber SIMULADO: monta as parcelas em memória a partir dos
 * pedidos no crediário (3x, a cada 30 dias). Pagamentos não são gravados.
 */
public class ContasReceberController {

    public static final int PARCELAS = 3;

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final List<Parcela> parcelas = new ArrayList<>();

    public List<Parcela> carregar() {
        parcelas.clear();
        for (Pedido p : pedidoDAO.listarTodos()) {
            if (p.getFormaPagamento() == FormaPagamento.CREDIARIO && p.getStatus() != StatusPedido.CANCELADO) {
                gerarParcelas(p);
            }
        }
        Collections.sort(parcelas); // usa o compareTo da Parcela (Comparable): por vencimento
        return parcelas;
    }

    private void gerarParcelas(Pedido p) {
        BigDecimal total = p.getValorTotal();
        BigDecimal valorParcela = total.divide(BigDecimal.valueOf(PARCELAS), 2, RoundingMode.DOWN);
        BigDecimal resto = total.subtract(valorParcela.multiply(BigDecimal.valueOf(PARCELAS)));
        for (int i = 1; i <= PARCELAS; i++) {
            BigDecimal valor = valorParcela;
            if (i == 1) {
                valor = valorParcela.add(resto); // os centavos que sobram vão na 1ª parcela
            }
            parcelas.add(new Parcela(p, i, PARCELAS, p.getDataEmissao().toLocalDate().plusDays(30L * i), valor));
        }
    }

    /** Total em aberto por cliente (TreeMap: nomes em ordem alfabética). */
    public Map<String, BigDecimal> totalEmAbertoPorCliente() {
        Map<String, BigDecimal> mapa = new TreeMap<>();
        for (Parcela parcela : parcelas) {
            if (!parcela.isPaga()) {
                Cliente c = parcela.getPedido().getCliente();
                String nome = c == null ? "(sem cliente)" : c.getNome();
                if (mapa.containsKey(nome)) {
                    mapa.put(nome, mapa.get(nome).add(parcela.getValor()));
                } else {
                    mapa.put(nome, parcela.getValor());
                }
            }
        }
        return mapa;
    }

    public BigDecimal totalEmAberto() {
        BigDecimal total = BigDecimal.ZERO;
        for (Parcela p : parcelas) {
            if (!p.isPaga()) {
                total = total.add(p.getValor());
            }
        }
        return total;
    }

    /** Baixa simulada: só marca em memória. */
    public void registrarPagamento(Parcela parcela) {
        parcela.setPaga(true);
    }
}
