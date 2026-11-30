package br.com.internu.controller;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

final class Meses {

    private static final Locale PT_BR = Locale.of("pt", "BR");

    private Meses() {
    }

    static YearMonth ler(String texto) {
        if (texto == null || texto.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(texto);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    static String nome(YearMonth mes) {
        String nome = mes.getMonth().getDisplayName(TextStyle.FULL, PT_BR);
        return Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + " de " + mes.getYear();
    }
}
