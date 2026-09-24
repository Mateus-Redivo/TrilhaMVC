package com.trilhamvc.biblioteca.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.biblioteca.repository.LivroRepository;

@RestController
@RequestMapping("/estatisticas")
public class EstatisticaController {

    private final LivroRepository repository;

    public EstatisticaController(LivroRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/total-de-livros")
    public String totalDeLivros() {
        return "Total de livros: " + repository.count();
    }

    // A rota /total-antes-de-2000 saiu por enquanto: volta no módulo 10.
    // Trazê-la de volta com um laço sobre findAll() aqui dentro faria o Controller
    // buscar TODOS os livros só para contar alguns, e a contagem sairia do Repository.
}
