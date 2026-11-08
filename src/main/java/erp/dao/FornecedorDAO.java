package erp.dao;

import erp.model.Endereco;
import erp.model.Fornecedor;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FornecedorDAO extends AbstractDAO<Fornecedor> {

    @Override
    protected String getTabela() {
        return "fornecedor";
    }

    @Override
    protected String getOrdenacao() {
        return "t.razao_social";
    }

    @Override
    protected Fornecedor mapear(ResultSet rs) throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setId(rs.getInt("id"));
        f.setRazaoSocial(rs.getString("razao_social"));
        f.setNomeFantasia(rs.getString("nome_fantasia"));
        f.setCpfCnpj(rs.getString("cnpj"));
        f.setInscricaoEstadual(rs.getString("inscricao_estadual"));
        f.setTelefone(rs.getString("telefone"));
        f.setEmail(rs.getString("email"));
        f.setContato(rs.getString("contato"));
        f.setEndereco(new Endereco(rs.getString("cep"), rs.getString("logradouro"), rs.getString("numero"),
                rs.getString("complemento"), rs.getString("bairro"), rs.getString("cidade"), rs.getString("uf")));
        f.setAtivo(rs.getBoolean("ativo"));
        return f;
    }

    @Override
    public void inserir(Fornecedor f) {
        Endereco e = f.getEndereco();
        int id = inserirRetornandoId("INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, inscricao_estadual, "
                + "telefone, email, contato, cep, logradouro, numero, complemento, bairro, cidade, uf, ativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                f.getRazaoSocial(), vazioParaNull(f.getNomeFantasia()), f.getCpfCnpj(),
                vazioParaNull(f.getInscricaoEstadual()), vazioParaNull(f.getTelefone()), vazioParaNull(f.getEmail()),
                vazioParaNull(f.getContato()), vazioParaNull(e.getCep()), vazioParaNull(e.getLogradouro()),
                vazioParaNull(e.getNumero()), vazioParaNull(e.getComplemento()), vazioParaNull(e.getBairro()),
                vazioParaNull(e.getCidade()), vazioParaNull(e.getUf()), f.isAtivo());
        f.setId(id);
    }

    @Override
    public void atualizar(Fornecedor f) {
        Endereco e = f.getEndereco();
        executar("UPDATE fornecedor SET razao_social = ?, nome_fantasia = ?, cnpj = ?, inscricao_estadual = ?, "
                + "telefone = ?, email = ?, contato = ?, cep = ?, logradouro = ?, numero = ?, complemento = ?, "
                + "bairro = ?, cidade = ?, uf = ?, ativo = ? WHERE id = ?",
                f.getRazaoSocial(), vazioParaNull(f.getNomeFantasia()), f.getCpfCnpj(),
                vazioParaNull(f.getInscricaoEstadual()), vazioParaNull(f.getTelefone()), vazioParaNull(f.getEmail()),
                vazioParaNull(f.getContato()), vazioParaNull(e.getCep()), vazioParaNull(e.getLogradouro()),
                vazioParaNull(e.getNumero()), vazioParaNull(e.getComplemento()), vazioParaNull(e.getBairro()),
                vazioParaNull(e.getCidade()), vazioParaNull(e.getUf()), f.isAtivo(), f.getId());
    }

    /** Busca por razão social ou nome fantasia (parte do texto). */
    public List<Fornecedor> buscarPorNome(String texto, boolean incluirInativos) {
        String filtro = "%" + texto.trim() + "%";
        return consultar(getSelectBase() + " WHERE (t.razao_social LIKE ? OR t.nome_fantasia LIKE ?)"
                + (incluirInativos ? "" : " AND t.ativo = TRUE") + " ORDER BY t.razao_social", filtro, filtro);
    }

    public Fornecedor buscarPorCnpj(String cnpj) {
        List<Fornecedor> lista = consultar(getSelectBase() + " WHERE t.cnpj = ?", cnpj);
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<Fornecedor> listarAtivos() {
        return consultar(getSelectBase() + " WHERE t.ativo = TRUE ORDER BY t.razao_social");
    }
}
