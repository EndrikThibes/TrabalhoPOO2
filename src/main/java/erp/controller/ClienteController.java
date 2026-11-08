package erp.controller;

import erp.dao.ClienteDAO;
import erp.exception.ValidacaoException;
import erp.model.Cliente;
import erp.util.ValidadorDocumento;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ClienteController extends PessoaController {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    // opções do combo "Ordenar por"
    public String[] getOpcoesOrdenacao() {
        return new String[]{"Nome", "Cidade", "Mais recentes", "Maior limite de crédito"};
    }

    public List<Cliente> listarTodos() {
        return clienteDAO.listarTodos();
    }

    public Set<String> listarCidades() {
        return clienteDAO.listarCidades();
    }

    public Cliente buscarPorId(int id) {
        return clienteDAO.buscarPorId(id);
    }

    /**
     * Filtra a lista que já foi carregada do banco, para a pesquisa
     * responder enquanto o usuário digita. Depois ordena.
     */
    public List<Cliente> filtrar(List<Cliente> clientes, String texto, boolean porDocumento, String cidade,
            boolean incluirInativos, String ordenacao) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();
        String digitos = ValidadorDocumento.somenteDigitos(busca);

        List<Cliente> resultado = new ArrayList<>();
        for (Cliente c : clientes) {
            if (!incluirInativos && !c.isAtivo()) {
                continue;
            }
            if (cidade != null && !cidade.equalsIgnoreCase(c.getEndereco().getCidade())) {
                continue;
            }
            if (!busca.isEmpty()) {
                boolean achou;
                if (porDocumento) {
                    achou = ValidadorDocumento.somenteDigitos(c.getCpfCnpj()).startsWith(digitos);
                } else {
                    achou = c.getNome().toLowerCase().contains(busca);
                }
                if (!achou) {
                    continue;
                }
            }
            resultado.add(c);
        }
        ordenar(resultado, ordenacao);
        return resultado;
    }

    private void ordenar(List<Cliente> lista, String ordenacao) {
        if ("Cidade".equals(ordenacao)) {
            // Comparator com lambda: compara pela cidade
            Collections.sort(lista, (a, b) -> {
                String cidadeA = a.getEndereco().getCidade() == null ? "" : a.getEndereco().getCidade();
                String cidadeB = b.getEndereco().getCidade() == null ? "" : b.getEndereco().getCidade();
                return cidadeA.compareToIgnoreCase(cidadeB);
            });
        } else if ("Mais recentes".equals(ordenacao)) {
            Collections.sort(lista, (a, b) -> b.getDataCadastro().compareTo(a.getDataCadastro()));
        } else if ("Maior limite de crédito".equals(ordenacao)) {
            Collections.sort(lista, (a, b) -> b.getLimiteCredito().compareTo(a.getLimiteCredito()));
        } else {
            Collections.sort(lista); // usa o compareTo do Cliente (Comparable): por nome
        }
    }

    public void salvar(Cliente c) throws ValidacaoException {
        validarPessoa(c, "o nome do cliente");
        if (c.getLimiteCredito() == null || c.getLimiteCredito().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidacaoException("O limite de crédito não pode ser negativo.", "limite");
        }
        if (c.getLimiteCredito().compareTo(new BigDecimal("1000000")) > 0) {
            throw new ValidacaoException("Limite de crédito muito alto.", "limite");
        }
        if (c.getId() == 0) {
            clienteDAO.inserir(c);
        } else {
            clienteDAO.atualizar(c);
        }
    }

    @Override
    protected boolean documentoJaExiste(String documento, int idIgnorado) {
        return clienteDAO.existeDocumento(documento, idIgnorado);
    }

    public void excluir(Cliente c) {
        clienteDAO.excluir(c.getId());
    }
}
