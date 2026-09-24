# Exercício 01 — Tabela de rotas (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 30 min | verbo + caminho, convenções REST, `@PathVariable`, hierarquia de recursos |

## Objetivo

Desenhar as rotas de uma API antes de escrever qualquer código. É o que um bom time faz na primeira reunião de um projeto: combinar os endpoints no papel, porque trocar uma rota depois que o aplicativo do cliente já usa ela custa caro.

## As operações

Uma escola de cinema quer uma API com três recursos: **filmes**, **alunos** e **pedidos** (de ingressos). Para cada operação descrita em português, preencha o verbo, o caminho e o nome do método do Controller. Use as convenções do módulo: plural, sem verbo no caminho, minúsculas, hierarquia para "pertence a", e os nomes de método da trilha (`listar`, `buscar`, `cadastrar`, `atualizar`, `alterar`, `remover`, `contar`...).

| # | Operação | Verbo | Caminho | Método |
| --- | --- | --- | --- | --- |
| 1 | Listar todos os filmes | | | |
| 2 | Ver os detalhes do filme 7 | | | |
| 3 | Cadastrar um filme novo | | | |
| 4 | Trocar todos os dados do filme 7 | | | |
| 5 | Corrigir só o ano de lançamento do filme 7 | | | |
| 6 | Tirar o filme 7 do catálogo | | | |
| 7 | Saber quantos filmes existem | | | |
| 8 | Ver os dados do aluno 15 | | | |
| 9 | Matricular um aluno novo | | | |
| 10 | Ver a nota do aluno 15 no 3º bimestre | | | |
| 11 | Listar os itens do pedido 40 | | | |
| 12 | Ver o item 2 do pedido 40 | | | |
| 13 | Adicionar um item ao pedido 40 | | | |
| 14 | Remover o item 2 do pedido 40 | | | |
| 15 | Cancelar o pedido 40 (ele continua existindo, com a situação "cancelado") | | | |

## Perguntas

**a)** Quais operações da tabela usam exatamente o mesmo caminho? O que faz o Spring chamar métodos diferentes para elas?

**b)** As operações 2 e 7 são as duas `GET` e começam com `/filmes/`. Por que o Spring não confunde uma com a outra?

**c)** Escreva só o cabeçalho do método da operação 12: a anotação e a linha da assinatura, com os dois `@PathVariable`. Considere que a classe tem `@RequestMapping("/pedidos")`.

**d)** Na operação 15, por que `DELETE /pedidos/40` não serve? E por que `POST /pedidos/40/cancelar` fere uma das convenções?

## Critérios de aceitação

- [ ] As 15 linhas da tabela preenchidas, com verbo, caminho e método
- [ ] Nenhum caminho com verbo, letra maiúscula, acento ou recurso no singular
- [ ] As operações 10, 12 e 14 usam dois valores no caminho, em hierarquia
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Para cada linha, pergunte primeiro "com o quê?" (isso vira o caminho) e só depois "o que fazer?" (isso vira o verbo). Se o verbo português da operação apareceu no caminho, volte uma casa.
