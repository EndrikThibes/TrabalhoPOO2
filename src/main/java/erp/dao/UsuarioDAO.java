package erp.dao;

import erp.model.Perfil;
import erp.model.Usuario;
import erp.util.Seguranca;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UsuarioDAO extends AbstractDAO<Usuario> {

    @Override
    protected String getTabela() {
        return "usuario";
    }

    @Override
    protected String getOrdenacao() {
        return "t.nome";
    }

    @Override
    protected Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setLogin(rs.getString("login"));
        u.setSenhaHash(rs.getString("senha"));
        u.setNome(rs.getString("nome"));
        u.setPerfil(getEnum(rs, "perfil", Perfil.class));
        return u;
    }

    @Override
    public void inserir(Usuario u) {
        u.setId(inserirRetornandoId("INSERT INTO usuario (login, senha, nome, perfil) VALUES (?, ?, ?, ?)",
                u.getLogin(), u.getSenhaHash(), u.getNome(), u.getPerfil()));
    }

    @Override
    public void atualizar(Usuario u) {
        executar("UPDATE usuario SET login = ?, senha = ?, nome = ?, perfil = ? WHERE id = ?",
                u.getLogin(), u.getSenhaHash(), u.getNome(), u.getPerfil(), u.getId());
    }

    /** @return o usuário se login e senha conferem, ou null */
    public Usuario autenticar(String login, String senha) {
        List<Usuario> lista = consultar(getSelectBase() + " WHERE t.login = ? AND t.senha = ?",
                login.trim(), Seguranca.sha256(senha));
        return lista.isEmpty() ? null : lista.get(0);
    }
}
