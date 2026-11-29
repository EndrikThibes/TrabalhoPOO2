package erp.controller;

import erp.dao.NotaFiscalDAO;
import erp.dao.PedidoDAO;
import erp.exception.ValidacaoException;
import erp.impressao.ImpressaoException;
import erp.impressao.Impressora;
import erp.impressao.ImpressoraSimulada;
import erp.model.Imprimivel;
import erp.model.NotaFiscal;
import erp.model.Pedido;
import erp.model.StatusPedido;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotaFiscalController {

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final NotaFiscalDAO notaDAO = new NotaFiscalDAO();
    // a variável é do tipo da interface: se um dia trocar por uma impressora de verdade, o resto do código não muda
    private final Impressora impressora = new ImpressoraSimulada();

    // se o status for null, lista todos
    public List<Pedido> listarPedidos(StatusPedido status) {
        List<Pedido> todos = pedidoDAO.listarTodos();
        if (status == null) {
            return todos;
        }
        List<Pedido> filtrados = new ArrayList<>();
        for (Pedido p : todos) {
            if (p.getStatus() == status) {
                filtrados.add(p);
            }
        }
        return filtrados;
    }

    /** Número da nota de cada pedido faturado: id do pedido -> "série-número". */
    public Map<Integer, String> mapaNotasPorPedido() {
        Map<Integer, String> mapa = new HashMap<>();
        for (NotaFiscal nf : notaDAO.listarTodos()) {
            mapa.put(nf.getPedido().getId(), nf.getSerie() + "-" + nf.getNumero());
        }
        return mapa;
    }

    public Pedido carregarPedido(int id) {
        return pedidoDAO.buscarPorId(id);
    }

    public NotaFiscal buscarNota(int idPedido) {
        return notaDAO.buscarPorPedido(idPedido);
    }

    /** Emite a nota de um pedido em aberto. */
    public NotaFiscal emitir(Pedido pedido) throws ValidacaoException {
        if (pedido == null) {
            throw new ValidacaoException("Selecione um pedido.");
        }
        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new ValidacaoException("Só é possível emitir nota de pedido em aberto. Este está "
                    + pedido.getStatus().getDescricao().toLowerCase() + ".");
        }
        Pedido completo = pedidoDAO.buscarPorId(pedido.getId());
        if (completo.getItens().isEmpty()) {
            throw new ValidacaoException("O pedido não tem itens.");
        }
        NotaFiscal nf = new NotaFiscal(completo);
        notaDAO.inserir(nf);
        return nf;
    }

    public String getNomeImpressora() {
        return impressora.getNome();
    }

    /** Envia qualquer documento imprimível (nota ou pedido) para a impressora. */
    public String imprimir(Imprimivel documento) throws ImpressaoException {
        return impressora.imprimir(documento);
    }
}
