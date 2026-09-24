package com.trilhamvc.filmes.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.filmes.model.Filme;

public interface FilmeRepository extends JpaRepository<Filme, Long> {
}
