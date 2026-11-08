package erp.controller;

import erp.dao.FornecedorDAO;
import erp.exception.ValidacaoException;
import erp.model.Fornecedor;
import erp.util.ValidadorDocumento;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FornecedorController extends PessoaController<Fornecedor> {

    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();

    public List<Fornecedor> listarTodos() {
        return fornecedorDAO.listarTodos();
    }

    public Fornecedor buscarPorId(int id) {
        return fornecedorDAO.buscarPorId(id);
    }

    /** Pesquisa por razão social, nome fantasia ou começo do CNPJ, já em ordem alfabética. */
    public List<Fornecedor> filtrar(List<Fornecedor> fornecedores, String texto, boolean incluirInativos) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();
        String digitos = ValidadorDocumento.somenteDigitos(busca);
        return fornecedores.stream()
                .filter(f -> incluirInativos || f.isAtivo())
                .filter(f -> busca.isEmpty()
                        || f.getRazaoSocial().toLowerCase().contains(busca)
                        || (f.getNomeFantasia() != null && f.getNomeFantasia().toLowerCase().contains(busca))
                        || (!digitos.isEmpty() && ValidadorDocumento.somenteDigitos(f.getCpfCnpj()).startsWith(digitos)))
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }

    public void salvar(Fornecedor f) throws ValidacaoException {
        validarPessoa(f, "a razão social");
        if (f.getId() == 0) {
            fornecedorDAO.inserir(f);
        } else {
            fornecedorDAO.atualizar(f);
        }
    }

    @Override
    protected boolean documentoJaExiste(String documento, int ignorarId) {
        Fornecedor existente = fornecedorDAO.buscarPorCnpj(documento);
        return existente != null && existente.getId() != ignorarId;
    }

    public void excluir(Fornecedor f) {
        fornecedorDAO.excluir(f.getId());
    }
}
