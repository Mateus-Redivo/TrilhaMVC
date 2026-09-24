# Respostas — Exercício 02 da introdução

## Parte 1

| # | Verbo | Rota | Corpo? | Se der certo | Se der errado |
| --- | --- | --- | --- | --- | --- |
| 1 | `GET` | `/livros` | não | `200` (com a lista, mesmo vazia) | Raro; um `500` se o servidor falhar |
| 2 | `GET` | `/livros/7` | não | `200` | `404` se o livro 7 não existe |
| 3 | `POST` | `/livros` | sim, o livro novo | `201` | `400` se faltar algum dado |
| 4 | `PATCH` | `/livros/7` | sim, só o ano | `200` | `404` se o livro não existe; `400` se o ano for inválido |
| 5 | `PUT` | `/livros/7` | sim, o livro inteiro | `200` | `404` ou `400`, pelos mesmos motivos |
| 6 | `DELETE` | `/livros/7` | não | `204` | `404` se o livro não existe |
| 7 | `GET` | `/livros/500` | não | (não dá certo) | `404`: o livro não existe |
| 8 | `POST` | `/livros` | sim | (não dá certo) | `400`: falta o título |

Os pedidos 4 e 5 são os que mais confundem: "corrija só o ano" é `PATCH` (altera uma parte); "troque todos os dados" é `PUT` (substitui tudo). O módulo 09 aprofunda essa diferença.

## Parte 2

**a)** O pedido 1: `GET /livros`, a lista de todos os livros.

**b)** Dois. Os colchetes `[ ]` marcam uma lista, e cada par de chaves `{ }` dentro dela é um livro.

**c)** "O Pequeno Principe".

**d)** `200`, com uma lista vazia: `[]`. Não ter livros não é um erro; é uma resposta válida para "quero ver todos os livros".

## Parte 3

| Rota do colega | O que está errado | Versão certa |
| --- | --- | --- |
| `GET /buscarLivros` | Tem verbo no caminho ("buscar"); quem diz a ação é o verbo HTTP | `GET /livros` |
| `GET /livros/apagar/7` | Usa `GET` para apagar e põe a ação no caminho. Um `GET` nunca deve mudar dados | `DELETE /livros/7` |
| `POST /livros/7` para cadastrar | O id é escolhido pelo sistema, não por quem cadastra; o cadastro vai na coleção | `POST /livros`, e a API responde `201` dizendo o id novo |
