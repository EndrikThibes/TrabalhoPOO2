package erp.controller;

import erp.dao.UsuarioDAO;
import erp.exception.ValidacaoException;
import erp.model.Usuario;
import erp.util.Sessao;

public class LoginController {

    private static final int MAX_TENTATIVAS = 3;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private int tentativas;

    /**
     * Confere usuário e senha no banco e inicia a sessão.
     * Lança ValidacaoException se faltar campo, a senha estiver errada ou acabarem as tentativas.
     */
    public Usuario autenticar(String login, char[] senha) throws ValidacaoException {
        if (login == null || login.isBlank()) {
            throw new ValidacaoException("Informe o usuário.", "usuario");
        }
        if (senha == null || senha.length == 0) {
            throw new ValidacaoException("Informe a senha.", "senha");
        }
        Usuario usuario = usuarioDAO.autenticar(login, new String(senha));
        if (usuario == null) {
            tentativas++;
            if (tentativas >= MAX_TENTATIVAS) {
                throw new ValidacaoException("Usuário ou senha inválidos. Número máximo de tentativas atingido.", "fechar");
            }
            throw new ValidacaoException("Usuário ou senha inválidos. Tentativa " + tentativas + " de "
                    + MAX_TENTATIVAS + ".", "senha");
        }
        Sessao.iniciar(usuario);
        return usuario;
    }
}
