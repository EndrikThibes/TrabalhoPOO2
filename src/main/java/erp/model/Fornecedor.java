package erp.model;

import erp.util.ValidadorDocumento;

public class Fornecedor extends Pessoa implements Comparable<Fornecedor> {

    private String nomeFantasia;
    private String inscricaoEstadual;
    private String contato;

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
        return nome.compareToIgnoreCase(outro.nome);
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
