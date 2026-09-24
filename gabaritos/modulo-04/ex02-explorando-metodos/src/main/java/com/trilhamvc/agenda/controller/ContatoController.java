package com.trilhamvc.agenda.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.agenda.model.Contato;
import com.trilhamvc.agenda.repository.ContatoRepository;

@RestController
@RequestMapping("/contatos")
public class ContatoController {

    private final ContatoRepository repository;

    public ContatoController(ContatoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Contato> listar() {
        return repository.findAll();
    }

    @GetMapping("/quantidade")
    public long quantidade() {
        return repository.count();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contato> buscar(@PathVariable Long id) {
        Contato contato = repository.findById(id).orElse(null);
        if (contato == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(contato);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Contato contato) {
        if (contato.getNome() == null || contato.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        contato.setId(null);
        return ResponseEntity.ok(repository.save(contato));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> remover(@PathVariable Long id) {
        // Sem esta checagem, o deleteById de um id inexistente não faz nada e não avisa:
        // a API responderia "removido" para algo que nunca existiu.
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.ok("Contato " + id + " removido");
    }
}
