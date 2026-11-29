package erp.controller;

import erp.dao.PedidoDAO;
import erp.dao.ProdutoDAO;
import erp.exception.EstoqueInsuficienteException;
import erp.exception.ValidacaoException;
import erp.model.Cliente;
import erp.model.FormaPagamento;
import erp.model.ItemPedido;
import erp.model.Pedido;
import erp.model.Produto;
import erp.model.StatusPedido;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Regras do pedido de venda: montar itens, conferir estoque e crédito,
 * gravar (baixando o estoque) e cancelar.
 */
public class PedidoController {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    /** Cache dos produtos já buscados por código, para não ir ao banco a cada item. */
    private final Map<String, Produto> cacheProdutos = new HashMap<>();
    /** Ids dos produtos que já estão no pedido: um Set não deixa repetir. */
    private final Set<Integer> produtosNoPedido = new HashSet<>();

    public Pedido novoPedido() {
        produtosNoPedido.clear();
        cacheProdutos.clear();
        return new Pedido();
    }

    public Pedido buscarPedido(int numero) {
        return pedidoDAO.buscarPorId(numero);
    }

    /** Busca um produto ativo pelo código digitado (usa o cache). */
    public Produto buscarProduto(String codigo) throws ValidacaoException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacaoException("Informe o código do produto.", "produto");
        }
        Produto p = cacheProdutos.computeIfAbsent(codigo.trim(), produtoDAO::buscarPorCodigo);
        if (p == null) {
            cacheProdutos.remove(codigo.trim());
            throw new ValidacaoException("Produto " + codigo + " não encontrado.", "produto");
        }
        if (!p.isAtivo()) {
            throw new ValidacaoException("O produto " + p.getDescricao() + " está inativo.", "produto");
        }
        return p;
    }

    /**
     * Adiciona o produto ao pedido. Se ele já estiver no pedido, soma a quantidade
     * no item existente.
     */
    public void adicionarItem(Pedido pedido, Produto produto, BigDecimal quantidade, BigDecimal percentualDesconto)
            throws ValidacaoException {
        if (pedido.getId() != 0) {
            throw new ValidacaoException("Pedido já gravado não pode ser alterado.");
        }
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new ValidacaoException("Informe uma quantidade maior que zero.", "quantidade");
        }
        if (percentualDesconto.signum() < 0 || percentualDesconto.compareTo(CEM) >= 0) {
            throw new ValidacaoException("O desconto do item deve ficar entre 0% e 99%.", "desconto");
        }
        // estoque atualizado do banco, não o do cache
        Produto atual = produtoDAO.buscarPorId(produto.getId());
        ItemPedido existente = null;
        if (produtosNoPedido.contains(produto.getId())) {
            for (ItemPedido item : pedido.getItens()) {
                if (item.getProduto().getId() == produto.getId()) {
                    existente = item;
                }
            }
        }
        BigDecimal total = existente == null ? quantidade : existente.getQuantidade().add(quantidade);
        if (!atual.temEstoque(total)) {
            throw new EstoqueInsuficienteException(atual, total);
        }
        if (existente != null) {
            existente.setQuantidade(total);
            existente.setPercentualDesconto(percentualDesconto);
        } else {
            ItemPedido item = new ItemPedido(atual, quantidade);
            item.setPercentualDesconto(percentualDesconto);
            pedido.adicionarItem(item);
            produtosNoPedido.add(atual.getId());
        }
    }

    public void removerItem(Pedido pedido, ItemPedido item) throws ValidacaoException {
        if (pedido.getId() != 0) {
            throw new ValidacaoException("Pedido já gravado não pode ser alterado.");
        }
        pedido.removerItem(item);
        produtosNoPedido.remove(item.getProduto().getId());
    }

    public void definirDesconto(Pedido pedido, BigDecimal desconto) throws ValidacaoException {
        if (desconto.signum() < 0) {
            throw new ValidacaoException("O desconto não pode ser negativo.", "descontoPedido");
        }
        if (desconto.compareTo(pedido.getTotalProdutos()) > 0) {
            throw new ValidacaoException("O desconto é maior que o total dos produtos.", "descontoPedido");
        }
        pedido.setDesconto(desconto);
    }

    /** Confere tudo e grava. O DAO baixa o estoque na mesma transação. */
    public void gravar(Pedido pedido, Cliente cliente, FormaPagamento forma, String observacao)
            throws ValidacaoException {
        if (pedido.getId() != 0) {
            throw new ValidacaoException("Este pedido já foi gravado.");
        }
        if (pedido.getItens().isEmpty()) {
            throw new ValidacaoException("Adicione pelo menos um produto.", "produto");
        }
        if (forma == null) {
            throw new ValidacaoException("Escolha a forma de pagamento.", "forma");
        }
        if (forma.isAPrazo()) {
            if (cliente == null) {
                throw new ValidacaoException("Venda no crediário precisa de um cliente cadastrado.", "cliente");
            }
            if (pedido.getValorTotal().compareTo(cliente.getLimiteCredito()) > 0) {
                throw new ValidacaoException("O total passa do limite de crédito do cliente ("
                        + erp.util.Formatador.moeda(cliente.getLimiteCredito()) + ").", "forma");
            }
        }
        if (cliente != null && !cliente.isAtivo()) {
            throw new ValidacaoException("O cliente " + cliente.getNome() + " está inativo.", "cliente");
        }
        pedido.setCliente(cliente);
        pedido.setFormaPagamento(forma);
        pedido.setObservacao(observacao);
        pedido.setStatus(StatusPedido.ABERTO);
        pedidoDAO.inserir(pedido);
        cacheProdutos.clear(); // estoques mudaram
    }

    public void cancelar(Pedido pedido) throws ValidacaoException {
        if (pedido.getId() == 0) {
            throw new ValidacaoException("O pedido ainda não foi gravado.");
        }
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new ValidacaoException("O pedido já está cancelado.");
        }
        pedidoDAO.cancelar(pedido);
    }
}
