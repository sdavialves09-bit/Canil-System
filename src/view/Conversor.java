package view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;


final class Conversor {

    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    private Conversor() {
    }



    static String data(LocalDate d) {
        return d == null ? "" : d.format(DATA);
    }

    static String dataHora(LocalDateTime d) {
        return d == null ? "" : d.format(DATA_HORA);
    }


    static String numero(BigDecimal v) {
        return v == null ? "" : String.format(BR, "%,.2f", v);
    }


    static String paraCampo(BigDecimal v) {
        return v == null ? "" : v.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }


    static BigDecimal paraDecimal(String texto, String campo) {
        String t = texto == null ? "" : texto.trim();
        if (t.isEmpty()) {
            return null;
        }
        if (t.contains(",")) {
            t = t.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido em \"" + campo + "\". Use só números, por exemplo 1500,50.");
        }
    }

    /** Campo vazio vira null. Formato dd/mm/aaaa. */
    static LocalDate paraData(String texto, String campo) {
        String t = texto == null ? "" : texto.trim();
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(t, DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida em \"" + campo + "\". Use dd/mm/aaaa.");
        }
    }

    /** Campo vazio vira null. Formato dd/mm/aaaa hh:mm. */
    static LocalDateTime paraDataHora(String texto, String campo) {
        String t = texto == null ? "" : texto.trim();
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(t, DATA_HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data e hora inválidas em \"" + campo + "\". Use dd/mm/aaaa hh:mm.");
        }
    }
}
