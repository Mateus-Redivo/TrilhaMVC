package com.trilhamvc.agenda.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.agenda.repository.HorarioRepository;

@RestController
public class ResumoController {

    private final HorarioRepository repository;

    public ResumoController(HorarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/resumo")
    public String resumo() {
        return "Horarios marcados: " + repository.contar();
    }
}
