package com.trilhamvc.ola.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// A única classe escrita à mão neste módulo.
// As anotações serão explicadas no módulo 05; aqui basta ver que funcionam.
@RestController
public class OlaController {

    // Responde a GET /ola
    @GetMapping("/ola")
    public String ola() {
        return "Ola, API!";
    }
}
