package erp.model;

import erp.util.ValidadorDocumento;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Cliente extends Pessoa implements Comparable<Cliente> {

    private TipoPessoa tipoPessoa = TipoPessoa.FISICA;
    private String rgIe;
    private BigDecimal limiteCredito = BigDecimal.ZERO;
    private LocalDate dataCadastro = LocalDate.now();

    /** Cliente pode ser pessoa física (CPF) ou jurídica (CNPJ). */
    @Override
    public boolean validarDocumento() {
        if (tipoPessoa == TipoPessoa.FISICA) {
            return ValidadorDocumento.cpfValido(cpfCnpj);
        }
        return ValidadorDocumento.cnpjValido(cpfCnpj);
    }

    @Override
    public String getTipo() {
        return "Cliente - " + tipoPessoa;
    }

    /** Ordem natural: nome em ordem alfabética, sem diferenciar maiúsculas. */
    @Override
    public int compareTo(Cliente outro) {
        return String.CASE_INSENSITIVE_ORDER.compare(nome, outro.nome);
    }

    public TipoPessoa getTipoPessoa() { return tipoPessoa; }
    public void setTipoPessoa(TipoPessoa tipoPessoa) { this.tipoPessoa = tipoPessoa; }
    public String getRgIe() { return rgIe; }
    public void setRgIe(String rgIe) { this.rgIe = rgIe; }
    public BigDecimal getLimiteCredito() { return limiteCredito; }
    public void setLimiteCredito(BigDecimal limiteCredito) { this.limiteCredito = limiteCredito; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate dataCadastro) { this.dataCadastro = dataCadastro; }
}
