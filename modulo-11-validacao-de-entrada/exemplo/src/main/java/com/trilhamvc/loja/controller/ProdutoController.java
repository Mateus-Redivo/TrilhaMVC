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

import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// NOVO no módulo 11: POST e PUT não têm mais nenhum if de validação.
// As regras estão na entidade Produto, e o @Valid manda o Spring conferir
// ANTES de o método rodar. Se algo falhar, o método nem é chamado: a resposta é 400.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    // GET /produtos (todos, em ordem de nome) ou GET /produtos?nome=tec
    @GetMapping
    public List<Produto> listar(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAllByOrderByNomeAsc();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    // GET /produtos/faixa-de-preco?minimo=50&maximo=200
    @GetMapping("/faixa-de-preco")
    public ResponseEntity<?> listarPorFaixaDePreco(@RequestParam Double minimo, @RequestParam Double maximo) {
        // Este if continua: a regra compara dois parâmetros da URL, não um objeto com anotações
        if (minimo > maximo) {
            return ResponseEntity.badRequest().body("Erro: o minimo deve ser menor ou igual ao maximo");
        }
        return ResponseEntity.ok(repository.findByPrecoBetween(minimo, maximo));
    }

    // GET /produtos/baratos ou GET /produtos/baratos?maximo=200
    @GetMapping("/baratos")
    public List<Produto> listarBaratos(@RequestParam(defaultValue = "100") Double maximo) {
        return repository.findByPrecoLessThanEqualOrderByPrecoAsc(maximo);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // NOVO no módulo 11: @Valid. Se a execução chegou na primeira linha do método,
    // o produto já passou por todas as regras da entidade. No módulo 10 eram três ifs aqui.
    @PostMapping
    public ResponseEntity<Produto> cadastrar(@Valid @RequestBody Produto produto) {
        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    // O PUT substitui o produto inteiro, então o corpo precisa estar completo e válido,
    // exatamente como no POST. O mesmo @Valid resolve os dois.
    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @Valid @RequestBody Produto dados) {
        return repository.findById(id)
                .map(existente -> {
                    existente.setNome(dados.getNome());
                    existente.setPreco(dados.getPreco());
                    existente.setCusto(dados.getCusto());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // O PATCH NÃO usa @Valid, de propósito. O corpo traz só o que muda:
    // { "preco": 99.0 } chega com o nome nulo, e o @NotBlank recusaria um pedido correto.
    // Por isso ele confere à mão só os campos que vieram, repetindo as regras e as mensagens
    // da entidade (inclusive a do custo, que nenhum if conferia até o módulo 10).
    // O módulo 12 dá a esse erro o mesmo formato dos outros.
    @PatchMapping("/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Produto dados) {
        if (dados.getNome() != null && dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (dados.getNome() != null && dados.getNome().length() > 100) {
            return ResponseEntity.badRequest().body("Erro: o nome deve ter no maximo 100 caracteres");
        }
        if (dados.getPreco() != null && dados.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        if (dados.getCusto() != null && dados.getCusto() < 0) {
            return ResponseEntity.badRequest().body("Erro: o custo deve ser maior ou igual a zero");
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
