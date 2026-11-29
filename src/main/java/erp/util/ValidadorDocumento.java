package erp.util;

/** Validação de CPF e CNPJ pelos dígitos verificadores. */
public class ValidadorDocumento {

    public static String somenteDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        // percorre o texto e guarda só os números (tira ponto, traço, barra...)
        String digitos = "";
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isDigit(texto.charAt(i))) {
                digitos += texto.charAt(i);
            }
        }
        return digitos;
    }

    public static boolean cpfValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || todosIguais(d)) {
            return false;
        }
        int dv1 = digitoCpf(d, 9);
        int dv2 = digitoCpf(d, 10);
        return dv1 == d.charAt(9) - '0' && dv2 == d.charAt(10) - '0';
    }

    private static int digitoCpf(String d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    public static boolean cnpjValido(String cnpj) {
        String d = somenteDigitos(cnpj);
        if (d.length() != 14 || todosIguais(d)) {
            return false;
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        return digitoCnpj(d, pesos1) == d.charAt(12) - '0'
                && digitoCnpj(d, pesos2) == d.charAt(13) - '0';
    }

    private static int digitoCnpj(String d, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (d.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static boolean todosIguais(String d) {
        for (int i = 1; i < d.length(); i++) {
            if (d.charAt(i) != d.charAt(0)) {
                return false;
            }
        }
        return true; // ex.: 111.111.111-11 passa no cálculo, mas não é um CPF válido
    }
}
