# Respostas — Exercício 01 do módulo 09

## Parte 1

| # | Pedido | Verbo | Rota | Corpo |
| --- | --- | --- | --- | --- |
| 1 | Telefone novo do aluno 3 | PATCH | `/alunos/3` | `{"telefone": "11 98888-1111"}` |
| 2 | Cadastro completo do aluno 5 | PUT | `/alunos/5` | todos os campos: `nome`, `email`, `telefone`, `turma` |
| 3 | Desligar o aluno 8 | DELETE | `/alunos/8` | sem corpo |
| 4 | Aluno novo | POST | `/alunos` | pelo menos `nome` e `email` (sem `id`) |
| 5 | Aluno 7 para a 3B | PATCH | `/alunos/7` | `{"turma": "3B"}` |
| 6 | Aluno 4 sem telefone | PUT | `/alunos/4` | todos os campos do aluno 4, **sem** `telefone` (ou com `"telefone": null`) |

O pedido 2 também funcionaria com PATCH mandando tudo, mas quando a intenção é "o aluno agora é exatamente isto", o verbo que diz isso é o PUT.

## Parte 2

| # | Requisição | Status | Estado do aluno 5 depois |
| --- | --- | --- | --- |
| A | PATCH `{"turma": "3A"}` | 200 | igual ao inicial, com `turma` `3A` |
| B | PUT sem `telefone` | 200 | `nome` e `email` iguais, `turma` `3A`, **`telefone` `null`** |
| C | PUT só com `turma` | 400 | inalterado: o PUT exige nome e email |
| D | PATCH `{}` | 200 | inalterado |
| E | PUT com `"id": 6` | 200 | o aluno **5** (o da URL) com `nome` `Ana S.`, `telefone` e `turma` `null`; o aluno 6 não muda, porque o `id` é `READ_ONLY` e o corpo não escolhe quem é alterado |

## Perguntas

**a)** Porque nesta API `null` no PATCH quer dizer "não enviado". Mandar `"telefone": null` é igual a não mandar o telefone, e o PATCH deixa o campo como está. O PUT resolve: ele substitui tudo, e o campo que não vem vira `null`.

**b)** O pedido 4 (POST). Cada POST cria um aluno novo com um id novo: repetido, ele matricula a mesma pessoa duas vezes. Todos os outros deixam o servidor no mesmo estado se forem repetidos.

**c)** Não. O DELETE é idempotente: depois da primeira chamada o aluno não existe, e a segunda não muda nada. O `404` da segunda chamada só confirma o estado que o app queria. Um app bem feito trata o `404` de um DELETE repetido como sucesso.

**d)** Não é idempotente: cada chamada soma mais uma falta. Um clique duplo registra duas faltas. É o caso "PATCH depende" do README: PATCH com valor final (`{"faltas": 3}`) é idempotente; PATCH com incremento, não.
