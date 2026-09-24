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
// Continua sem saber onde os produtos ficam: antes era uma lista, agora é uma tabela,
// e esta classe quase não mudou. Só os nomes dos métodos do Repository são outros.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    // O Spring entrega aqui a implementação que ele mesmo gerou para a interface
    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();   // SELECT de todas as linhas da tabela produto
    }

    // NOVO no módulo 04: GET /produtos/quantidade -> 3
    // O Spring prefere o caminho fixo "/quantidade" ao "/{id}"; o módulo 05 explica a escolha.
    @GetMapping("/quantidade")
    public long contar() {
        return repository.count();     // SELECT count(*) ...
    }

    // O id agora é Long (e não long): o mesmo tipo declarado em JpaRepository<Produto, Long>
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        // findById devolve um Optional, uma "caixa" que pode ter o produto ou estar vazia.
        // O Optional é apresentado de verdade no módulo 08. Por enquanto, orElse(null)
        // desembrulha a caixa: devolve o produto que está dentro, ou null se ela estiver vazia.
        Produto produto = repository.findById(id).orElse(null);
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
        if (produto.getPreco() == null || produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio e deve ser maior ou igual a zero");
        }
        // NOVO no módulo 04: save insere quando o id é null e ATUALIZA quando o id já existe.
        // Se o cliente mandasse "id": 1 no JSON, o POST sobrescreveria o Teclado.
        // Cadastro sempre cria um produto novo, então o id que veio do cliente é descartado.
        produto.setId(null);
        return ResponseEntity.ok(repository.save(produto));   // INSERT; devolve o produto com o id do banco
    }
}
