package com.cefet.backend.util;

import java.security.SecureRandom;

public final class CodigoCompartilhamento {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodigoCompartilhamento() {
    }

    public static String gerar() {
        StringBuilder sb = new StringBuilder(TAMANHO);
        for (int i = 0; i < TAMANHO; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    public static String formatar(String codigo) {
        if (codigo == null || codigo.length() != TAMANHO) {
            return codigo;
        }
        return codigo.substring(0, 5) + "-" + codigo.substring(5);
    }

    public static String normalizar(String digitado) {
        if (digitado == null) {
            return null;
        }
        return digitado.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }
}
