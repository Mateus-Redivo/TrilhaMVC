package com.trilhamvc.lojinha.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.lojinha.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
