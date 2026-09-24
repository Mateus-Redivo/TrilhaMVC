package com.trilhamvc.loja.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.loja.repository.ProdutoRepository;

// NOVO no módulo 02: um segundo Controller que usa o MESMO ProdutoRepository.
// Ele existe para provar a injeção de dependência: o que o ProdutoController cadastra,
// este Controller enxerga, porque os dois recebem o mesmo objeto criado pelo Spring.
@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final ProdutoRepository repository;

    public RelatorioController(ProdutoRepository repository) {
        this.repository = repository;
        // Para o "Experimente:" do README, troque a linha acima por:
        // this.repository = new ProdutoRepository();
    }

    // GET /relatorios/total-de-produtos -> "Total de produtos: 2"
    @GetMapping("/total-de-produtos")
    public String totalDeProdutos() {
        return "Total de produtos: " + repository.contar();
    }
}
