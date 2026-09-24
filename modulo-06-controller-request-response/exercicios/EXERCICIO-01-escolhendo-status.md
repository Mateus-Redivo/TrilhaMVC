# Exercício 01 — Escolhendo status (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 30 min | códigos de status, `ResponseEntity`, erros gerados pelo Spring |

## Objetivo

Treinar a decisão que todo método de Controller precisa tomar: qual status devolver. Sem código, só a tabela de decisão do módulo e o seu raciocínio.

## As situações

Uma API de biblioteca tem as rotas `GET /livros`, `GET /livros/{id}`, `POST /livros` e `DELETE /livros/{id}`, e nenhuma outra. O `Livro` tem `titulo` (obrigatório) e `paginas` (`Integer`). Para cada situação, diga o status e, quando for você quem escreve a resposta, o atalho do `ResponseEntity`. Quando quem responde é o próprio Spring, escreva "Spring" na última coluna.

| # | Situação | Status | Atalho (ou "Spring") |
| --- | --- | --- | --- |
| 1 | `GET /livros/3`, e o livro 3 existe | | |
| 2 | `GET /livros/30`, e o livro 30 não existe | | |
| 3 | `POST /livros` com um livro válido | | |
| 4 | `POST /livros` com o título vazio | | |
| 5 | `DELETE /livros/3`, e o livro 3 existe | | |
| 6 | O mesmo `DELETE /livros/3`, logo em seguida | | |
| 7 | `GET /livros`, e a biblioteca ainda não tem nenhum livro | | |
| 8 | `POST /livros` com um JSON válido, mas sem o cabeçalho `Content-Type` | | |
| 9 | `DELETE /livros`, sem id | | |
| 10 | `GET /livros/abc` | | |
| 11 | `POST /livros` com `"paginas": "muitas"` | | |
| 12 | `GET /livros/3`, mas o banco de dados está fora do ar | | |

## Perguntas

**a)** Nas situações marcadas com "Spring", o seu método chega a ser chamado? O que isso diz sobre onde procurar a explicação do erro?

**b)** Na situação 7, por que a resposta não é `404`?

**c)** Na situação 5, um colega respondeu `200` com o texto `"Livro removido"`. Está errado? Compare com a sua resposta.

**d)** Na situação 2, outro colega respondeu `200` com o corpo `{"erro": "livro nao encontrado"}`. Qual é o problema para um aplicativo que usa a API?

## Critérios de aceitação

- [ ] As 12 linhas preenchidas com status e atalho (ou "Spring")
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Siga a ordem do diagrama do módulo: primeiro "o Spring conseguiu entregar a requisição a um método?", depois "os dados são válidos?", depois "o recurso existe?" e, por último, "o que a operação fez?".
