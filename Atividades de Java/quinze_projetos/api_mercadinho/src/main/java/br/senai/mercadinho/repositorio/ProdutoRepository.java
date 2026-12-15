package br.senai.mercadinho.repositorio;

import br.senai.mercadinho.modelo.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Paginação: o cliente pede ?page=0&size=10 e recebe só aquele pedaço
    Page<Produto> findByNomeContainingIgnoreCase(String nome, Pageable paginacao);

    // Quando o nome do método não dá conta, escrevemos a consulta em JPQL
    // (parecido com SQL, mas usa os nomes das CLASSES e ATRIBUTOS)
    @Query("SELECT p FROM Produto p WHERE p.quantidade < p.estoqueMinimo ORDER BY p.quantidade")
    List<Produto> buscarEstoqueBaixo();

    long countByCategoriaId(Long categoriaId);
}
