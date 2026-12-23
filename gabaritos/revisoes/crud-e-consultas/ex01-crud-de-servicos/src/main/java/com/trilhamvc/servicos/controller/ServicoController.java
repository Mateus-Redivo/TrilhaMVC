package com.trilhamvc.servicos.controller;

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
import com.trilhamvc.servicos.model.Servico;
import com.trilhamvc.servicos.repository.ServicoRepository;

@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final ServicoRepository repository;

    public ServicoController(ServicoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Servico> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servico> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Servico> cadastrar(@RequestBody Servico servico) {
        Servico salvo = repository.save(servico);
        return ResponseEntity.created(URI.create("/servicos/" + salvo.getId())).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servico> substituir(@PathVariable Long id, @RequestBody Servico dados) {
        Servico servico = repository.findById(id).orElse(null);
        if (servico == null) {
            return ResponseEntity.notFound().build();
        }
        servico.setNome(dados.getNome());
        servico.setPreco(dados.getPreco());
        servico.setMinutos(dados.getMinutos());
        return ResponseEntity.ok(repository.save(servico));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Servico> alterar(@PathVariable Long id, @RequestBody Servico dados) {
        Servico servico = repository.findById(id).orElse(null);
        if (servico == null) {
            return ResponseEntity.notFound().build();
        }
        if (dados.getNome() != null) {
            servico.setNome(dados.getNome());
        }
        if (dados.getPreco() != null) {
            servico.setPreco(dados.getPreco());
        }
        if (dados.getMinutos() != null) {
            servico.setMinutos(dados.getMinutos());
        }
        return ResponseEntity.ok(repository.save(servico));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
