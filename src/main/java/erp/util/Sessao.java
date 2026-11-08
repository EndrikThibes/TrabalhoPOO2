package erp.util;

import erp.model.Usuario;

/** Guarda quem está logado enquanto o sistema está aberto. */
public final class Sessao {

    private static Usuario usuarioLogado;

    private Sessao() {
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static void iniciar(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }

    public static boolean isAdministrador() {
        return usuarioLogado != null && usuarioLogado.isAdministrador();
    }
}
