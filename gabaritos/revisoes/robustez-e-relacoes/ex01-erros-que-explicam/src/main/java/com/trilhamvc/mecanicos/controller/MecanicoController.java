package com.trilhamvc.mecanicos.controller;

import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.mecanicos.exception.RecursoNaoEncontradoException;
import com.trilhamvc.mecanicos.exception.RegraDeNegocioException;
import com.trilhamvc.mecanicos.model.Mecanico;
import com.trilhamvc.mecanicos.repository.MecanicoRepository;

@RestController
@RequestMapping("/mecanicos")
public class MecanicoController {

    private final MecanicoRepository repository;

    public MecanicoController(MecanicoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{id}")
    public Mecanico buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("mecanico", id));
    }

    @PostMapping
    public ResponseEntity<Mecanico> cadastrar(@Valid @RequestBody Mecanico mecanico) {
        if (repository.existsByMatricula(mecanico.getMatricula())) {
            throw new RegraDeNegocioException("matricula ja cadastrada");
        }
        Mecanico salvo = repository.save(mecanico);
        return ResponseEntity.created(URI.create("/mecanicos/" + salvo.getId())).body(salvo);
    }
}
