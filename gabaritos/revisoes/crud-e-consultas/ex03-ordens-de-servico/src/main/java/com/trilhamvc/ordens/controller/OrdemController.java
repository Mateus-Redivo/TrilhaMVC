package com.trilhamvc.ordens.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.ordens.model.Ordem;
import com.trilhamvc.ordens.repository.OrdemRepository;

@RestController
@RequestMapping("/ordens")
public class OrdemController {

    private final OrdemRepository repository;

    public OrdemController(OrdemRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Ordem> listar(@RequestParam(required = false) String situacao,
                              @RequestParam(required = false) String cliente) {
        if (situacao != null && cliente != null) {
            return repository.findBySituacaoAndClienteContainingIgnoreCase(situacao, cliente);
        }
        if (situacao != null) {
            return repository.findBySituacao(situacao);
        }
        if (cliente != null) {
            return repository.findByClienteContainingIgnoreCase(cliente);
        }
        return repository.findAll();
    }

    @PostMapping
    public ResponseEntity<Ordem> abrir(@RequestBody Ordem ordem) {
        ordem.setSituacao("aberta");
        Ordem salva = repository.save(ordem);
        return ResponseEntity.created(URI.create("/ordens/" + salva.getId())).body(salva);
    }

    @PatchMapping("/{id}/conclusao")
    public ResponseEntity<?> concluir(@PathVariable Long id) {
        Ordem ordem = repository.findById(id).orElse(null);
        if (ordem == null) {
            return ResponseEntity.notFound().build();
        }
        if (ordem.getSituacao().equals("concluida")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ordem ja concluida");
        }
        ordem.setSituacao("concluida");
        return ResponseEntity.ok(repository.save(ordem));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable Long id) {
        Ordem ordem = repository.findById(id).orElse(null);
        if (ordem == null) {
            return ResponseEntity.notFound().build();
        }
        if (ordem.getSituacao().equals("concluida")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ordem concluida nao pode ser apagada");
        }
        repository.delete(ordem);
        return ResponseEntity.noContent().build();
    }
}
