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

import com.trilhamvc.loja.exception.CampoInvalidoException;
import com.trilhamvc.loja.exception.RecursoNaoEncontradoException;
import com.trilhamvc.loja.exception.RegraDeNegocioException;
import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// NOVO no módulo 12: quando algo dá errado, o Controller LANÇA uma exceção e segue a vida.
// Ele não monta mais nenhuma resposta de erro, e não tem nenhum try/catch:
// quem transforma a exceção em resposta é o GlobalExceptionHandler.
// Com isso, os métodos devolvem o tipo direto (Produto, List<Produto>) quando o sucesso é 200.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Produto> listar(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAllByOrderByNomeAsc();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    @GetMapping("/faixa-de-preco")
    public List<Produto> listarPorFaixaDePreco(@RequestParam Double minimo, @RequestParam Double maximo) {
        if (minimo > maximo) {
            throw new CampoInvalidoException("minimo", "o minimo deve ser menor ou igual ao maximo");
        }
        return repository.findByPrecoBetween(minimo, maximo);
    }

    @GetMapping("/baratos")
    public List<Produto> listarBaratos(@RequestParam(defaultValue = "100") Double maximo) {
        return repository.findByPrecoLessThanEqualOrderByPrecoAsc(maximo);
    }

    // NOVO no módulo 12: orElseThrow. Se o Optional tiver o produto, devolve o produto;
    // se estiver vazio, lança a exceção criada pela lambda. Sem if, sem ResponseEntity.
    @GetMapping("/{id}")
    public Produto buscar(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
    }

    // O 201 precisa de ResponseEntity (status e Location); o erro não precisa mais
    @PostMapping
    public ResponseEntity<Produto> cadastrar(@Valid @RequestBody Produto produto) {
        // NOVO no módulo 12: uma regra de NEGÓCIO. O produto é válido, mas a loja
        // não aceita dois com o mesmo nome: 409 Conflict.
        if (repository.existsByNomeIgnoreCase(produto.getNome())) {
            throw new RegraDeNegocioException("ja existe um produto com o nome " + produto.getNome());
        }
        Produto salvo = repository.save(produto);
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
    }

    // O PUT não confere o nome repetido: renomear o Mouse para "Teclado" passa.
    // Copiar o if do POST resolveria, mas espalharia a regra por mais um método.
    // O módulo 14 volta a esse problema.
    @PutMapping("/{id}")
    public Produto atualizar(@PathVariable Long id, @Valid @RequestBody Produto dados) {
        Produto existente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
        existente.setNome(dados.getNome());
        existente.setPreco(dados.getPreco());
        existente.setCusto(dados.getCusto());
        return repository.save(existente);
    }

    // Sem @Valid, como no módulo 11. Os ifs continuam, mas agora lançam CampoInvalidoException:
    // o cliente recebe o mesmo formato de um erro de @Valid, com o campo e a mensagem.
    @PatchMapping("/{id}")
    public Produto alterar(@PathVariable Long id, @RequestBody Produto dados) {
        Produto existente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
        // Primeiro confere tudo, depois altera: assim um erro no preço não deixa o nome já trocado
        if (dados.getNome() != null && dados.getNome().isBlank()) {
            throw new CampoInvalidoException("nome", "o nome e obrigatorio");
        }
        if (dados.getNome() != null && dados.getNome().length() > 100) {
            throw new CampoInvalidoException("nome", "o nome deve ter no maximo 100 caracteres");
        }
        if (dados.getPreco() != null && dados.getPreco() < 0) {
            throw new CampoInvalidoException("preco", "o preco deve ser maior ou igual a zero");
        }
        if (dados.getCusto() != null && dados.getCusto() < 0) {
            throw new CampoInvalidoException("custo", "o custo deve ser maior ou igual a zero");
        }
        if (dados.getNome() != null) {
            existente.setNome(dados.getNome());
        }
        if (dados.getPreco() != null) {
            existente.setPreco(dados.getPreco());
        }
        if (dados.getCusto() != null) {
            existente.setCusto(dados.getCusto());
        }
        return repository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("produto", id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
