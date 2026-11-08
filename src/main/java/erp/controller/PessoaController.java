package erp.controller;

import erp.exception.ValidacaoException;
import erp.model.Pessoa;
import erp.util.Formatador;
import java.util.regex.Pattern;

/**
 * Validações comuns a clientes e fornecedores. Cada controller filho
 * completa com as regras próprias (herança + método abstrato).
 */
public abstract class PessoaController<T extends Pessoa> {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    /** Verifica se o CPF/CNPJ já está cadastrado em outro registro. */
    protected abstract boolean documentoJaExiste(String documento, int ignorarId);

    protected void validarPessoa(T p, String nomeCampoNome) throws ValidacaoException {
        if (p.getNome() == null || p.getNome().trim().length() < 3) {
            throw new ValidacaoException("Informe " + nomeCampoNome + " (mínimo 3 letras).", "nome");
        }
        // polimorfismo: Cliente valida CPF ou CNPJ, Fornecedor só CNPJ
        if (!p.validarDocumento()) {
            throw new ValidacaoException("Documento inválido para " + p.getTipo() + ": " + p.getCpfCnpj(), "documento");
        }
        p.setCpfCnpj(Formatador.documento(p.getCpfCnpj()));
        if (documentoJaExiste(p.getCpfCnpj(), p.getId())) {
            throw new ValidacaoException("Já existe um cadastro com o documento " + p.getCpfCnpj() + ".", "documento");
        }
        if (p.getEmail() != null && !p.getEmail().isBlank() && !EMAIL.matcher(p.getEmail().trim()).matches()) {
            throw new ValidacaoException("E-mail inválido: " + p.getEmail(), "email");
        }
        String cidade = p.getEndereco().getCidade();
        if (cidade == null || cidade.isBlank()) {
            throw new ValidacaoException("Informe a cidade.", "cidade");
        }
    }
}
