package erp.model;

import erp.util.ValidadorDocumento;

/**
 * Fornecedor da loja. O campo "nome" herdado de Pessoa guarda a razão social.
 */
public class Fornecedor extends Pessoa implements Comparable<Fornecedor> {

    private String nomeFantasia;
    private String inscricaoEstadual;
    private String contato;

    /** Fornecedor é sempre empresa: só aceita CNPJ. */
    @Override
    public boolean validarDocumento() {
        return ValidadorDocumento.cnpjValido(cpfCnpj);
    }

    @Override
    public String getTipo() {
        return "Fornecedor";
    }

    @Override
    public int compareTo(Fornecedor outro) {
        return String.CASE_INSENSITIVE_ORDER.compare(nome, outro.nome);
    }

    public String getRazaoSocial() { return nome; }
    public void setRazaoSocial(String razaoSocial) { this.nome = razaoSocial; }
    public String getNomeFantasia() { return nomeFantasia; }
    public void setNomeFantasia(String nomeFantasia) { this.nomeFantasia = nomeFantasia; }
    public String getInscricaoEstadual() { return inscricaoEstadual; }
    public void setInscricaoEstadual(String inscricaoEstadual) { this.inscricaoEstadual = inscricaoEstadual; }
    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    @Override
    public String toString() {
        return nomeFantasia != null && !nomeFantasia.isBlank() ? nomeFantasia : nome;
    }
}
