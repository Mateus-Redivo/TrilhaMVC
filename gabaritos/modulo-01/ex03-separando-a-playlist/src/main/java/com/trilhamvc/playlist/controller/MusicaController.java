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
        return repository.listarTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Musica> buscar(@PathVariable long id) {
        Musica musica = repository.buscarPorId(id);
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
        if (musica.getDuracaoSegundos() <= 0) {
            return ResponseEntity.badRequest().body("Erro: a duracao deve ser maior que zero");
        }
        return ResponseEntity.ok(repository.salvar(musica));
    }

    // Por que aqui: não é de UMA música (então não é da Musica) e não é guardar nem
    // buscar dados (então não é do Repository). Sobrou o Controller, mas ele deveria
    // só receber e responder, e este cálculo não é nenhuma das duas coisas.
    // Nenhum dos três lugares serve direito: é o problema que o módulo 14 discute.
    @GetMapping("/duracao-total")
    public String duracaoTotal() {
        int total = 0;
        for (Musica m : repository.listarTodas()) {
            total += m.getDuracaoSegundos();
        }
        return (total / 60) + " min " + (total % 60) + " s";
    }
}
