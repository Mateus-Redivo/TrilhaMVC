# Exercício 02 — Classificando linhas (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 40 min | Model, View, Controller, responsabilidade |

## Objetivo

Reconhecer os três papéis do MVC escondidos dentro de uma classe que faz tudo. É exatamente o que você fará no exercício 03, só que sem mexer no código ainda.

## Parte 1: classifique os trechos

Todos os trechos são do [LojaController da versão tudo junto](../exemplo/versao-tudo-junto/src/main/java/com/trilhamvc/loja/LojaController.java). Para cada um, marque o papel que ele exerce e para qual classe da versão MVC ele "se mudou".

| # | Trecho | Papel (M / V / C) | Foi para |
| --- | --- | --- | --- |
| 1 | `private final List<Map<String, Object>> produtos = new ArrayList<>();` | | |
| 2 | `@GetMapping("/produtos/{id}")` | | |
| 3 | `produto.put("preco", ((Number) preco).doubleValue());` | | |
| 4 | `r.put("precoPix", (double) p.get("preco") * 0.9);` | | |
| 5 | `return ResponseEntity.notFound().build();` | | |
| 6 | `produto.put("id", proximoId++);` | | |
| 7 | `if ((long) p.get("id") == id)` | | |
| 8 | `return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");` | | |

## Parte 2: o caso difícil

O trecho 4 calcula o preço do Pix e também decide o que aparece na resposta.

**a)** Por que ele é difícil de classificar?

**b)** Na versão MVC, ele virou `getPrecoPix()` dentro de `Produto`. Em que sentido isso é Model, e em que sentido ainda é View?

## Critérios de aceitação

- [ ] As 8 linhas da tabela preenchidas
- [ ] Parte 2 respondida em até cinco frases

## Dica

Para cada trecho, pergunte: ele é sobre **o que** um produto é e onde ele fica guardado (Model), sobre **como** o produto aparece na resposta (View) ou sobre **atender** a requisição (Controller)?
