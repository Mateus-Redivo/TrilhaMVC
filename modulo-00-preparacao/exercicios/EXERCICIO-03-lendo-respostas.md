# Exercício 03 — Lendo respostas (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 30 min | código de status, corpo da resposta, cliente × servidor |

## Objetivo

Interpretar respostas HTTP sem ver o código da API. É o que você vai fazer o tempo todo quando consumir uma API de outra pessoa.

## As respostas

Uma API de biblioteca, que você não conhece por dentro, respondeu:

| # | Requisição | Resposta |
| --- | --- | --- |
| 1 | `GET /livros` | `200 OK` com uma lista de 3 livros em JSON |
| 2 | `GET /livros/99` | `404 Not Found` |
| 3 | `POST /livros` com um livro em JSON | `201 Created` com o livro e um `"id": 4` |
| 4 | `POST /livros` com o corpo vazio | `400 Bad Request` |
| 5 | `DELETE /livros/4` | `204 No Content`, sem corpo |
| 6 | `GET /livros/4` | `404 Not Found` |
| 7 | `GET /livros` | `500 Internal Server Error` |

Use a tabela de códigos de status do [GLOSSARIO](../../GLOSSARIO.md).

## Perguntas

**a)** Para cada resposta, diga se o problema (quando há) foi **do cliente** ou **da API**.

**b)** Por que a resposta 3 trouxe um `id` que o cliente não mandou?

**c)** Explique por que a resposta 6 é um `404`, se o livro 4 existia na resposta 3.

**d)** A requisição 7 é idêntica à 1 e deu erro. Liste duas causas possíveis. Quem precisa agir: quem fez a requisição ou quem mantém a API?

**e)** Na resposta 5, "sem corpo" é um problema? Por quê?

## Critérios de aceitação

- [ ] As 7 respostas classificadas em (a)
- [ ] (b) a (e) respondidas com suas palavras, sem copiar o glossário

## Dica

Comece pelo primeiro dígito do status: `2` deu certo, `4` o cliente precisa mudar algo no pedido, `5` o problema foi do servidor. Só depois leia o corpo, procurando o que ele acrescenta ao que o status já disse.
