# Exercício 01 — PUT ou PATCH? (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | PUT, PATCH, DELETE, POST, idempotência, id da URL |

## Objetivo

Decidir o verbo certo para cada pedido de alteração e prever o que acontece com os campos que não vieram no corpo. Sem código: só raciocínio sobre a API.

## A API

Uma API de alunos, escrita como o exemplo do módulo:

- `Aluno`: `id` (Long, `READ_ONLY`), `nome` (String, obrigatório), `email` (String, obrigatório), `telefone` (String, opcional), `turma` (String, opcional).
- `PUT /alunos/{id}` substitui nome, email, telefone e turma; exige nome e email.
- `PATCH /alunos/{id}` altera só os campos que vierem não nulos.

Estado inicial do aluno 5:

```json
{ "email": "ana@escola.com", "id": 5, "nome": "Ana Souza", "telefone": "11 99999-0000", "turma": "2A" }
```

## Parte 1: escolha o verbo

Para cada pedido, preencha o verbo, a rota e o menor corpo possível (ou "sem corpo").

| # | Pedido | Verbo | Rota | Corpo |
| --- | --- | --- | --- | --- |
| 1 | O aluno 3 trocou de telefone | | | |
| 2 | A secretaria reenvia o cadastro completo e corrigido do aluno 5, com todos os campos | | | |
| 3 | O aluno 8 foi desligado e o registro deve sumir | | | |
| 4 | Matricular um aluno novo | | | |
| 5 | O aluno 7 mudou para a turma 3B | | | |
| 6 | O aluno 4 não tem mais telefone: o campo deve ficar vazio | | | |

## Parte 2: preveja o estado

Partindo sempre do estado inicial do aluno 5, escreva como ele fica (ou qual status volta) depois de cada requisição.

| # | Requisição | Status | Estado do aluno 5 depois |
| --- | --- | --- | --- |
| A | `PATCH /alunos/5` com `{"turma": "3A"}` | | |
| B | `PUT /alunos/5` com `{"nome": "Ana Souza", "email": "ana@escola.com", "turma": "3A"}` | | |
| C | `PUT /alunos/5` com `{"turma": "3A"}` | | |
| D | `PATCH /alunos/5` com `{}` | | |
| E | `PUT /alunos/5` com `{"id": 6, "nome": "Ana S.", "email": "ana@escola.com"}` | | |

## Perguntas

**a)** No pedido 6 da Parte 1, por que o PATCH desta API não resolve? Qual verbo resolve?

**b)** Qual dos pedidos da Parte 1 não é idempotente? Explique com o que acontece se ele for repetido.

**c)** Um app manda `DELETE /alunos/8`, a conexão cai antes da resposta e ele manda de novo. A segunda resposta é `404`. O app deve mostrar "erro ao remover"? Justifique usando idempotência.

**d)** Um colega criou `PATCH /alunos/{id}/faltas` com o corpo `{"acrescentar": 1}`. Essa rota é idempotente? O que acontece se o usuário clicar duas vezes no botão?

## Critérios de aceitação

- [ ] Os 6 pedidos da Parte 1 com verbo, rota e corpo
- [ ] As 5 linhas da Parte 2 com status e estado final
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Para cada PUT, pergunte "o que acontece com o campo que não veio?". Para cada requisição, pergunte "e se ela chegar duas vezes?".
