package com.trilhamvc.agenda.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.agenda.model.Contato;
import com.trilhamvc.agenda.repository.ContatoRepository;

// O "de -> para" completo está no DE-PARA.md, na raiz do projeto.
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

    // Caminhos fixos ganham de /{id}: "favoritos" e "quantidade" nunca viram id
    @GetMapping("/favoritos")
    public List<Contato> listarFavoritos() {
        List<Contato> favoritos = new ArrayList<>();
        for (Contato c : repository.findAll()) {
            if (c.isFavorito()) {
                favoritos.add(c);
            }
        }
        return favoritos;
    }

    @GetMapping("/quantidade")
    public long contar() {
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
        contato.setId(null);   // cadastro sempre cria um contato novo (módulo 04)
        return ResponseEntity.ok(repository.save(contato));
    }

    // Era GET /contato/deletar/{id}: um GET que apagava dados e respondia 200 mesmo sem apagar nada
    @DeleteMapping("/{id}")
    public ResponseEntity<String> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.ok("Contato removido");
    }

    // O favorito é tratado como algo que pertence ao contato: PUT coloca, DELETE tira.
    @PutMapping("/{id}/favorito")
    public ResponseEntity<Contato> marcarFavorito(@PathVariable Long id) {
        return definirFavorito(id, true);
    }

    @DeleteMapping("/{id}/favorito")
    public ResponseEntity<Contato> desmarcarFavorito(@PathVariable Long id) {
        return definirFavorito(id, false);
    }

    // Sem anotação de rota: é um método auxiliar comum, não um endpoint
    private ResponseEntity<Contato> definirFavorito(Long id, boolean favorito) {
        Contato contato = repository.findById(id).orElse(null);
        if (contato == null) {
            return ResponseEntity.notFound().build();
        }
        contato.setFavorito(favorito);
        return ResponseEntity.ok(repository.save(contato));
    }
}
