package com.trilhamvc.loja.controller;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

// CONTROLLER: o mesmo do módulo 13, alguns meses e alguns pedidos do cliente depois.
// Tudo funciona, e o requisicoes.http prova. O assunto do módulo 14 é outro:
// quanto deste arquivo ainda é "receber a requisição e devolver a resposta"?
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
    public List<Produto> listar(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAllByOrderByNomeAsc();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    @GetMapping("/faixa-de-preco")
    public ResponseEntity<?> listarPorFaixaDePreco(@RequestParam Double minimo, @RequestParam Double maximo) {
        if (minimo > maximo) {
            return ResponseEntity.badRequest()
                    .body(new ErroResposta(400, "o minimo deve ser menor ou igual ao maximo"));
        }
        return ResponseEntity.ok(repository.findByPrecoBetween(minimo, maximo));
    }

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

        // Pedido do cliente (março): a loja nunca vende abaixo do custo
        if (produto.getCusto() != null && produto.getPreco() < produto.getCusto()) {
            throw new RegraDeNegocioException("o preco nao pode ser menor que o custo");
        }

        Long categoriaId = produto.getCategoria().getId();
        if (categoriaId == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id da categoria"));
        }
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("categoria", categoriaId));
        produto.setCategoria(categoria);

        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @Valid @RequestBody Produto dados) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));

        // Pedido do cliente (abril): o PUT também não pode repetir nome
        for (Produto outro : repository.findAll()) {
            if (outro.getNome().equals(dados.getNome()) && !outro.getId().equals(id)) {
                throw new RegraDeNegocioException("nome ja usado por outro produto");
            }
        }

        // Pedido do cliente (março), trazido do POST
        if (dados.getCusto() != null && dados.getPreco() <= dados.getCusto()) {
            throw new RegraDeNegocioException("preco abaixo do custo");
        }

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

        // Pedido do cliente (março), trazido do POST
        if (dados.getPreco() != null && dados.getCusto() != null && dados.getPreco() < dados.getCusto()) {
            throw new RegraDeNegocioException("o preco nao pode ser menor que o custo");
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

    // Pedido do cliente (maio): reajustar o preço por um percentual.
    // Corpo: {"percentual": 10} aumenta 10%; {"percentual": -5} dá 5% de desconto.
    @PostMapping("/{id}/reajuste")
    public ResponseEntity<?> reajustar(@PathVariable Long id, @RequestBody Map<String, Double> corpo) {
        Double percentual = corpo.get("percentual");
        if (percentual == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o percentual"));
        }
        if (percentual < -50 || percentual > 100) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "o percentual deve estar entre -50 e 100"));
        }

        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));

        double novoPreco = produto.getPreco() * (1 + percentual / 100);
        novoPreco = Math.round(novoPreco * 100) / 100.0;

        if (produto.getCusto() != null && novoPreco < produto.getCusto()) {
            throw new RegraDeNegocioException("o reajuste deixaria o preco abaixo do custo");
        }

        produto.setPreco(novoPreco);
        return ResponseEntity.ok(repository.save(produto));
    }

    // Pedido do cliente (junho): simular o parcelamento no cartão.
    // Até 3 parcelas, sem juros. De 4 a 12, juros compostos de 2% ao mês.
    @GetMapping("/{id}/parcelamento")
    public ResponseEntity<?> simularParcelamento(@PathVariable Long id, @RequestParam int parcelas) {
        if (parcelas < 1 || parcelas > 12) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "o numero de parcelas deve ser de 1 a 12"));
        }

        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));

        double total = produto.getPreco();
        boolean comJuros = parcelas > 3;
        if (comJuros) {
            total = produto.getPreco() * Math.pow(1.02, parcelas);
        }
        double valorParcela = Math.round(total / parcelas * 100) / 100.0;
        total = Math.round(total * 100) / 100.0;

        Map<String, Object> simulacao = new LinkedHashMap<>();
        simulacao.put("comJuros", comJuros);
        simulacao.put("parcelas", parcelas);
        simulacao.put("total", total);
        simulacao.put("valorParcela", valorParcela);
        return ResponseEntity.ok(simulacao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Produto produto = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
        repository.delete(produto);
        return ResponseEntity.noContent().build();
    }
}
