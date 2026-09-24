package com.trilhamvc.filmes.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.filmes.model.Filme;
import com.trilhamvc.filmes.repository.FilmeRepository;

@RestController
@RequestMapping("/filmes")
public class FilmeController {

    private final FilmeRepository repository;

    public FilmeController(FilmeRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Filme filme) {
        if (filme.getTitulo() == null || filme.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o titulo e obrigatorio");
        }
        // Duração nula e duração zero caem na mesma mensagem: nos dois casos falta uma duração válida
        if (filme.getDuracaoMinutos() == null || filme.getDuracaoMinutos() <= 0) {
            return ResponseEntity.badRequest().body("Erro: a duracao deve ser maior que zero");
        }
        Filme salvo = repository.save(filme);
        return ResponseEntity.created(URI.create("/filmes/" + salvo.getId())).body(salvo);
    }

    @GetMapping
    public List<Filme> listar() {
        return repository.findAll();
    }

    // Versão 2 do README, como o enunciado pede. O exercício 03 troca por map/orElse.
    @GetMapping("/{id}")
    public ResponseEntity<Filme> buscar(@PathVariable Long id) {
        Optional<Filme> resultado = repository.findById(id);
        if (resultado.isPresent()) {
            return ResponseEntity.ok(resultado.get());
        }
        return ResponseEntity.notFound().build();
    }
}
