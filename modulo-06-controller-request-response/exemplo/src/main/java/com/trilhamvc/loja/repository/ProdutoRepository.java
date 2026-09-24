package com.trilhamvc.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): o Spring Data escreve a implementação na inicialização (módulo 04).
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
