package com.trilhamvc.loja.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// Neste módulo ganha filtros: o cliente escolhe O QUE listar pelos parâmetros da URL.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    // NOVO no módulo 10: GET /produtos ou GET /produtos?nome=tec
    // required = false: sem o parâmetro, "nome" chega null e a rota lista tudo, em ordem de nome
    @GetMapping
    public List<Produto> listar(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAllByOrderByNomeAsc();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    // NOVO no módulo 10: GET /produtos/faixa-de-preco?minimo=50&maximo=200
    // Os dois parâmetros são obrigatórios: se faltar um, o Spring responde 400 sozinho
    @GetMapping("/faixa-de-preco")
    public ResponseEntity<?> listarPorFaixaDePreco(@RequestParam Double minimo, @RequestParam Double maximo) {
        if (minimo > maximo) {
            return ResponseEntity.badRequest().body("Erro: o minimo deve ser menor ou igual ao maximo");
        }
        return ResponseEntity.ok(repository.findByPrecoBetween(minimo, maximo));
    }

    // NOVO no módulo 10: GET /produtos/baratos ou GET /produtos/baratos?maximo=200
    // defaultValue: sem o parâmetro, vale 100 (e o parâmetro deixa de ser obrigatório)
    @GetMapping("/baratos")
    public List<Produto> listarBaratos(@RequestParam(defaultValue = "100") Double maximo) {
        return repository.findByPrecoLessThanEqualOrderByPrecoAsc(maximo);
    }

    // As rotas abaixo são as mesmas do módulo 09.
    // O Spring escolhe "/faixa-de-preco" e "/baratos" antes de "/{id}": caminho fixo ganha de variável.

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (produto.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
        if (dados.getNome() == null || dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (dados.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        return repository.findById(id)
                .map(existente -> {
                    existente.setNome(dados.getNome());
                    existente.setPreco(dados.getPreco());
                    existente.setCusto(dados.getCusto());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Produto dados) {
        if (dados.getNome() != null && dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome nao pode ficar vazio");
        }
        if (dados.getPreco() != null && dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        return repository.findById(id)
                .map(existente -> {
                    if (dados.getNome() != null) {
                        existente.setNome(dados.getNome());
                    }
                    if (dados.getPreco() != null) {
                        existente.setPreco(dados.getPreco());
                    }
                    if (dados.getCusto() != null) {
                        existente.setCusto(dados.getCusto());
                    }
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
