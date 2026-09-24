package com.trilhamvc.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.loja.model.Categoria;

// MODEL (acesso aos dados): as categorias.
// NOVO no módulo 13. Os métodos prontos do JpaRepository bastam.
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
