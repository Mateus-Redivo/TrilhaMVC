package com.trilhamvc.loja.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// Neste módulo o CRUD fica completo: Create, Read, Update (PUT e PATCH) e Delete.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (produto.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    // READ (todos)
    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    // READ (um)
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // NOVO no módulo 09: UPDATE completo. O PUT substitui todos os campos editáveis.
    // "dados" é só o envelope com o que o cliente mandou; quem é salvo é o "existente", vindo do banco.
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
        // Os mesmos três ifs do POST, copiados. Repare na repetição: o módulo 11 acaba com ela.
        if (dados.getNome() == null || dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (dados.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        // Lambda de várias linhas: chaves e return, como um método sem nome
        return repository.findById(id)
                .map(existente -> {
                    existente.setNome(dados.getNome());
                    existente.setPreco(dados.getPreco());
                    existente.setCusto(dados.getCusto());   // se não veio, vira null: PUT substitui tudo
                    // id e dataCadastro não são tocados: continuam os que estão no banco
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // NOVO no módulo 09: UPDATE parcial. Só os campos que vieram (não nulos) mudam.
    // Funciona porque nome, preco e custo são objetos (String, Double): null = "não enviado".
    @PatchMapping("/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Produto dados) {
        // Valida só o que veio. Terceira versão das mesmas regras (módulos 11 e 14).
        if (dados.getNome() != null && dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome nao pode ficar vazio");
        }
        if (dados.getPreco() != null && dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        return repository.findById(id)
                .map(existente -> {
                    if (dados.getNome() != null) {
                        existente.setNome(dados.getNome());
                    }
                    if (dados.getPreco() != null) {
                        existente.setPreco(dados.getPreco());
                    }
                    if (dados.getCusto() != null) {
                        existente.setCusto(dados.getCusto());
                    }
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE: 204 quando remove, 404 quando não existe
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
