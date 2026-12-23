package com.trilhamvc.pecas.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.pecas.model.Peca;
import com.trilhamvc.pecas.repository.PecaRepository;

@RestController
@RequestMapping("/pecas")
public class PecaController {

    private final PecaRepository repository;

    public PecaController(PecaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Peca> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Peca> buscar(@PathVariable Long id) {
        Peca peca = repository.findById(id).orElse(null);
        if (peca == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(peca);
    }

    @PostMapping
    public ResponseEntity<Peca> cadastrar(@RequestBody Peca peca) {
        Peca salva = repository.save(peca);
        return ResponseEntity.created(URI.create("/pecas/" + salva.getId())).body(salva);
    }
}
