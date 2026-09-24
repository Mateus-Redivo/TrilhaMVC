package com.trilhamvc.lojinha.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.trilhamvc.lojinha.exception.ErroResposta;
import com.trilhamvc.lojinha.exception.RecursoNaoEncontradoException;
import com.trilhamvc.lojinha.model.Categoria;
import com.trilhamvc.lojinha.model.Produto;
import com.trilhamvc.lojinha.repository.CategoriaRepository;
import com.trilhamvc.lojinha.repository.ProdutoRepository;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoController(ProdutoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Produto buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody Produto produto) {
        Long categoriaId = produto.getCategoria().getId();
        if (categoriaId == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id da categoria"));
        }
        // Troca o esboço {"id": 1} pela categoria do banco; sem isso, a resposta sairia com nome null
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("categoria", categoriaId));
        produto.setCategoria(categoria);

        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }
}
