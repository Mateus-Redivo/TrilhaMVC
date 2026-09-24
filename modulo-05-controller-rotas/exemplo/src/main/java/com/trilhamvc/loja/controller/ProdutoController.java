package com.trilhamvc.loja.controller;

import java.util.List;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.loja.model.Produto;
import com.trilhamvc.loja.repository.ProdutoRepository;

// CONTROLLER: recebe a requisição, aciona o Model e devolve a resposta.
// Neste módulo, o foco é o ROTEAMENTO: qual verbo + qual caminho chama qual método.
//
// Mapa completo do recurso "produtos":
//   GET    /produtos                        -> listar()
//   GET    /produtos/quantidade             -> contar()
//   GET    /produtos/{id}                   -> buscar(id)
//   GET    /produtos/{id}/parcelas/{qtd}    -> calcularParcelas(id, qtd)
//   POST   /produtos                        -> cadastrar(produto)
//   PUT    /produtos/{id}                   -> atualizar(id)    (provisório)
//   PATCH  /produtos/{id}                   -> alterar(id)      (provisório)
//   DELETE /produtos/{id}                   -> remover(id)      (provisório)
@RestController                // as respostas dos métodos viram o corpo da resposta HTTP
@RequestMapping("/produtos")   // prefixo de TODAS as rotas desta classe
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    // GET /produtos  (a anotação sem caminho usa só o prefixo da classe)
    @GetMapping
    public List<Produto> listar() {
        return repository.findAll();
    }

    // GET /produtos/quantidade
    // Caminho fixo ganha de caminho com variável: "quantidade" nunca cai no /{id} abaixo.
    @GetMapping("/quantidade")
    public long contar() {
        return repository.count();
    }

    // GET /produtos/2  ->  id = 2
    // O nome entre chaves, {id}, precisa bater com o nome do parâmetro Java.
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable Long id) {
        // findById devolve um Optional, apresentado de verdade no módulo 08.
        // orElse(null) desembrulha: o produto ou null.
        Produto produto = repository.findById(id).orElse(null);
        if (produto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(produto);
    }

    // NOVO no módulo 05: dois @PathVariable na mesma rota.
    // GET /produtos/1/parcelas/3  ->  id = 1 (Long), quantidade = 3 (int)
    // O Spring converte o texto da URL para o tipo de cada parâmetro.
    @GetMapping("/{id}/parcelas/{quantidade}")
    public ResponseEntity<String> calcularParcelas(@PathVariable Long id, @PathVariable int quantidade) {
        Produto produto = repository.findById(id).orElse(null);
        if (produto == null) {
            return ResponseEntity.notFound().build();
        }
        if (quantidade < 1) {
            return ResponseEntity.badRequest().body("Erro: a quantidade de parcelas deve ser pelo menos 1");
        }
        double valorDaParcela = produto.getPreco() / quantidade;
        // String.format monta um texto a partir de um modelo: %d recebe um número inteiro
        // e %.2f um número com duas casas decimais. Locale.of("pt", "BR") escolhe o padrão
        // brasileiro de números: vírgula antes dos centavos (50,00, e não 50.00).
        String texto = String.format(Locale.of("pt", "BR"), "%dx de R$ %.2f", quantidade, valorDaParcela);
        return ResponseEntity.ok(texto);
    }

    // POST /produtos
    // Ainda responde 200. O status certo para "criei algo" (201) é assunto do módulo 06.
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        // A validação ainda mora aqui. No módulo 11 ela ganha um lugar melhor.
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (produto.getPreco() == null) {
            return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
        }
        if (produto.getPreco() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
        }
        // Cadastro sempre cria um produto novo: um "id" vindo no JSON é descartado (módulo 04)
        produto.setId(null);
        return ResponseEntity.ok(repository.save(produto));
    }

    // NOVO no módulo 05: as rotas abaixo só provam que o Spring escolheu o método certo.
    // Mesmo caminho (/produtos/{id}), verbos diferentes, métodos diferentes.
    // Ler o corpo da requisição é do módulo 06; fazer a alteração de verdade é do módulo 09.

    // PUT /produtos/3
    @PutMapping("/{id}")
    public String atualizar(@PathVariable Long id) {
        return "PUT recebido para o produto " + id + " (implementado no modulo 09)";
    }

    // PATCH /produtos/3
    @PatchMapping("/{id}")
    public String alterar(@PathVariable Long id) {
        return "PATCH recebido para o produto " + id + " (implementado no modulo 09)";
    }

    // DELETE /produtos/3
    @DeleteMapping("/{id}")
    public String remover(@PathVariable Long id) {
        return "DELETE recebido para o produto " + id + " (implementado no modulo 06)";
    }
}
