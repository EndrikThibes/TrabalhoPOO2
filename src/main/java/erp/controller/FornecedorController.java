package erp.controller;

import erp.dao.FornecedorDAO;
import erp.exception.ValidacaoException;
import erp.model.Fornecedor;
import erp.util.ValidadorDocumento;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FornecedorController extends PessoaController {

    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();

    public List<Fornecedor> listarTodos() {
        return fornecedorDAO.listarTodos();
    }

    public Fornecedor buscarPorId(int id) {
        return fornecedorDAO.buscarPorId(id);
    }

    /** Pesquisa por razão social, nome fantasia ou começo do CNPJ, em ordem alfabética. */
    public List<Fornecedor> filtrar(List<Fornecedor> fornecedores, String texto, boolean incluirInativos) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();
        String digitos = ValidadorDocumento.somenteDigitos(busca);

        List<Fornecedor> resultado = new ArrayList<>();
        for (Fornecedor f : fornecedores) {
            if (!incluirInativos && !f.isAtivo()) {
                continue;
            }
            boolean achou = busca.isEmpty()
                    || f.getRazaoSocial().toLowerCase().contains(busca)
                    || (f.getNomeFantasia() != null && f.getNomeFantasia().toLowerCase().contains(busca))
                    || (!digitos.isEmpty() && ValidadorDocumento.somenteDigitos(f.getCpfCnpj()).startsWith(digitos));
            if (achou) {
                resultado.add(f);
            }
        }
        Collections.sort(resultado); // compareTo do Fornecedor (Comparable): por razão social
        return resultado;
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
    protected boolean documentoJaExiste(String documento, int idIgnorado) {
        Fornecedor existente = fornecedorDAO.buscarPorCnpj(documento);
        return existente != null && existente.getId() != idIgnorado;
    }

    public void excluir(Fornecedor f) {
        fornecedorDAO.excluir(f.getId());
    }
}
