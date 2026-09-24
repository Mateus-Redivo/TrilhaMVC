package com.trilhamvc.cartao.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CartaoController {

    // Os dois textos ficam em constantes para o /cartao reaproveitar sem repetir
    private static final String NOME = "Ana Souza";
    private static final String CURSO = "Tecnico em Desenvolvimento de Sistemas";

    @GetMapping("/nome")
    public String nome() {
        return NOME;
    }

    @GetMapping("/curso")
    public String curso() {
        return CURSO;
    }

    @GetMapping("/cartao")
    public String cartao() {
        return NOME + " | " + CURSO;
    }
}
