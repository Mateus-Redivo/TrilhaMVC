# Respostas — Exercício 02 do módulo 01

## Parte 1

| # | Trecho | Papel | Foi para |
| --- | --- | --- | --- |
| 1 | a lista `produtos` | M | `ProdutoRepository` |
| 2 | `@GetMapping("/produtos/{id}")` | C | `ProdutoController` |
| 3 | `produto.put("preco", ...)` | M | `Produto` (atributo `preco` + `setPreco`) |
| 4 | `r.put("precoPix", ...)` | M e V (veja a Parte 2) | `Produto` (`getPrecoPix`) |
| 5 | `ResponseEntity.notFound()` | C | `ProdutoController` |
| 6 | `produto.put("id", proximoId++)` | M | `ProdutoRepository` (`salvar`) |
| 7 | `if ((long) p.get("id") == id)` | M | `ProdutoRepository` (`buscarPorId`) |
| 8 | `badRequest().body(...)` | C | `ProdutoController` |

Os trechos 3, 6 e 7 às vezes são classificados como Controller porque estão dentro de um método com `@PostMapping`. O critério não é onde o trecho está, e sim o que ele faz: guardar e procurar dados é Model.

## Parte 2

**a)** Ele faz duas coisas ao mesmo tempo: calcula um valor que pertence ao produto (regra de negócio) e decide que esse valor aparece na resposta (formato).

**b)** É Model porque "o preço no Pix é 90% do preço" é um fato sobre o produto, que vale em qualquer lugar do sistema. É View porque ele só aparece no JSON por existir um getter: o Spring transforma todo `getAlgo()` em um campo `"algo"`. O módulo 07 mostra como separar o que o objeto sabe do que a resposta mostra.
