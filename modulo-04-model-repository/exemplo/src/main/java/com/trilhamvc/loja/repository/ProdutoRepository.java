package com.trilhamvc.loja.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): continua sendo o único lugar que sabe ONDE os produtos ficam.
// NOVO no módulo 04: a lista e os métodos escritos à mão sumiram. Esta interface diz só
// "quero um Repository de Produto, cujo id é Long", e o Spring escreve a implementação
// na inicialização, com findAll, findById, save, count, deleteById, existsById e outros.
// Não precisa de @Repository: o Spring reconhece sozinho quem estende JpaRepository.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
