package erp.controller;

import erp.dao.ClienteDAO;
import erp.exception.ValidacaoException;
import erp.model.Cliente;
import erp.util.ValidadorDocumento;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ClienteController extends PessoaController<Cliente> {

    /** Como pesquisar pelo texto digitado. */
    public enum TipoPesquisa { NOME, DOCUMENTO }

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final Map<String, Comparator<Cliente>> ordenacoes = new LinkedHashMap<>();

    public ClienteController() {
        ordenacoes.put("Nome", Comparator.naturalOrder());
        ordenacoes.put("Cidade", Comparator.comparing((Cliente c) -> c.getEndereco().getCidade(),
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)).thenComparing(Comparator.naturalOrder()));
        ordenacoes.put("Mais recentes", Comparator.comparing(Cliente::getDataCadastro).reversed());
        ordenacoes.put("Maior limite de crédito", Comparator.comparing(Cliente::getLimiteCredito).reversed());
    }

    public Set<String> getOpcoesOrdenacao() {
        return ordenacoes.keySet();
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

    public List<Cliente> filtrar(List<Cliente> clientes, String texto, TipoPesquisa tipo, String cidade,
            boolean incluirInativos, String ordenacao) {
        String busca = texto == null ? "" : texto.trim().toLowerCase();
        String digitos = ValidadorDocumento.somenteDigitos(busca);
        return clientes.stream()
                .filter(c -> incluirInativos || c.isAtivo())
                .filter(c -> cidade == null || cidade.equalsIgnoreCase(c.getEndereco().getCidade()))
                .filter(c -> busca.isEmpty() || (tipo == TipoPesquisa.DOCUMENTO
                        ? ValidadorDocumento.somenteDigitos(c.getCpfCnpj()).startsWith(digitos)
                        : c.getNome().toLowerCase().contains(busca)))
                .sorted(ordenacoes.getOrDefault(ordenacao, Comparator.naturalOrder()))
                .collect(Collectors.toList());
    }

    public void salvar(Cliente c) throws ValidacaoException {
        validarPessoa(c, "o nome do cliente");
        if (c.getLimiteCredito() == null || c.getLimiteCredito().signum() < 0) {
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
    protected boolean documentoJaExiste(String documento, int ignorarId) {
        return clienteDAO.existeDocumento(documento, ignorarId);
    }

    public void excluir(Cliente c) {
        clienteDAO.excluir(c.getId());
    }
}
