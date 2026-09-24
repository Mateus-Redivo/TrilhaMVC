package com.trilhamvc.lojinha.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.lojinha.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
