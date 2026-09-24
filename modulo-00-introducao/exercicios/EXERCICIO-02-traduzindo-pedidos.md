# Exercício 02 — Traduzindo pedidos (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 30 min | verbos HTTP, rotas, corpo da requisição, status, leitura de JSON |

## Objetivo

Treinar a "tradução" de um pedido em português para a língua de uma API: o verbo, a rota, se vai corpo e que status volta. É o que você vai fazer em todo módulo a partir do 05, agora sem código.

## O sistema

A biblioteca de uma escola tem uma API de livros. O endereço de todos os livros é `/livros`, e cada livro tem um número (o id): o livro 7 fica em `/livros/7`. Um livro tem `titulo`, `autor` e `ano`.

## Parte 1: do pedido para a requisição

Preencha a tabela. Na coluna "Corpo", escreva **sim** ou **não**. Na coluna "Se der errado", dê um status provável de erro e o motivo.

| # | Pedido em português | Verbo | Rota | Corpo? | Status se der certo | Se der errado |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Quero ver todos os livros | | | | | |
| 2 | Quero ver o livro 7 | | | | | |
| 3 | Cadastre este livro novo | | | | | |
| 4 | O livro 7 está com o ano errado, corrija só o ano | | | | | |
| 5 | Troque todos os dados do livro 7 por estes | | | | | |
| 6 | O livro 7 foi doado, tire do sistema | | | | | |
| 7 | Quero ver o livro 500 (a biblioteca tem 40 livros) | | | | | |
| 8 | Cadastre um livro sem título | | | | | |

## Parte 2: lendo uma resposta

A API respondeu isto a um pedido:

```text
200 OK

[
  { "ano": 1899, "autor": "Machado de Assis", "id": 1, "titulo": "Dom Casmurro" },
  { "ano": 1943, "autor": "Antoine de Saint-Exupery", "id": 2, "titulo": "O Pequeno Principe" }
]
```

**a)** Qual pedido da Parte 1 provavelmente gerou essa resposta?

**b)** Quantos livros vieram? Como você sabe, olhando só os símbolos do JSON?

**c)** Qual é o título do livro de id 2?

**d)** Se a biblioteca não tivesse nenhum livro, qual seria o status e o corpo dessa mesma resposta?

## Parte 3: encontre o erro

Um colega desenhou estas rotas. Para cada uma, diga o que está errado e escreva a versão certa.

| Rota do colega | O que está errado | Versão certa |
| --- | --- | --- |
| `GET /buscarLivros` | | |
| `GET /livros/apagar/7` | | |
| `POST /livros/7` para cadastrar um livro novo | | |

## Critérios de aceitação

- [ ] As 8 linhas da Parte 1 preenchidas
- [ ] (a) a (d) da Parte 2 respondidas
- [ ] As 3 rotas da Parte 3 corrigidas, com o motivo

## Dica

Lembre da agenda de contatos do celular: olhar, criar, reescrever tudo, corrigir um campo, apagar. E lembre que o verbo diz **o que** fazer e a rota diz **com quem**: se a rota tem um verbo no nome, alguma coisa está fora do lugar.
