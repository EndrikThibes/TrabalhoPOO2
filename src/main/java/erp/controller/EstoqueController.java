package erp.controller;

import erp.dao.EntradaEstoqueDAO;
import erp.dao.FornecedorDAO;
import erp.dao.ProdutoDAO;
import erp.exception.ValidacaoException;
import erp.impressao.ImpressaoException;
import erp.impressao.Impressora;
import erp.impressao.ImpressoraSimulada;
import erp.model.Imprimivel;
import erp.model.Categoria;
import erp.model.EntradaEstoque;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.model.RelatorioEstoqueBaixo;
import erp.util.Formatador;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Entrada de mercadoria e relatório de estoque baixo. */
public class EstoqueController {

    private final EntradaEstoqueDAO entradaDAO = new EntradaEstoqueDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();
    private final Impressora impressora = new ImpressoraSimulada();

    public List<Fornecedor> listarFornecedores() {
        return fornecedorDAO.listarAtivos();
    }

    public List<EntradaEstoque> listarEntradas() {
        return entradaDAO.listarTodos();
    }

    public Produto buscarProduto(String codigo) throws ValidacaoException {
        Produto p = codigo == null || codigo.isBlank() ? null : produtoDAO.buscarPorCodigo(codigo);
        if (p == null) {
            throw new ValidacaoException("Produto " + codigo + " não encontrado.", "produto");
        }
        return p;
    }

    /** Registra a entrada: soma no estoque e atualiza o preço de custo. */
    public EntradaEstoque registrarEntrada(Produto produto, Fornecedor fornecedor, BigDecimal quantidade,
            BigDecimal custoUnitario) throws ValidacaoException {
        if (produto == null) {
            throw new ValidacaoException("Escolha o produto.", "produto");
        }
        if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("A quantidade deve ser maior que zero.", "quantidade");
        }
        if (custoUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("Informe o custo unitário da compra.", "custo");
        }
        if (custoUnitario.compareTo(produto.getPrecoVenda()) > 0) {
            throw new ValidacaoException("O custo informado é maior que o preço de venda ("
                    + Formatador.moeda(produto.getPrecoVenda()) + "). Ajuste o preço no cadastro antes.", "custo");
        }
        EntradaEstoque e = new EntradaEstoque();
        e.setProduto(produto);
        e.setFornecedor(fornecedor);
        e.setQuantidade(quantidade);
        e.setCustoUnitario(custoUnitario);
        entradaDAO.inserir(e);
        return e;
    }

    /**
     * Agrupa os produtos com estoque baixo por categoria (Map: categoria -> lista de produtos).
     * O TreeMap deixa as categorias na mesma ordem em que estão no enum.
     */
    public RelatorioEstoqueBaixo gerarRelatorioEstoqueBaixo() {
        Map<Categoria, List<Produto>> grupos = new TreeMap<>();
        for (Produto p : produtoDAO.listarEstoqueBaixo()) {
            if (!grupos.containsKey(p.getCategoria())) {
                grupos.put(p.getCategoria(), new ArrayList<>());
            }
            grupos.get(p.getCategoria()).add(p);
        }
        // dentro de cada categoria, quem está mais longe do mínimo vem primeiro
        for (List<Produto> lista : grupos.values()) {
            Collections.sort(lista, (a, b) -> {
                BigDecimal faltaA = a.getEstoqueMinimo().subtract(a.getEstoque());
                BigDecimal faltaB = b.getEstoqueMinimo().subtract(b.getEstoque());
                return faltaB.compareTo(faltaA);
            });
        }
        return new RelatorioEstoqueBaixo(grupos);
    }

    public String imprimir(Imprimivel documento) throws ImpressaoException {
        return impressora.imprimir(documento);
    }
}
