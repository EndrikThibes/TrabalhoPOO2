package erp.controller;

import erp.dao.FornecedorDAO;
import erp.dao.ProdutoDAO;
import erp.exception.ValidacaoException;
import erp.model.Categoria;
import erp.model.Fornecedor;
import erp.model.Produto;
import erp.util.Formatador;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProdutoController {

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();

    // opções do combo "Ordenar por"
    public String[] getOpcoesOrdenacao() {
        return new String[]{"Descrição", "Código", "Categoria", "Menor preço", "Maior preço", "Menor estoque"};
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
     * Filtra a lista que já foi carregada do banco, para a consulta
     * responder enquanto o usuário digita. Depois ordena.
     */
    public List<Produto> filtrar(List<Produto> produtos, String texto, boolean porCodigo, Categoria categoria,
            boolean incluirInativos, boolean somenteEstoqueBaixo, String ordenacao) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();

        List<Produto> resultado = new ArrayList<>();
        for (Produto p : produtos) {
            if (!incluirInativos && !p.isAtivo()) {
                continue;
            }
            if (categoria != null && p.getCategoria() != categoria) {
                continue;
            }
            if (somenteEstoqueBaixo && !p.isEstoqueBaixo()) {
                continue;
            }
            if (!busca.isEmpty()) {
                boolean achou;
                if (porCodigo) {
                    achou = p.getCodigo().toLowerCase().startsWith(busca);
                } else {
                    achou = p.getDescricao().toLowerCase().contains(busca);
                }
                if (!achou) {
                    continue;
                }
            }
            resultado.add(p);
        }
        ordenar(resultado, ordenacao);
        return resultado;
    }

    private void ordenar(List<Produto> lista, String ordenacao) {
        if ("Código".equals(ordenacao)) {
            Collections.sort(lista, (a, b) -> a.getCodigo().compareTo(b.getCodigo()));
        } else if ("Categoria".equals(ordenacao)) {
            Collections.sort(lista, new Comparator<Produto>() {
                // classe anônima: ordena pela categoria e, dentro dela, pela descrição
                @Override
                public int compare(Produto a, Produto b) {
                    int resultado = a.getCategoria().compareTo(b.getCategoria());
                    if (resultado == 0) {
                        resultado = a.compareTo(b);
                    }
                    return resultado;
                }
            });
        } else if ("Menor preço".equals(ordenacao)) {
            Collections.sort(lista, (a, b) -> a.getPrecoVenda().compareTo(b.getPrecoVenda()));
        } else if ("Maior preço".equals(ordenacao)) {
            Collections.sort(lista, (a, b) -> b.getPrecoVenda().compareTo(a.getPrecoVenda()));
        } else if ("Menor estoque".equals(ordenacao)) {
            Collections.sort(lista, (a, b) -> a.getEstoque().compareTo(b.getEstoque()));
        } else {
            Collections.sort(lista); // usa o compareTo do Produto (Comparable): por descrição
        }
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
        if (p.getPrecoCusto().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidacaoException("O preço de custo não pode ser negativo.", "precoCusto");
        }
        if (p.getPrecoVenda().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("Informe o preço de venda.", "precoVenda");
        }
        if (p.getPrecoVenda().compareTo(p.getPrecoCusto()) < 0) {
            throw new ValidacaoException("O preço de venda está menor que o preço de custo.", "precoVenda");
        }
        if (p.getEstoque().compareTo(BigDecimal.ZERO) < 0 || p.getEstoqueMinimo().compareTo(BigDecimal.ZERO) < 0) {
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
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Valor inválido em " + nomeCampo + ": " + texto, campo);
        }
    }
}
