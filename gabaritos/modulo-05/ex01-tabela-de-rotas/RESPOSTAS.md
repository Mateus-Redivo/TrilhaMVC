# Respostas — Exercício 01 do módulo 05

| # | Operação | Verbo | Caminho | Método |
| --- | --- | --- | --- | --- |
| 1 | Listar todos os filmes | `GET` | `/filmes` | `listar()` |
| 2 | Ver o filme 7 | `GET` | `/filmes/7` | `buscar(id)` |
| 3 | Cadastrar um filme | `POST` | `/filmes` | `cadastrar(filme)` |
| 4 | Trocar todos os dados do filme 7 | `PUT` | `/filmes/7` | `atualizar(id, filme)` |
| 5 | Corrigir só o ano do filme 7 | `PATCH` | `/filmes/7` | `alterar(id, dados)` |
| 6 | Tirar o filme 7 do catálogo | `DELETE` | `/filmes/7` | `remover(id)` |
| 7 | Quantos filmes existem | `GET` | `/filmes/quantidade` | `contar()` |
| 8 | Ver o aluno 15 | `GET` | `/alunos/15` | `buscar(id)` |
| 9 | Matricular um aluno | `POST` | `/alunos` | `cadastrar(aluno)` |
| 10 | Nota do aluno 15 no 3º bimestre | `GET` | `/alunos/15/notas/3` | `buscarNota(id, bimestre)` |
| 11 | Itens do pedido 40 | `GET` | `/pedidos/40/itens` | `listarItens(pedidoId)` |
| 12 | Item 2 do pedido 40 | `GET` | `/pedidos/40/itens/2` | `buscarItem(pedidoId, itemId)` |
| 13 | Adicionar item ao pedido 40 | `POST` | `/pedidos/40/itens` | `adicionarItem(pedidoId, item)` |
| 14 | Remover o item 2 do pedido 40 | `DELETE` | `/pedidos/40/itens/2` | `removerItem(pedidoId, itemId)` |
| 15 | Cancelar o pedido 40 | `PATCH` | `/pedidos/40` | `alterar(id, dados)` com `{"situacao": "CANCELADO"}` no corpo |

Os nomes dos métodos podem variar; o que não pode variar é o caminho sem verbo, no plural, e o verbo HTTP dizendo a ação. Na linha 7, `/filmes/total` ou `/filmes/contagem` também servem.

**a)** `/filmes/7` aparece nas operações 2, 4, 5 e 6; `/filmes` nas operações 1 e 3; `/pedidos/40/itens` nas 11 e 13; `/pedidos/40/itens/2` nas 12 e 14. O Spring escolhe o método pela combinação verbo + caminho, então o verbo é o que separa uma da outra.

**b)** Porque caminho fixo ganha de caminho com variável. `/filmes/quantidade` é mais específico que `/filmes/{id}`, então o Spring sempre escolhe o primeiro quando o texto é exatamente `quantidade`, qualquer que seja a ordem dos métodos na classe.

**c)**

```java
@GetMapping("/{pedidoId}/itens/{itemId}")
public ResponseEntity<Item> buscarItem(@PathVariable Long pedidoId, @PathVariable Long itemId) {
```

**d)** `DELETE` significa "este recurso deixa de existir", mas o pedido cancelado continua existindo (a loja precisa dele para o histórico e para devolver o dinheiro). O que muda é um dado dele, a situação, e alterar parte de um recurso é `PATCH`. Já `POST /pedidos/40/cancelar` coloca um verbo no caminho: a ação deveria estar no verbo HTTP, não na URL. Algumas APIs reais usam essa forma por praticidade, mas ela foge da convenção que a trilha segue.
