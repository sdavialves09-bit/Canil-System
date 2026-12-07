package model;

import java.math.BigDecimal;


final class Validacao {


    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("99999999.99");

    private Validacao() {
    }

    static String aparar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    static String obrigatorio(String valor, String campo, int max) {
        if (valor.isEmpty()) {
            return campo + " é obrigatório.";
        }
        return opcional(valor, campo, max);
    }

    static String opcional(String valor, String campo, int max) {
        if (valor.length() > max) {
            return campo + " pode ter no máximo " + max + " caracteres.";
        }
        return null;
    }

    static String obrigatorioId(Integer id, String campo) {
        return id == null ? campo + " é obrigatório." : null;
    }

    static String numero(BigDecimal valor, String campo, boolean obrigatorio, boolean aceitaZero) {
        if (valor == null) {
            return obrigatorio ? campo + " é obrigatório." : null;
        }
        if (valor.signum() < 0) {
            return campo + " não pode ser negativo.";
        }
        if (!aceitaZero && valor.signum() == 0) {
            return campo + " deve ser maior que zero.";
        }
        if (valor.compareTo(VALOR_MAXIMO) > 0) {
            return campo + " é alto demais.";
        }
        return null;
    }

    static String escolha(String valor, String campo, String... validos) {
        for (String v : validos) {
            if (v.equals(valor)) {
                return null;
            }
        }
        return campo + " é inválido.";
    }


    static String primeiro(String... erros) {
        for (String erro : erros) {
            if (erro != null) {
                return erro;
            }
        }
        return null;
    }
}
