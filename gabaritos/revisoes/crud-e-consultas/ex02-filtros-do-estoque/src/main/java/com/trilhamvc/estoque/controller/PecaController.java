package com.trilhamvc.estoque.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.estoque.model.Peca;
import com.trilhamvc.estoque.repository.PecaRepository;

@RestController
@RequestMapping("/pecas")
public class PecaController {

    private final PecaRepository repository;

    public PecaController(PecaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Peca> listar(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAllByOrderByNomeAsc();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    @GetMapping("/em-falta")
    public List<Peca> emFalta(@RequestParam(defaultValue = "1") Integer limite) {
        return repository.findByEstoqueLessThanOrderByEstoqueAsc(limite);
    }

    @GetMapping("/marca")
    public List<Peca> porMarca(@RequestParam String marca) {
        return repository.findByMarcaIgnoreCase(marca);
    }
}
