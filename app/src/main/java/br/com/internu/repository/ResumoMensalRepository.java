package br.com.internu.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.com.internu.model.ResumoMensal;

@Repository
public class ResumoMensalRepository {

    private final JdbcClient jdbcClient;

    public ResumoMensalRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<ResumoMensal> buscarPorMes(LocalDate mes) {
        return jdbcClient.sql("""
                select mes, total_receitas, total_despesas, saldo, qtd_pendentes, qtd_vencidos
                  from vw_resumo_mensal
                 where mes = ?
                """)
                .param(mes)
                .query(ResumoMensal.class)
                .optional();
    }
}
