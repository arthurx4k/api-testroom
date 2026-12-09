package com.cefet.backend.util;

import java.security.SecureRandom;

public final class CodigoCompartilhamento {

    private static final int TAMANHO = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodigoCompartilhamento() {
    }

    // 6 dígitos, de 100000 a 999999 (nunca começa com zero)
    public static String gerar() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }

    // 123456 -> 123-456 (só para exibir; no banco fica sem o hífen)
    public static String formatar(String codigo) {
        if (codigo == null || codigo.length() != TAMANHO) {
            return codigo;
        }
        return codigo.substring(0, 3) + "-" + codigo.substring(3);
    }

    // aceita "123-456", "123 456" ou "123456"
    public static String normalizar(String digitado) {
        if (digitado == null) {
            return null;
        }
        return digitado.replaceAll("[^0-9]", "");
    }

    public static boolean valido(String codigo) {
        return codigo != null && codigo.length() == TAMANHO;
    }
}
