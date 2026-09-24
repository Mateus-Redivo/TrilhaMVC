package com.trilhamvc.loja.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): o único lugar que sabe onde os produtos ficam guardados.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // Consultas derivadas do nome do método (módulo 10)
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    List<Produto> findByPrecoBetween(Double minimo, Double maximo);

    List<Produto> findByPrecoLessThanEqualOrderByPrecoAsc(Double maximo);

    List<Produto> findAllByOrderByNomeAsc();

    // Usado para recusar nome repetido (módulo 12)
    boolean existsByNomeIgnoreCase(String nome);

    // NOVO no módulo 13: "Categoria" + "Id" navega pelo relacionamento.
    // Vira: select ... from produto where categoria_id = ?
    List<Produto> findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);
}
