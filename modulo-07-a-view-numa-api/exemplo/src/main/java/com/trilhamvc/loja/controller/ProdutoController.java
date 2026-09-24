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
// Igual ao do módulo 06: o assunto do módulo 07 está no Produto. O Controller devolve
// o objeto, e quem decide o que aparece no JSON são as anotações da entidade.
//
//   GET    /produtos        -> 200 com a lista
//   GET    /produtos/{id}   -> 200 com o produto | 404 sem corpo
//   POST   /produtos        -> 201 com o produto e o cabeçalho Location | 400 com a mensagem de erro
//   DELETE /produtos/{id}   -> 204 sem corpo | 404 sem corpo
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    // Devolver o objeto direto é o mesmo que ResponseEntity.ok(objeto): status 200
    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        // findById devolve um Optional, apresentado de verdade no módulo 08.
        // orElse(null) desembrulha: o produto ou null.
        Produto produto = repository.findById(id).orElse(null);
        if (produto == null) {
            return ResponseEntity.notFound().build();   // 404, sem corpo
        }
        return ResponseEntity.ok(produto);              // 200, com o produto no corpo
    }

    // @RequestBody: o JSON do corpo da requisição vira um objeto Produto.
    // ResponseEntity<?>: o "?" diz que o corpo pode ser de qualquer tipo.
    // Aqui ele é um texto (no erro) ou um Produto (no sucesso).
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");   // 400
        }
        if (produto.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        // Sem produto.setId(null): o id é READ_ONLY no Produto, então um "id" no JSON
        // nem chega a ser lido, e o save sempre insere um produto novo.
        Produto salvo = repository.save(produto);
        // 201 Created + cabeçalho Location com o endereço do produto novo.
        // URI é a classe do Java que representa um endereço; URI.create transforma o texto nela.
        URI endereco = URI.create("/produtos/" + salvo.getId());
        return ResponseEntity.created(endereco).body(salvo);
    }

    // DELETE: 204 quando apaga, 404 quando não existe.
    // ResponseEntity<Void>: Void (com V maiúsculo) quer dizer "esta resposta nunca tem corpo".
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();   // 404: não dá para apagar o que não existe
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();      // 204: deu certo, e não há nada para mostrar
    }
}
