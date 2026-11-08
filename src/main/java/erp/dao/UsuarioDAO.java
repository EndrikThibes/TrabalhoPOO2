package erp.dao;

import erp.exception.DAOException;
import erp.model.Perfil;
import erp.model.Usuario;
import erp.util.ConnectionFactory;
import erp.util.Seguranca;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements GenericDAO<Usuario> {

    @Override
    public void inserir(Usuario u) {
        String sql = "INSERT INTO usuario (login, senha, nome, perfil) VALUES (?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getSenhaHash());
            ps.setString(3, u.getNome());
            ps.setString(4, u.getPerfil().name());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                u.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao cadastrar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Usuario u) {
        String sql = "UPDATE usuario SET login = ?, senha = ?, nome = ?, perfil = ? WHERE id = ?";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getSenhaHash());
            ps.setString(3, u.getNome());
            ps.setString(4, u.getPerfil().name());
            ps.setInt(5, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM usuario WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) {
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM usuario WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return montarUsuario(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar usuário: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM usuario ORDER BY nome")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(montarUsuario(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar usuários: " + e.getMessage(), e);
        }
        return lista;
    }

    // retorna o usuário se login e senha estiverem certos, senão retorna null.
    // a senha é comparada pelo hash, porque no banco não fica a senha pura
    public Usuario autenticar(String login, String senha) {
        String sql = "SELECT * FROM usuario WHERE login = ? AND senha = ?";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login.trim());
            ps.setString(2, Seguranca.sha256(senha));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return montarUsuario(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DAOException("Erro ao fazer login: " + e.getMessage(), e);
        }
    }

    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setLogin(rs.getString("login"));
        u.setSenhaHash(rs.getString("senha"));
        u.setNome(rs.getString("nome"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        return u;
    }
}
