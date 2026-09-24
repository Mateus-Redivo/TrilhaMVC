# Exercício 01 — Optional no papel (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | `Optional`, `isPresent`, `get`, `orElse`, `map`, lambda |

## Objetivo

Treinar o raciocínio da "caixa que pode estar vazia" sem computador, antes de usá-la numa API. Você vai prever resultados, reescrever trechos que usam `null` e achar erros.

## Antes de começar

Dois jeitos de criar uma caixa, só para o treino (nas APIs da trilha quem cria a caixa é o `findById`):

```java
Optional<String> cheia = Optional.of("Teclado");   // caixa com o texto "Teclado"
Optional<String> vazia = Optional.empty();         // caixa vazia
```

## Parte 1: preveja o resultado

Escreva o que cada expressão devolve. Se ela lançar exceção, escreva qual.

| # | Expressão | Resultado |
| --- | --- | --- |
| 1 | `cheia.isPresent()` | |
| 2 | `vazia.isPresent()` | |
| 3 | `cheia.orElse("nenhum")` | |
| 4 | `vazia.orElse("nenhum")` | |
| 5 | `cheia.get()` | |
| 6 | `vazia.get()` | |
| 7 | `cheia.map(nome -> nome.length()).orElse(0)` | |
| 8 | `vazia.map(nome -> nome.length()).orElse(0)` | |
| 9 | `cheia.map(nome -> nome.toUpperCase()).orElse("?")` | |
| 10 | `vazia.map(nome -> nome.toUpperCase())` (sem `orElse`) | |

## Parte 2: reescreva sem `null`

Cada trecho abaixo usa `orElse(null)` e um `if`. Reescreva cada um **duas vezes**: primeiro com `isPresent()`/`get()`, depois com `map`/`orElse` (sem `if`).

**Trecho A**

```java
Aluno aluno = repository.findById(id).orElse(null);
if (aluno == null) {
    return ResponseEntity.notFound().build();
}
return ResponseEntity.ok(aluno);
```

**Trecho B**

```java
Livro livro = repository.findById(id).orElse(null);
if (livro == null) {
    return "Livro nao encontrado";
}
return livro.getTitulo();
```

**Trecho C**

```java
Produto produto = repository.findById(id).orElse(null);
if (produto == null) {
    return 0.0;
}
return produto.getPreco() * 0.9;
```

## Parte 3: ache o erro

Cada trecho tem um problema. Diga qual é, se ele aparece **na compilação** ou **quando a requisição chega**, e corrija.

**Trecho D**

```java
Produto produto = repository.findById(id);
return ResponseEntity.ok(produto);
```

**Trecho E**

```java
Optional<Produto> resultado = repository.findById(id);
return ResponseEntity.ok(resultado.get());
```

**Trecho F**

```java
return repository.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound());
```

## Perguntas

**a)** No trecho B, escreva a versão com `map` usando uma referência de método no lugar da lambda.

**b)** Por que se diz que o `get()` sem `isPresent()` "volta ao problema do `null`"?

**c)** Um colega propôs que `GET /alunos` responda `404` quando não houver alunos. Explique por que isso é um erro, em até três frases.

## Critérios de aceitação

- [ ] As 10 linhas da Parte 1 preenchidas
- [ ] Os trechos A, B e C reescritos nas duas versões
- [ ] Os trechos D, E e F com problema, momento (compilação ou requisição) e correção
- [ ] (a), (b) e (c) respondidas com suas palavras

## Dica

Para cada `map`, pergunte primeiro "a caixa tem algo?". Se não tiver, a lambda nem roda, e a resposta vem do `orElse`.
