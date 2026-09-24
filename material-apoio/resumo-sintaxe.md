# Resumo de sintaxe — cola rápida de MVC com Spring Boot

Consulta rápida das anotações e da sintaxe usadas nos módulos, na ordem em que aparecem. Para os conceitos, veja o [GLOSSARIO](../GLOSSARIO.md); aqui é só o "como se escreve".

> Resumo em construção: cada bloco entra junto com o módulo correspondente.

## Controller mínimo (módulo 01)

```java
package com.trilhamvc.produtos.controller;

@RestController                      // esta classe responde requisições HTTP
@RequestMapping("/produtos")         // prefixo de todas as rotas da classe
public class ProdutoController {

    @GetMapping                      // GET /produtos
    public List<Produto> listar() {
        return repository.listarTodos();
    }

    @PostMapping                     // POST /produtos
    public Produto cadastrar(@RequestBody Produto produto) {   // JSON do corpo vira objeto
        return repository.salvar(produto);
    }
}
```

## Injeção pelo construtor (módulo 01)

```java
private final ProdutoRepository repository;

public ProdutoController(ProdutoRepository repository) {   // o Spring entrega o objeto pronto
    this.repository = repository;
}
```
