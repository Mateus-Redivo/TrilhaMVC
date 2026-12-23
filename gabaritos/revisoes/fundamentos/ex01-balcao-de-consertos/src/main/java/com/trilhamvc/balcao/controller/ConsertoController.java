package com.trilhamvc.balcao.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.balcao.model.Conserto;
import com.trilhamvc.balcao.repository.ConsertoRepository;

@RestController
@RequestMapping("/consertos")
public class ConsertoController {

    private final ConsertoRepository repository;

    public ConsertoController(ConsertoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Conserto> listar() {
        return repository.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Conserto> buscar(@PathVariable long id) {
        Conserto conserto = repository.buscarPorId(id);
        if (conserto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(conserto);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Conserto conserto) {
        if (conserto.getCliente() == null || conserto.getCliente().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o cliente e obrigatorio");
        }
        if (conserto.getValor() <= 0) {
            return ResponseEntity.badRequest().body("Erro: o valor deve ser maior que zero");
        }
        return ResponseEntity.ok(repository.salvar(conserto));
    }
}
