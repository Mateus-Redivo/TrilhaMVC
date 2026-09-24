package com.trilhamvc.playlist.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.playlist.model.Musica;
import com.trilhamvc.playlist.repository.MusicaRepository;

@RestController
@RequestMapping("/musicas")
public class MusicaController {

    private final MusicaRepository repository;

    public MusicaController(MusicaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Musica> listar() {
        return repository.findAll();
    }

    @GetMapping("/quantidade")
    public long quantidade() {
        return repository.count();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Musica> buscar(@PathVariable Long id) {
        Musica musica = repository.findById(id).orElse(null);
        if (musica == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(musica);
    }

    @PostMapping
    public ResponseEntity<?> adicionar(@RequestBody Musica musica) {
        if (musica.getTitulo() == null || musica.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o titulo e obrigatorio");
        }
        if (musica.getDuracaoSegundos() == null || musica.getDuracaoSegundos() <= 0) {
            return ResponseEntity.badRequest().body("Erro: a duracao deve ser maior que zero");
        }
        musica.setId(null);
        return ResponseEntity.ok(repository.save(musica));
    }

    // Continua aqui pelo mesmo motivo do módulo 01: não é de uma música só e não é
    // guardar nem buscar dados. Agora com um custo a mais: o findAll traz todas as
    // músicas do banco só para somar uma coluna (veja o "Para pensar" do enunciado).
    @GetMapping("/duracao-total")
    public String duracaoTotal() {
        int total = 0;
        for (Musica m : repository.findAll()) {
            total += m.getDuracaoSegundos();
        }
        return (total / 60) + " min " + (total % 60) + " s";
    }
}
