package com.trilhamvc.limite.controller;

import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.limite.model.Mecanico;
import com.trilhamvc.limite.repository.MecanicoRepository;

@RestController
@RequestMapping("/mecanicos")
public class MecanicoController {

    private final MecanicoRepository repository;

    public MecanicoController(MecanicoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Mecanico> cadastrar(@Valid @RequestBody Mecanico mecanico) {
        Mecanico salvo = repository.save(mecanico);
        return ResponseEntity.created(URI.create("/mecanicos/" + salvo.getId())).body(salvo);
    }
}
