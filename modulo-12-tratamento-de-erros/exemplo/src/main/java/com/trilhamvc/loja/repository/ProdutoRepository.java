package com.trilhamvc.loja.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): o Spring Data gera a implementação na inicialização.
// Query methods (módulo 10): o Spring lê o NOME do método e monta o SQL.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // where upper(nome) like upper('%texto%')
    List<Produto> findByNomeContainingIgnoreCase(String nome);

    // where preco between minimo and maximo (inclui as duas pontas)
    List<Produto> findByPrecoBetween(Double minimo, Double maximo);

    // where preco <= maximo order by preco
    List<Produto> findByPrecoLessThanEqualOrderByPrecoAsc(Double maximo);

    // order by nome (sem filtro: o "By" vazio quer dizer "todos")
    List<Produto> findAllByOrderByNomeAsc();

    // NOVO no módulo 12: select count(*) > 0 ... where upper(nome) = upper(?)
    // Usado no POST para recusar (409) um produto com nome repetido.
    boolean existsByNomeIgnoreCase(String nome);
}
