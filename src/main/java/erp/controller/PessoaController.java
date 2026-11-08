package erp.controller;

import erp.exception.ValidacaoException;
import erp.model.Pessoa;
import erp.util.Formatador;

/**
 * Validações comuns de cliente e fornecedor. ClienteController e
 * FornecedorController herdam desta classe e completam com as regras deles.
 */
public abstract class PessoaController {

    // cada filho diz como verificar se o CPF/CNPJ já está cadastrado
    protected abstract boolean documentoJaExiste(String documento, int idIgnorado);

    protected void validarPessoa(Pessoa p, String nomeCampoNome) throws ValidacaoException {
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
        if (p.getEmail() != null && !p.getEmail().isBlank() && !emailValido(p.getEmail().trim())) {
            throw new ValidacaoException("E-mail inválido: " + p.getEmail(), "email");
        }
        String cidade = p.getEndereco().getCidade();
        if (cidade == null || cidade.isBlank()) {
            throw new ValidacaoException("Informe a cidade.", "cidade");
        }
    }

    // validação simples: tem que ter um @ e um ponto depois dele, e nada de espaço
    private boolean emailValido(String email) {
        int arroba = email.indexOf('@');
        return arroba > 0 && email.indexOf('.', arroba) > arroba + 1
                && !email.endsWith(".") && !email.contains(" ");
    }
}
