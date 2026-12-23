package com.trilhamvc.oficina.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.oficina.model.Peca;
import com.trilhamvc.oficina.repository.PecaRepository;

@RestController
@RequestMapping("/pecas")
public class PecaController {

    private final PecaRepository repository;

    public PecaController(PecaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Peca> listar() {
        return repository.listarTodas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Peca> buscar(@PathVariable long id) {
        Peca peca = repository.buscarPorId(id);
        if (peca == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(peca);
    }

    @PostMapping
    public Peca cadastrar(@RequestBody Peca peca) {
        return repository.salvar(peca);
    }
}
