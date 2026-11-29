package erp.util;

import erp.model.ItemPedido;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Formatação de moeda, datas, documentos e do texto do cupom (48 colunas). */
public final class Formatador {

    public static final int COLUNAS_CUPOM = 48;
    private static final Locale BRASIL = Locale.of("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatador() {
    }

    public static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(BRASIL).format(valor == null ? BigDecimal.ZERO : valor);
    }

    /** Número com 2 casas no padrão brasileiro, sem "R$" (ex.: 1.234,50). */
    public static String decimal(BigDecimal valor) {
        NumberFormat nf = NumberFormat.getNumberInstance(BRASIL);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(valor == null ? BigDecimal.ZERO : valor);
    }

    /** Quantidade: sem casas quando é inteira (10), com até 3 quando não é (2,5). */
    public static String quantidade(BigDecimal valor) {
        NumberFormat nf = NumberFormat.getNumberInstance(BRASIL);
        nf.setMinimumFractionDigits(0);
        nf.setMaximumFractionDigits(3);
        return nf.format(valor == null ? BigDecimal.ZERO : valor);
    }

    /** Lê "1.234,56" ou "1234.56" digitado pelo usuário. */
    public static BigDecimal lerDecimal(String texto) throws ParseException {
        if (texto == null || texto.isBlank()) {
            return BigDecimal.ZERO;
        }
        String t = texto.trim().replace("R$", "").trim();
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new ParseException("Número inválido: " + texto, 0);
        }
    }

    public static String data(LocalDate data) {
        return data == null ? "" : DATA.format(data);
    }

    public static String dataHora(LocalDateTime dataHora) {
        return dataHora == null ? "" : DATA_HORA.format(dataHora);
    }

    /** Formata CPF (000.000.000-00) ou CNPJ (00.000.000/0000-00) pela quantidade de dígitos. */
    public static String documento(String doc) {
        String d = ValidadorDocumento.somenteDigitos(doc);
        if (d.length() == 11) {
            return d.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        }
        if (d.length() == 14) {
            return d.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
        }
        return doc == null ? "" : doc;
    }

    // ---- Cupom ----

    public static String linha() {
        return "-".repeat(COLUNAS_CUPOM);
    }

    public static String centralizar(String texto) {
        if (texto.length() >= COLUNAS_CUPOM) {
            return texto.substring(0, COLUNAS_CUPOM);
        }
        int esquerda = (COLUNAS_CUPOM - texto.length()) / 2;
        return " ".repeat(esquerda) + texto;
    }

    /** Texto à esquerda e valor alinhado à direita na mesma linha. */
    public static String colunas(String esquerda, String direita) {
        int espacos = COLUNAS_CUPOM - esquerda.length() - direita.length();
        return esquerda + " ".repeat(Math.max(1, espacos)) + direita;
    }

    public static void itensCupom(StringBuilder sb, List<ItemPedido> itens) {
        sb.append("Item Código   Descrição").append('\n');
        sb.append("     Qtd x Preço unit.                  Subtotal").append('\n');
        int n = 1;
        for (ItemPedido item : itens) {
            String desc = item.getProduto().getDescricao();
            String cabecalho = String.format("%03d  %-8s %s", n++, item.getProduto().getCodigo(), desc);
            sb.append(cabecalho.length() > COLUNAS_CUPOM ? cabecalho.substring(0, COLUNAS_CUPOM) : cabecalho).append('\n');
            String qtd = "     " + quantidade(item.getQuantidade()) + " " + item.getProduto().getUnidade().name()
                    + " x " + decimal(item.getPrecoUnitario().setScale(2, RoundingMode.HALF_UP));
            if (item.getPercentualDesconto().signum() > 0) {
                qtd += " (-" + quantidade(item.getPercentualDesconto()) + "%)";
            }
            sb.append(colunas(qtd, decimal(item.getSubtotal()))).append('\n');
        }
    }
}
