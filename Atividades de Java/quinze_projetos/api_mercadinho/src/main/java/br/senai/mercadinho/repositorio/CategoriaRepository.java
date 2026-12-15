package br.senai.mercadinho.repositorio;

import br.senai.mercadinho.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNomeIgnoreCase(String nome);
    List<Categoria> findAllByOrderByNomeAsc();
}
