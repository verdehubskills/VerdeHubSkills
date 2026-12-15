package com.verdehubskills.api.util;

import java.util.regex.Pattern;

public final class CpfUtils {

    private static final Pattern NUMERICO = Pattern.compile("[0-9]{11}");
    private static final Pattern MASCARADO = Pattern.compile("[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}");

    private CpfUtils() {
    }

    public static boolean valido(String valor) {
        String digitos = normalizar(valor);
        return digitos != null;
    }

    public static String normalizar(String valor) {
        if (valor == null) return null;
        String digitos;
        if (NUMERICO.matcher(valor).matches()) {
            digitos = valor;
        } else if (MASCARADO.matcher(valor).matches()) {
            digitos = valor.replaceAll("[^0-9]", "");
        } else {
            return null;
        }
        if (digitos.chars().allMatch(c -> c == digitos.charAt(0))) return null;
        int primeiro = digitoVerificador(digitos.substring(0, 9));
        if (primeiro != digitos.charAt(9) - '0') return null;
        int segundo = digitoVerificador(digitos.substring(0, 10));
        return segundo == digitos.charAt(10) - '0' ? digitos : null;
    }

    public static String formatar(String valor) {
        String digitos = normalizar(valor);
        if (digitos == null) throw new IllegalArgumentException("Informe um CPF válido.");
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    private static int digitoVerificador(String base) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - '0') * (base.length() + 1 - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
