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
// Setas que saem daqui: Controller -> Repository e Controller -> Produto. Nenhuma volta.
// Não sabe onde os produtos ficam guardados, nem como o JSON é montado.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    // Injeção de dependência: o Controller declara do que precisa, e o Spring entrega pronto.
    // Não existe "new ProdutoRepository()" em nenhum lugar do projeto.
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
        if (produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        return ResponseEntity.ok(repository.salvar(produto));
    }
}
