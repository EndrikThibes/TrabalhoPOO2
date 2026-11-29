package erp.model;

import java.util.Objects;

/**
 * Classe abstrata com o que clientes e fornecedores têm em comum.
 * Cada subclasse decide como validar o documento (polimorfismo).
 */
public abstract class Pessoa {

    // protected: visível para as subclasses (Cliente, Fornecedor)
    protected int id;
    protected String nome;
    protected String cpfCnpj;
    protected String telefone;
    protected String email;
    protected Endereco endereco = new Endereco();
    protected boolean ativo = true;

    /** Valida o CPF/CNPJ de acordo com o tipo de pessoa. */
    public abstract boolean validarDocumento();

    /** Descrição do tipo de cadastro, ex.: "Cliente - Pessoa física". */
    public abstract String getTipo();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpfCnpj() { return cpfCnpj; }
    public void setCpfCnpj(String cpfCnpj) { this.cpfCnpj = cpfCnpj; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Pessoa outra = (Pessoa) o;
        return id != 0 && id == outra.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return nome;
    }
}
