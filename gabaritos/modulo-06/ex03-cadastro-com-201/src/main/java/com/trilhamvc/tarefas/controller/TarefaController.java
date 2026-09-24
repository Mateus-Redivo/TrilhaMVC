package com.trilhamvc.tarefas.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.tarefas.model.Tarefa;
import com.trilhamvc.tarefas.repository.TarefaRepository;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaRepository repository;

    public TarefaController(TarefaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Tarefa> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tarefa> buscar(@PathVariable Long id) {
        Tarefa tarefa = repository.findById(id).orElse(null);
        if (tarefa == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tarefa);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Tarefa tarefa) {
        if (tarefa.getTitulo() == null || tarefa.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o titulo e obrigatorio");
        }
        // Sem esta checagem, o banco recusaria o título longo e a resposta seria um 500
        if (tarefa.getTitulo().length() > 120) {
            return ResponseEntity.badRequest().body("Erro: o titulo deve ter no maximo 120 caracteres");
        }
        // Toda tarefa nova começa pendente, mesmo que o cliente mande "concluida": true.
        // A regra ficou no Controller por enquanto (veja o "Para pensar" do enunciado).
        tarefa.setConcluida(false);
        tarefa.setId(null);   // cadastro sempre cria uma tarefa nova (módulo 04)
        Tarefa salva = repository.save(tarefa);
        return ResponseEntity.created(URI.create("/tarefas/" + salva.getId())).body(salva);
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
