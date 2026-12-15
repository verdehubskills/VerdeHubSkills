package com.verdehubskills.api.util;

import java.util.regex.Pattern;

public final class CnpjUtils {

    private static final Pattern NUMERICO = Pattern.compile("[0-9]{14}");
    private static final Pattern MASCARADO = Pattern.compile("[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}/[0-9]{4}-[0-9]{2}");

    private CnpjUtils() {
    }

    public static boolean valido(String valor) {
        if (valor == null) return false;
        String digitos;
        if (NUMERICO.matcher(valor).matches()) {
            digitos = valor;
        } else if (MASCARADO.matcher(valor).matches()) {
            digitos = valor.replaceAll("[^0-9]", "");
        } else {
            return false;
        }
        if (digitos.chars().allMatch(c -> c == digitos.charAt(0))) return false;
        return digitoVerificador(digitos.substring(0, 12), new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2})
                == digitos.charAt(12) - '0'
                && digitoVerificador(digitos.substring(0, 13), new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2})
                == digitos.charAt(13) - '0';
    }

    public static String formatar(String valor) {
        if (!valido(valor)) throw new IllegalArgumentException("Informe um CNPJ válido.");
        String digitos = valor.replaceAll("[^0-9]", "");
        return digitos.substring(0, 2) + "." + digitos.substring(2, 5) + "."
                + digitos.substring(5, 8) + "/" + digitos.substring(8, 12)
                + "-" + digitos.substring(12);
    }

    private static int digitoVerificador(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
