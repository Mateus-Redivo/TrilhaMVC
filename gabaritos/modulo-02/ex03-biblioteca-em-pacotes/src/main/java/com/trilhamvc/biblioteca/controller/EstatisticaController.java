package com.trilhamvc.biblioteca.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.biblioteca.repository.LivroRepository;

// Recebe o mesmo bean LivroRepository que o LivroController: por isso enxerga os cadastros.
@RestController
@RequestMapping("/estatisticas")
public class EstatisticaController {

    private final LivroRepository repository;

    public EstatisticaController(LivroRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/total-de-livros")
    public String totalDeLivros() {
        return "Total de livros: " + repository.contar();
    }

    @GetMapping("/total-antes-de-2000")
    public String totalAntesDe2000() {
        return "Livros publicados antes de 2000: " + repository.contarPublicadosAntesDe(2000);
    }
}
