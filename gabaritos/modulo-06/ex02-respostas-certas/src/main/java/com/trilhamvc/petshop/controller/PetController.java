package com.trilhamvc.petshop.controller;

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

import com.trilhamvc.petshop.model.Pet;
import com.trilhamvc.petshop.repository.PetRepository;

@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetRepository repository;

    public PetController(PetRepository repository) {
        this.repository = repository;
    }

    // Continua devolvendo a lista direto: aqui o 200 já era o status certo
    @GetMapping
    public List<Pet> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pet> buscar(@PathVariable Long id) {
        Pet pet = repository.findById(id).orElse(null);
        if (pet == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pet);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Pet pet) {
        if (pet.getNome() == null || pet.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (pet.getIdade() != null && pet.getIdade() < 0) {
            return ResponseEntity.badRequest().body("Erro: a idade nao pode ser negativa");
        }
        Pet salvo = repository.save(pet);
        return ResponseEntity.created(URI.create("/pets/" + salvo.getId())).body(salvo);
    }

    // O deleteById não reclama de id inexistente (ele só apaga se achar),
    // então a checagem com existsById é o que permite responder 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
