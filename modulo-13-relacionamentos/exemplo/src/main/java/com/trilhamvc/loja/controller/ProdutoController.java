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
import jakarta.validation.Valid;

import com.trilhamvc.loja.exception.ErroResposta;
import com.trilhamvc.loja.exception.RecursoNaoEncontradoException;
import com.trilhamvc.loja.exception.RegraDeNegocioException;
import com.trilhamvc.loja.model.Categoria;
import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.CategoriaRepository;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// Não sabe onde os produtos ficam guardados, nem como o JSON é montado.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    // NOVO no módulo 13: o Controller precisa achar a categoria que vem no corpo
    private final CategoriaRepository categoriaRepository;

    public ProdutoController(ProdutoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    // GET /produtos ou GET /produtos?nome=tec (módulo 10)
    @GetMapping
    public List<Produto> listar(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAllByOrderByNomeAsc();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    // GET /produtos/faixa-de-preco?minimo=50&maximo=200 (módulo 10)
    @GetMapping("/faixa-de-preco")
    public ResponseEntity<?> listarPorFaixaDePreco(@RequestParam Double minimo, @RequestParam Double maximo) {
        if (minimo > maximo) {
            return ResponseEntity.badRequest()
                    .body(new ErroResposta(400, "o minimo deve ser menor ou igual ao maximo"));
        }
        return ResponseEntity.ok(repository.findByPrecoBetween(minimo, maximo));
    }

    // GET /produtos/baratos ou GET /produtos/baratos?maximo=200 (módulo 10)
    @GetMapping("/baratos")
    public List<Produto> listarBaratos(@RequestParam(defaultValue = "100") Double maximo) {
        return repository.findByPrecoLessThanEqualOrderByPrecoAsc(maximo);
    }

    @GetMapping("/{id}")
    public Produto buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody Produto produto) {
        if (repository.existsByNomeIgnoreCase(produto.getNome())) {
            throw new RegraDeNegocioException("ja existe um produto com o nome " + produto.getNome());
        }

        // NOVO no módulo 13: o corpo traz só "categoria": {"id": 1}.
        // Trocamos esse esboço pela categoria de verdade, buscada no banco.
        Long categoriaId = produto.getCategoria().getId();
        if (categoriaId == null) {
            // findById(null) explodiria num 500. Melhor avisar o cliente.
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id da categoria"));
        }
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("categoria", categoriaId));
        produto.setCategoria(categoria);

        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    // PUT substitui tudo: nome, preço, custo e categoria (módulo 09)
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody Produto dados) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
        // Repare: o POST recusa nome repetido, o PUT não. O módulo 14 volta a isso.

        // NOVO no módulo 13: a mesma busca de categoria do POST, copiada
        Long categoriaId = dados.getCategoria().getId();
        if (categoriaId == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id da categoria"));
        }
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("categoria", categoriaId));

        produto.setNome(dados.getNome());
        produto.setPreco(dados.getPreco());
        produto.setCusto(dados.getCusto());
        produto.setCategoria(categoria);
        return ResponseEntity.ok(repository.save(produto));
    }

    // PATCH altera só o que veio no corpo (módulo 09). @Valid não serve aqui:
    // os campos que não vieram chegam nulos e seriam reprovados (módulo 11).
    // Trocar de categoria é pelo PUT: aqui a categoria do corpo é ignorada.
    @PatchMapping("/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Produto dados) {
        if (dados.getNome() != null && dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "o nome e obrigatorio"));
        }
        if (dados.getNome() != null && dados.getNome().length() > 100) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "o nome deve ter no maximo 100 caracteres"));
        }
        if (dados.getPreco() != null && dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "o preco deve ser maior ou igual a zero"));
        }
        if (dados.getCusto() != null && dados.getCusto() < 0) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "o custo deve ser maior ou igual a zero"));
        }

        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
        if (dados.getNome() != null) {
            produto.setNome(dados.getNome());
        }
        if (dados.getPreco() != null) {
            produto.setPreco(dados.getPreco());
        }
        if (dados.getCusto() != null) {
            produto.setCusto(dados.getCusto());
        }
        return ResponseEntity.ok(repository.save(produto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
        repository.delete(produto);
        return ResponseEntity.noContent().build();
    }
}
