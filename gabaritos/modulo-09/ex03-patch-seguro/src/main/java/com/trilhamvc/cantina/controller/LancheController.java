package com.trilhamvc.cantina.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.cantina.model.Lanche;
import com.trilhamvc.cantina.repository.LancheRepository;

// Parte 1: por que o PATCH original apagava dados.
// PATCH /lanches/2 com {"estoque": 5} deixava a coxinha com preco 0.0 e disponivel false.
// O Jackson cria o objeto "dados" com o construtor vazio e só chama os setters dos campos
// que vieram. Os outros ficam com o valor padrão do tipo primitivo: 0.0 (double), 0 (int)
// e false (boolean). Esses valores são indistinguíveis de um pedido real ("preço zero",
// "indisponível"), então o PATCH copiava todos para o lanche. Com Double, Integer e Boolean,
// o campo que não veio fica null, e null tem um significado só: "não enviado".
@RestController
@RequestMapping("/lanches")
public class LancheController {

    private final LancheRepository repository;

    public LancheController(LancheRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Lanche> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lanche> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Lanche dados) {
        if (dados.getNome() != null && dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome nao pode ficar vazio");
        }
        // < 0, e não <= 0: preço zero é um pedido legítimo (lanche de cortesia)
        if (dados.getPreco() != null && dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        if (dados.getEstoque() != null && dados.getEstoque() < 0) {
            return ResponseEntity.badRequest().body("Erro: o estoque deve ser maior ou igual a zero");
        }
        return repository.findById(id)
                .map(existente -> {
                    if (dados.getNome() != null) {
                        existente.setNome(dados.getNome());
                    }
                    if (dados.getPreco() != null) {
                        existente.setPreco(dados.getPreco());
                    }
                    if (dados.getEstoque() != null) {
                        existente.setEstoque(dados.getEstoque());
                    }
                    if (dados.getDisponivel() != null) {
                        existente.setDisponivel(dados.getDisponivel());
                    }
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Para pensar: com esta convenção, "preco": null é igual a não mandar o preço,
    // então o PATCH não consegue apagar um campo. Alternativas: um PUT com o lanche
    // inteiro, uma rota específica (DELETE /lanches/{id}/preco) ou uma convenção
    // diferente no JSON (ler o corpo como Map e diferenciar "chave ausente" de
    // "chave com null"). Cada uma troca simplicidade por expressividade.
}
