package com.trilhamvc.loja.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// Não sabe onde os produtos ficam guardados, nem como o JSON é montado.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Produto> listar() {
        return repository.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable long id) {
        Produto produto = repository.buscarPorId(id);
        if (produto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(produto);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        // A validação ainda mora aqui. No módulo 11 ela ganha um lugar melhor.
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        // NOVO no módulo 03: com Double, um JSON sem "preco" chega como null.
        // Com double, ele chegava como 0.0 e o produto era cadastrado de graça, sem aviso.
        if (produto.getPreco() == null || produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio e deve ser maior ou igual a zero");
        }
        return ResponseEntity.ok(repository.salvar(produto));
    }
}
