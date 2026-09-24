package com.trilhamvc.loja.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): o único lugar que sabe ONDE os produtos ficam guardados.
// Hoje é uma lista em memória. No módulo 04, o Spring Data escreve esta classe por você.
@Repository
public class ProdutoRepository {

    private final List<Produto> produtos = new ArrayList<>();
    private long proximoId = 1;

    public List<Produto> listarTodos() {
        return produtos;
    }

    // Devolve null quando não encontra. O módulo 08 troca isso por algo mais seguro.
    public Produto buscarPorId(long id) {
        for (Produto p : produtos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public Produto salvar(Produto produto) {
        produto.setId(proximoId++);
        produtos.add(produto);
        return produto;
    }
}
