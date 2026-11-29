package erp.model;

public class Usuario {

    private int id;
    private String login;
    /** Hash SHA-256 da senha (nunca a senha em texto puro). */
    private String senhaHash;
    private String nome;
    private Perfil perfil = Perfil.VENDEDOR;

    public boolean isAdministrador() {
        return perfil == Perfil.ADMINISTRADOR;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    @Override
    public String toString() {
        return nome;
    }
}
