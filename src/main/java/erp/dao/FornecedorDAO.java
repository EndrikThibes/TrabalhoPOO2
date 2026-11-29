package erp.dao;

import erp.exception.DAOException;
import erp.model.Endereco;
import erp.model.Fornecedor;
import erp.util.ConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FornecedorDAO implements GenericDAO<Fornecedor> {

    @Override
    public void inserir(Fornecedor f) {
        String sql = "INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, inscricao_estadual, telefone, "
                + "email, contato, cep, logradouro, numero, complemento, bairro, cidade, uf, ativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherCampos(ps, f);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                f.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar fornecedor: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Fornecedor f) {
        String sql = "UPDATE fornecedor SET razao_social = ?, nome_fantasia = ?, cnpj = ?, inscricao_estadual = ?, "
                + "telefone = ?, email = ?, contato = ?, cep = ?, logradouro = ?, numero = ?, complemento = ?, "
                + "bairro = ?, cidade = ?, uf = ?, ativo = ? WHERE id = ?";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            preencherCampos(ps, f);
            ps.setInt(16, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar fornecedor: " + e.getMessage(), e);
        }
    }

    // os 15 primeiros "?" são iguais no INSERT e no UPDATE
    private void preencherCampos(PreparedStatement ps, Fornecedor f) throws SQLException {
        Endereco e = f.getEndereco();
        ps.setString(1, f.getRazaoSocial());
        ps.setString(2, f.getNomeFantasia());
        ps.setString(3, f.getCpfCnpj());
        ps.setString(4, f.getInscricaoEstadual());
        ps.setString(5, f.getTelefone());
        ps.setString(6, f.getEmail());
        ps.setString(7, f.getContato());
        ps.setString(8, e.getCep());
        ps.setString(9, e.getLogradouro());
        ps.setString(10, e.getNumero());
        ps.setString(11, e.getComplemento());
        ps.setString(12, e.getBairro());
        ps.setString(13, e.getCidade());
        ps.setString(14, e.getUf());
        ps.setBoolean(15, f.isAtivo());
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM fornecedor WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Não foi possível excluir o fornecedor. Ele pode estar ligado a algum produto; "
                    + "nesse caso, marque como inativo.", e);
        }
    }

    @Override
    public Fornecedor buscarPorId(int id) {
        List<Fornecedor> lista = consultar("SELECT * FROM fornecedor WHERE id = ?", id);
        if (lista.isEmpty()) {
            return null;
        }
        return lista.get(0);
    }

    public Fornecedor buscarPorCnpj(String cnpj) {
        List<Fornecedor> lista = consultar("SELECT * FROM fornecedor WHERE cnpj = ?", cnpj);
        if (lista.isEmpty()) {
            return null;
        }
        return lista.get(0);
    }

    @Override
    public List<Fornecedor> listarTodos() {
        return consultar("SELECT * FROM fornecedor ORDER BY razao_social", null);
    }

    public List<Fornecedor> listarAtivos() {
        return consultar("SELECT * FROM fornecedor WHERE ativo = TRUE ORDER BY razao_social", null);
    }

    private List<Fornecedor> consultar(String sql, Object filtro) {
        List<Fornecedor> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro != null) {
                ps.setObject(1, filtro);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(montarFornecedor(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar fornecedores: " + e.getMessage(), e);
        }
        return lista;
    }

    private Fornecedor montarFornecedor(ResultSet rs) throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setId(rs.getInt("id"));
        f.setRazaoSocial(rs.getString("razao_social"));
        f.setNomeFantasia(rs.getString("nome_fantasia"));
        f.setCpfCnpj(rs.getString("cnpj"));
        f.setInscricaoEstadual(rs.getString("inscricao_estadual"));
        f.setTelefone(rs.getString("telefone"));
        f.setEmail(rs.getString("email"));
        f.setContato(rs.getString("contato"));
        f.setAtivo(rs.getBoolean("ativo"));

        Endereco e = new Endereco();
        e.setCep(rs.getString("cep"));
        e.setLogradouro(rs.getString("logradouro"));
        e.setNumero(rs.getString("numero"));
        e.setComplemento(rs.getString("complemento"));
        e.setBairro(rs.getString("bairro"));
        e.setCidade(rs.getString("cidade"));
        e.setUf(rs.getString("uf"));
        f.setEndereco(e);
        return f;
    }
}
