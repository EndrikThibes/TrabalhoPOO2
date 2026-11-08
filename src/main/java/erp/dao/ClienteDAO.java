package erp.dao;

import erp.model.Cliente;
import erp.model.Endereco;
import erp.model.TipoPessoa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class ClienteDAO extends AbstractDAO<Cliente> {

    @Override
    protected String getTabela() {
        return "cliente";
    }

    @Override
    protected String getOrdenacao() {
        return "t.nome";
    }

    @Override
    protected Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setTipoPessoa(TipoPessoa.porCodigo(rs.getString("tipo_pessoa").charAt(0)));
        c.setNome(rs.getString("nome"));
        c.setCpfCnpj(rs.getString("cpf_cnpj"));
        c.setRgIe(rs.getString("rg_ie"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setEndereco(new Endereco(rs.getString("cep"), rs.getString("logradouro"), rs.getString("numero"),
                rs.getString("complemento"), rs.getString("bairro"), rs.getString("cidade"), rs.getString("uf")));
        c.setLimiteCredito(rs.getBigDecimal("limite_credito"));
        c.setAtivo(rs.getBoolean("ativo"));
        c.setDataCadastro(getData(rs, "data_cadastro"));
        return c;
    }

    @Override
    public void inserir(Cliente c) {
        Endereco e = c.getEndereco();
        if (c.getDataCadastro() == null) {
            c.setDataCadastro(LocalDate.now());
        }
        int id = inserirRetornandoId("INSERT INTO cliente (tipo_pessoa, nome, cpf_cnpj, rg_ie, telefone, email, "
                + "cep, logradouro, numero, complemento, bairro, cidade, uf, limite_credito, ativo, data_cadastro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                c.getTipoPessoa().getCodigo(), c.getNome(), c.getCpfCnpj(), vazioParaNull(c.getRgIe()),
                vazioParaNull(c.getTelefone()), vazioParaNull(c.getEmail()), vazioParaNull(e.getCep()),
                vazioParaNull(e.getLogradouro()), vazioParaNull(e.getNumero()), vazioParaNull(e.getComplemento()),
                vazioParaNull(e.getBairro()), vazioParaNull(e.getCidade()), vazioParaNull(e.getUf()),
                c.getLimiteCredito(), c.isAtivo(), c.getDataCadastro());
        c.setId(id);
    }

    @Override
    public void atualizar(Cliente c) {
        Endereco e = c.getEndereco();
        executar("UPDATE cliente SET tipo_pessoa = ?, nome = ?, cpf_cnpj = ?, rg_ie = ?, telefone = ?, email = ?, "
                + "cep = ?, logradouro = ?, numero = ?, complemento = ?, bairro = ?, cidade = ?, uf = ?, "
                + "limite_credito = ?, ativo = ? WHERE id = ?",
                c.getTipoPessoa().getCodigo(), c.getNome(), c.getCpfCnpj(), vazioParaNull(c.getRgIe()),
                vazioParaNull(c.getTelefone()), vazioParaNull(c.getEmail()), vazioParaNull(e.getCep()),
                vazioParaNull(e.getLogradouro()), vazioParaNull(e.getNumero()), vazioParaNull(e.getComplemento()),
                vazioParaNull(e.getBairro()), vazioParaNull(e.getCidade()), vazioParaNull(e.getUf()),
                c.getLimiteCredito(), c.isAtivo(), c.getId());
    }

    public List<Cliente> buscarPorNome(String texto, boolean incluirInativos) {
        return consultar(getSelectBase() + " WHERE t.nome LIKE ?" + (incluirInativos ? "" : " AND t.ativo = TRUE")
                + " ORDER BY t.nome", "%" + texto.trim() + "%");
    }

    /** Busca pelo começo do CPF/CNPJ, ignorando pontuação. */
    public List<Cliente> buscarPorDocumento(String documento) {
        String digitos = documento.replaceAll("\\D", "");
        return consultar(getSelectBase() + " WHERE REPLACE(REPLACE(REPLACE(t.cpf_cnpj, '.', ''), '-', ''), '/', '') LIKE ?"
                + " ORDER BY t.nome", digitos + "%");
    }

    public List<Cliente> buscarPorCidade(String cidade) {
        return consultar(getSelectBase() + " WHERE t.cidade = ? ORDER BY t.nome", cidade);
    }

    /** Cidades distintas, em ordem alfabética, para o filtro da consulta. */
    public Set<String> listarCidades() {
        Set<String> cidades = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT DISTINCT cidade FROM cliente WHERE cidade IS NOT NULL");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cidades.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return cidades;
    }

    /** Usado para avisar CPF/CNPJ repetido antes de gravar. */
    public boolean existeDocumento(String cpfCnpj, int ignorarId) {
        return !consultar(getSelectBase() + " WHERE t.cpf_cnpj = ? AND t.id <> ?", cpfCnpj, ignorarId).isEmpty();
    }
}
