package com.trilhamvc.filmes.controller;

import java.net.URI;
import java.util.List;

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

    @GetMapping("/{id}")
    public ResponseEntity<Filme> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Cada map muda o que está dentro da caixa:
    // Optional<Filme> -> Optional<Integer> -> Optional<String> -> Optional<ResponseEntity<String>>
    // Se o filme não existe, nenhum map executa e o orElse devolve o 404.
    @GetMapping("/{id}/duracao-formatada")
    public ResponseEntity<String> duracaoFormatada(@PathVariable Long id) {
        return repository.findById(id)
                .map(Filme::getDuracaoMinutos)
                .map(minutos -> (minutos / 60) + "h " + (minutos % 60) + "min")
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Para pensar: se duracaoMinutos for null (inserido direto pelo data.sql), o primeiro map
    // devolve uma caixa vazia e a rota responde 404, como se o FILME não existisse.
    // A resposta mente sobre o motivo. O módulo 12 mostra como devolver um erro que diga a verdade.
}
