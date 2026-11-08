package erp.controller;

import erp.dao.FornecedorDAO;
import erp.dao.ProdutoDAO;
import erp.exception.ValidacaoException;
import erp.model.Categoria;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.util.Formatador;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ProdutoController {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();

    /** Opções do combo "Ordenar por": nome da opção -> Comparator. LinkedHashMap mantém a ordem de inserção. */
    private final Map<String, Comparator<Produto>> ordenacoes = new LinkedHashMap<>();

    public ProdutoController() {
        ordenacoes.put("Descrição", Comparator.naturalOrder()); // usa o compareTo de Produto (Comparable)
        ordenacoes.put("Código", Comparator.comparing(Produto::getCodigo));
        ordenacoes.put("Categoria", Comparator.comparing(Produto::getCategoria)
                .thenComparing(Comparator.naturalOrder()));
        ordenacoes.put("Menor preço", Comparator.comparing(Produto::getPrecoVenda));
        ordenacoes.put("Maior preço", Comparator.comparing(Produto::getPrecoVenda).reversed());
        ordenacoes.put("Menor estoque", (a, b) -> a.getEstoque().compareTo(b.getEstoque()));
    }

    public Set<String> getOpcoesOrdenacao() {
        return ordenacoes.keySet();
    }

    public List<Produto> listarTodos() {
        return produtoDAO.listarTodos();
    }

    public List<Fornecedor> listarFornecedores() {
        return fornecedorDAO.listarAtivos();
    }

    public Produto buscarPorId(int id) {
        return produtoDAO.buscarPorId(id);
    }

    /**
     * Filtra e ordena em memória a lista já carregada do banco, para a
     * consulta responder enquanto o usuário digita.
     */
    public List<Produto> filtrar(List<Produto> produtos, String texto, boolean porCodigo, Categoria categoria,
            boolean incluirInativos, boolean somenteEstoqueBaixo, String ordenacao) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();
        return produtos.stream()
                .filter(p -> incluirInativos || p.isAtivo())
                .filter(p -> categoria == null || p.getCategoria() == categoria)
                .filter(p -> !somenteEstoqueBaixo || p.isEstoqueBaixo())
                .filter(p -> busca.isEmpty()
                        || (porCodigo ? p.getCodigo().toLowerCase().startsWith(busca)
                                : p.getDescricao().toLowerCase().contains(busca)))
                .sorted(ordenacoes.getOrDefault(ordenacao, Comparator.naturalOrder()))
                .collect(Collectors.toList());
    }

    /** Grava (insere ou atualiza) depois de validar as regras do cadastro. */
    public void salvar(Produto p) throws ValidacaoException {
        validar(p);
        if (p.getId() == 0) {
            produtoDAO.inserir(p);
        } else {
            produtoDAO.atualizar(p);
        }
    }

    private void validar(Produto p) throws ValidacaoException {
        if (p.getCodigo() == null || p.getCodigo().isBlank()) {
            throw new ValidacaoException("Informe o código do produto.", "codigo");
        }
        if (produtoDAO.existeCodigo(p.getCodigo(), p.getId())) {
            throw new ValidacaoException("Já existe outro produto com o código " + p.getCodigo() + ".", "codigo");
        }
        if (p.getDescricao() == null || p.getDescricao().trim().length() < 3) {
            throw new ValidacaoException("Informe a descrição do produto (mínimo 3 letras).", "descricao");
        }
        if (p.getUnidade() == null) {
            throw new ValidacaoException("Escolha a unidade.", "unidade");
        }
        if (p.getCategoria() == null) {
            throw new ValidacaoException("Escolha a categoria.", "categoria");
        }
        if (p.getPrecoCusto().signum() < 0) {
            throw new ValidacaoException("O preço de custo não pode ser negativo.", "precoCusto");
        }
        if (p.getPrecoVenda().signum() <= 0) {
            throw new ValidacaoException("Informe o preço de venda.", "precoVenda");
        }
        if (p.getPrecoVenda().compareTo(p.getPrecoCusto()) < 0) {
            throw new ValidacaoException("O preço de venda está menor que o preço de custo.", "precoVenda");
        }
        if (p.getEstoque().signum() < 0 || p.getEstoqueMinimo().signum() < 0) {
            throw new ValidacaoException("Estoque não pode ser negativo.", "estoqueMinimo");
        }
    }

    public void excluir(Produto p) {
        produtoDAO.excluir(p.getId());
    }

    /** Converte o texto digitado num campo de valor, avisando qual campo está errado. */
    public static BigDecimal converter(String texto, String nomeCampo, String campo) throws ValidacaoException {
        try {
            return Formatador.lerDecimal(texto);
        } catch (ParseException e) {
            throw new ValidacaoException("Valor inválido em " + nomeCampo + ": " + texto, campo);
        }
    }
}
