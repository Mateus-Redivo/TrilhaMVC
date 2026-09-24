# Respostas — Exercício 01 do módulo 08

## Parte 1

| # | Expressão | Resultado |
| --- | --- | --- |
| 1 | `cheia.isPresent()` | `true` |
| 2 | `vazia.isPresent()` | `false` |
| 3 | `cheia.orElse("nenhum")` | `"Teclado"` |
| 4 | `vazia.orElse("nenhum")` | `"nenhum"` |
| 5 | `cheia.get()` | `"Teclado"` |
| 6 | `vazia.get()` | lança `NoSuchElementException` (`No value present`) |
| 7 | `cheia.map(nome -> nome.length()).orElse(0)` | `7` |
| 8 | `vazia.map(nome -> nome.length()).orElse(0)` | `0` (a lambda nem roda) |
| 9 | `cheia.map(nome -> nome.toUpperCase()).orElse("?")` | `"TECLADO"` |
| 10 | `vazia.map(nome -> nome.toUpperCase())` | uma caixa vazia (`Optional.empty`), sem exceção |

A linha 10 é a que mais confunde: o `map` não abre a caixa, então não tem nada para quebrar. Ele devolve outra caixa, vazia também.

## Parte 2

**Trecho A**

```java
// isPresent/get
Optional<Aluno> resultado = repository.findById(id);
if (resultado.isPresent()) {
    return ResponseEntity.ok(resultado.get());
}
return ResponseEntity.notFound().build();

// map/orElse
return repository.findById(id)
        .map(aluno -> ResponseEntity.ok(aluno))
        .orElse(ResponseEntity.notFound().build());
```

**Trecho B**

```java
// isPresent/get
Optional<Livro> resultado = repository.findById(id);
if (resultado.isPresent()) {
    return resultado.get().getTitulo();
}
return "Livro nao encontrado";

// map/orElse
return repository.findById(id)
        .map(livro -> livro.getTitulo())
        .orElse("Livro nao encontrado");
```

**Trecho C**

```java
// isPresent/get
Optional<Produto> resultado = repository.findById(id);
if (resultado.isPresent()) {
    return resultado.get().getPreco() * 0.9;
}
return 0.0;

// map/orElse
return repository.findById(id)
        .map(produto -> produto.getPreco() * 0.9)
        .orElse(0.0);
```

## Parte 3

| Trecho | Problema | Quando aparece | Correção |
| --- | --- | --- | --- |
| D | Guarda a caixa (`Optional<Produto>`) numa variável `Produto` | Compilação: `incompatible types: Optional<Produto> cannot be converted to Produto` | `repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build())` |
| E | `get()` sem conferir se a caixa tem algo | Quando a requisição chega com um id inexistente: `NoSuchElementException` e resposta `500` | Conferir com `isPresent()` antes, ou trocar por `map`/`orElse` |
| F | Falta o `.build()` depois de `notFound()` | Compilação: `HeadersBuilder<capture#1 of ?> cannot be converted to ResponseEntity<Produto>` | `.orElse(ResponseEntity.notFound().build())` |

## Perguntas

**a)** `return repository.findById(id).map(Livro::getTitulo).orElse("Livro nao encontrado");`

**b)** Porque o problema do `null` era usar o valor sem checar se ele existe, e o `get()` sem `isPresent()` faz exatamente isso. Muda só o nome da exceção: em vez de `NullPointerException`, `NoSuchElementException`. Nos dois casos, a API responde `500`.

**c)** A coleção `/alunos` existe; ela só está vazia, e "nenhum aluno" é uma resposta válida para "quais alunos existem?". O `404` diz ao cliente que o endereço está errado, e ele vai mostrar uma mensagem de erro em vez de "nenhum aluno cadastrado". O certo é `200` com `[]`.
