package erp.dao;

import erp.exception.DAOException;
import erp.model.Cliente;
import erp.model.Endereco;
import erp.model.TipoPessoa;
import erp.util.ConnectionFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class ClienteDAO implements GenericDAO<Cliente> {

    @Override
    public void inserir(Cliente c) {
        if (c.getDataCadastro() == null) {
            c.setDataCadastro(LocalDate.now());
        }
        String sql = "INSERT INTO cliente (tipo_pessoa, nome, cpf_cnpj, rg_ie, telefone, email, cep, logradouro, "
                + "numero, complemento, bairro, cidade, uf, limite_credito, ativo, data_cadastro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(ps, c);
            ps.setDate(16, Date.valueOf(c.getDataCadastro()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                c.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Cliente c) {
        String sql = "UPDATE cliente SET tipo_pessoa = ?, nome = ?, cpf_cnpj = ?, rg_ie = ?, telefone = ?, email = ?, "
                + "cep = ?, logradouro = ?, numero = ?, complemento = ?, bairro = ?, cidade = ?, uf = ?, "
                + "limite_credito = ?, ativo = ? WHERE id = ?";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            preencherCampos(ps, c);
            ps.setInt(16, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar cliente: " + e.getMessage(), e);
        }
    }

    // os 15 primeiros "?" são iguais no INSERT e no UPDATE
    private void preencherCampos(PreparedStatement ps, Cliente c) throws SQLException {
        Endereco e = c.getEndereco();
        ps.setString(1, String.valueOf(c.getTipoPessoa().getCodigo()));
        ps.setString(2, c.getNome());
        ps.setString(3, c.getCpfCnpj());
        ps.setString(4, c.getRgIe());
        ps.setString(5, c.getTelefone());
        ps.setString(6, c.getEmail());
        ps.setString(7, e.getCep());
        ps.setString(8, e.getLogradouro());
        ps.setString(9, e.getNumero());
        ps.setString(10, e.getComplemento());
        ps.setString(11, e.getBairro());
        ps.setString(12, e.getCidade());
        ps.setString(13, e.getUf());
        ps.setBigDecimal(14, c.getLimiteCredito());
        ps.setBoolean(15, c.isAtivo());
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Não foi possível excluir o cliente. Ele pode ter pedidos; "
                    + "nesse caso, marque como inativo.", e);
        }
    }

    @Override
    public Cliente buscarPorId(int id) {
        List<Cliente> lista = consultar("SELECT * FROM cliente WHERE id = ?", id);
        if (lista.isEmpty()) {
            return null;
        }
        return lista.get(0);
    }

    @Override
    public List<Cliente> listarTodos() {
        return consultar("SELECT * FROM cliente ORDER BY nome", null);
    }

    // verifica se outro cliente (com id diferente) já tem esse CPF/CNPJ
    public boolean existeDocumento(String cpfCnpj, int idIgnorado) {
        List<Cliente> lista = consultar("SELECT * FROM cliente WHERE cpf_cnpj = ?", cpfCnpj);
        for (Cliente c : lista) {
            if (c.getId() != idIgnorado) {
                return true;
            }
        }
        return false;
    }

    // cidades dos clientes, para o filtro da consulta.
    // TreeSet: não deixa repetir e já fica em ordem alfabética
    public Set<String> listarCidades() {
        Set<String> cidades = new TreeSet<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT DISTINCT cidade FROM cliente WHERE cidade <> ''")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cidades.add(rs.getString("cidade"));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar as cidades: " + e.getMessage(), e);
        }
        return cidades;
    }

    private List<Cliente> consultar(String sql, Object filtro) {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro != null) {
                ps.setObject(1, filtro);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(montarCliente(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    private Cliente montarCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setTipoPessoa(TipoPessoa.porCodigo(rs.getString("tipo_pessoa").charAt(0)));
        c.setNome(rs.getString("nome"));
        c.setCpfCnpj(rs.getString("cpf_cnpj"));
        c.setRgIe(rs.getString("rg_ie"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setLimiteCredito(rs.getBigDecimal("limite_credito"));
        c.setAtivo(rs.getBoolean("ativo"));
        c.setDataCadastro(rs.getDate("data_cadastro").toLocalDate());

        Endereco e = new Endereco();
        e.setCep(rs.getString("cep"));
        e.setLogradouro(rs.getString("logradouro"));
        e.setNumero(rs.getString("numero"));
        e.setComplemento(rs.getString("complemento"));
        e.setBairro(rs.getString("bairro"));
        e.setCidade(rs.getString("cidade"));
        e.setUf(rs.getString("uf"));
        c.setEndereco(e);
        return c;
    }
}
