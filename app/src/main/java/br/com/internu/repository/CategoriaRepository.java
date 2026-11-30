package br.com.internu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.internu.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    List<Categoria> findAllByOrderByTipoDescNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
