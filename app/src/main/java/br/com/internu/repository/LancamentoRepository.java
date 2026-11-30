package br.com.internu.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.internu.model.Lancamento;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    @Query("""
            select l from Lancamento l join fetch l.categoria
             where l.dataVencimento between :inicio and :fim
             order by l.dataVencimento, l.id
            """)
    List<Lancamento> buscarPorPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
            select l from Lancamento l join fetch l.categoria
             where l.dataVencimento between :inicio and :fim
               and l.categoria.id = :categoriaId
             order by l.dataVencimento, l.id
            """)
    List<Lancamento> buscarPorPeriodoECategoria(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim,
            @Param("categoriaId") Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);
}
