package com.trilhamvc.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): o Spring Data gera a implementação na inicialização.
// findAll, findById, save, existsById, deleteById e count já vêm prontos.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
