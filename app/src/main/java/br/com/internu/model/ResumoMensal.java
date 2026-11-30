package br.com.internu.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResumoMensal(
        LocalDate mes,
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo,
        long qtdPendentes,
        long qtdVencidos) {

    public static ResumoMensal vazio(LocalDate mes) {
        return new ResumoMensal(mes, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, 0);
    }
}
