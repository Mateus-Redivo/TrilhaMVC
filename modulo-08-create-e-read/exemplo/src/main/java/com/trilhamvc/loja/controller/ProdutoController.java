package com.trilhamvc.loja.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// Neste módulo o foco é o C e o R do CRUD: cadastrar (Create) e consultar (Read).
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    // CREATE: valida, salva e responde 201 com o endereço do produto novo
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        // A validação ainda mora aqui, em ifs. No módulo 11 ela ganha um lugar melhor.
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (produto.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        // O save devolve o produto já com o id que o banco gerou
        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    // READ (todos): lista vazia não é erro. Sem produtos, a resposta é 200 com []
    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    // READ (um): NOVO no módulo 08, escrito com map e orElse.
    // findById devolve um Optional<Produto>: uma caixa que pode estar vazia.
    //   map(ResponseEntity::ok) -> se a caixa tem um produto, troca por ResponseEntity.ok(produto)
    //                              (é o mesmo que a lambda: produto -> ResponseEntity.ok(produto))
    //   orElse(...)             -> abre a caixa; se estiver vazia, usa o 404
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE: veio do módulo 06 e fica aqui só para você conseguir esvaziar a lista.
    // O módulo 09 trata Update e Delete com calma.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
