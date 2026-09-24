package com.trilhamvc.loja.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.trilhamvc.loja.model.Produto;

// MODEL (acesso aos dados): o único lugar que sabe ONDE os produtos ficam guardados.
// Conhece o Produto (seta Repository -> Model), mas não conhece nenhum Controller.
// @Repository avisa o Spring: "crie UM objeto desta classe e entregue a quem pedir".
@Repository
public class ProdutoRepository {

    private final List<Produto> produtos = new ArrayList<>();
    private long proximoId = 1;

    // NOVO no módulo 02: o construtor só existe para você ver no terminal
    // QUANTAS vezes esta classe é criada. Com a injeção de dependência, a linha aparece uma vez só.
    public ProdutoRepository() {
        System.out.println("ProdutoRepository criado pelo Spring");
    }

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

    // NOVO no módulo 02: quem quiser saber quantos produtos existem pergunta ao Repository,
    // em vez de pegar a lista e contar por conta própria.
    public int contar() {
        return produtos.size();
    }
}
