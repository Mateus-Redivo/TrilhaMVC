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
import jakarta.validation.Valid;

import com.trilhamvc.loja.exception.RecursoNaoEncontradoException;
import com.trilhamvc.loja.exception.RegraDeNegocioException;
import com.trilhamvc.loja.model.Categoria;
import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.CategoriaRepository;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: as rotas de /categorias.
// Desde o módulo 13, recebe DOIS repositories: o das categorias e o dos produtos,
// porque a rota aninhada e o DELETE precisam saber dos produtos de uma categoria.
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaRepository repository;
    private final ProdutoRepository produtoRepository;

    public CategoriaController(CategoriaRepository repository, ProdutoRepository produtoRepository) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
    }

    @GetMapping
    public List<Categoria> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Categoria buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("categoria", id));
    }

    // Rota aninhada: "os produtos DA categoria {id}".
    @GetMapping("/{id}/produtos")
    public List<Produto> listarProdutos(@PathVariable Long id) {
        // Sem esta checagem, /categorias/99/produtos responderia [] (200),
        // e o cliente acharia que a categoria 99 existe e só está vazia.
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("categoria", id);
        }
        return produtoRepository.findByCategoriaId(id);
    }

    @PostMapping
    public ResponseEntity<Categoria> cadastrar(@Valid @RequestBody Categoria categoria) {
        // O id da Categoria não é READ_ONLY (o corpo do produto precisa dele, veja o README).
        // Então, no cadastro, descartamos à mão um "id" que venha no corpo: quem escolhe é o banco.
        categoria.setId(null);
        Categoria salva = repository.save(categoria);
        return ResponseEntity.created(URI.create("/categorias/" + salva.getId())).body(salva);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Categoria categoria = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("categoria", id));
        // Apagar o pai: se algum produto ainda aponta para esta categoria, o banco recusa
        // (chave estrangeira) e o cliente veria um 500. Checamos antes e respondemos 409.
        if (produtoRepository.existsByCategoriaId(id)) {
            throw new RegraDeNegocioException("categoria possui produtos e nao pode ser removida");
        }
        repository.delete(categoria);
        return ResponseEntity.noContent().build();
    }
}
