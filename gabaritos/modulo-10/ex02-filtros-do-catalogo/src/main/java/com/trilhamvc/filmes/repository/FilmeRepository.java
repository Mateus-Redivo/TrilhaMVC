package com.trilhamvc.filmes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.filmes.model.Filme;

public interface FilmeRepository extends JpaRepository<Filme, Long> {

    List<Filme> findAllByOrderByTituloAsc();

    List<Filme> findByGeneroIgnoreCaseOrderByTituloAsc(String genero);

    List<Filme> findByAnoLancamentoBetweenOrderByAnoLancamentoAsc(Integer inicio, Integer fim);
}
