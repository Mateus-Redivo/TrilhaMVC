package com.trilhamvc.biblioteca.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.biblioteca.model.Livro;
import com.trilhamvc.biblioteca.repository.LivroRepository;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Livro> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Livro> buscar(@PathVariable Long id) {
        Livro livro = repository.findById(id).orElse(null);
        if (livro == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(livro);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o titulo e obrigatorio");
        }
        if (livro.getAutor() == null || livro.getAutor().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o autor e obrigatorio");
        }
        if (livro.getAnoPublicacao() == null || livro.getAnoPublicacao() <= 0) {
            return ResponseEntity.badRequest().body("Erro: o ano de publicacao deve ser maior que zero");
        }
        // Cadastro sempre cria: sem esta linha, "id": 1 no JSON faria o save atualizar o livro 1
        livro.setId(null);
        return ResponseEntity.ok(repository.save(livro));
    }
}
