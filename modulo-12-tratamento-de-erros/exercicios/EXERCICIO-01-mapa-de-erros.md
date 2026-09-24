# Exercício 01 — Mapa de erros (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | erro de entrada × negócio × inesperado, status de erro, exceções que o Spring lança |

## Objetivo

Antes de escrever um handler, você precisa saber quais erros a API pode devolver. Aqui você faz esse levantamento para o catálogo de filmes, sem escrever código: para cada situação, quem errou, que status ela merece e que exceção chega ao `GlobalExceptionHandler`.

## O sistema

O catálogo de filmes do exercício 02 do módulo 11: entidade `Filme` (`titulo`, `diretor`, `anoLancamento`, `duracaoMinutos`, `genero`) validada com Bean Validation, CRUD completo em `/filmes`, `GET /filmes/{id}/duracao-formatada` e `GET /filmes/lancados-entre?inicio=&fim=` (os dois parâmetros obrigatórios). Considere também uma regra nova: não podem existir dois filmes com o mesmo título e o mesmo ano. O filme 1 é "Cidade de Deus", de 2002, e não existe filme 99.

## Parte 1: o mapa

Para cada situação, preencha:

- **Tipo**: entrada, negócio, rota ou inesperado.
- **Status**: o que a API deveria responder.
- **Exceção**: a que chega ao handler. Use as do README: as três do domínio (`RecursoNaoEncontradoException`, `RegraDeNegocioException`, `CampoInvalidoException`) e as que o Spring lança.

| # | Situação | Tipo | Status | Exceção |
| --- | --- | --- | --- | --- |
| 1 | `GET /filmes/99` | | | |
| 2 | `GET /filmes/abc` | | | |
| 3 | `POST /filmes` sem o campo `diretor` | | | |
| 4 | `POST /filmes` com `"anoLancamento": "dois mil"` | | | |
| 5 | `POST /filmes` com o JSON sem a última `}` | | | |
| 6 | `POST /filmes` sem a linha `Content-Type` | | | |
| 7 | `GET /filmes/lancados-entre?inicio=1990` | | | |
| 8 | `GET /filmes/lancados-entre?inicio=2000&fim=1990` | | | |
| 9 | `DELETE /filmes` | | | |
| 10 | `GET /series` | | | |
| 11 | `POST /filmes` com "Cidade de Deus", 2002, de novo | | | |
| 12 | `PATCH /filmes/3` com `{ "duracaoMinutos": -5 }` | | | |
| 13 | `PUT /filmes/99` com o corpo sem `titulo` | | | |
| 14 | `GET /filmes` no momento em que o banco de dados cai | | | |

## Parte 2: o que o cliente recebe hoje

Estas são respostas reais do catálogo do módulo 11, sem nenhum handler:

```text
(A) GET /filmes/99
404 Not Found
(corpo vazio)

(B) POST /filmes sem o diretor
400 Bad Request
{"timestamp":"2026-09-22T18:02:11.412Z","status":400,"error":"Bad Request","path":"/filmes"}

(C) PATCH /filmes/3 com { "duracaoMinutos": -5 }
400 Bad Request
Erro: a duracao deve ser maior que zero

(D) GET /filmes/lancados-entre?inicio=2000&fim=1990
400 Bad Request
Erro: o inicio deve ser menor ou igual ao fim
```

Para cada uma, escreva em uma frase o que um programador que usa a API **não consegue** fazer com essa resposta.

## Perguntas

**a)** Na linha 13, o filme 99 não existe e o corpo está inválido. Qual status a API devolve, `400` ou `404`? Por quê?

**b)** As linhas 3 e 11 são "culpa do cliente". Por que uma é `400` e a outra é `409`?

**c)** Na linha 14, a exceção do banco traz uma mensagem com o nome da classe do driver e o endereço do servidor. Por que essa mensagem não deve ir para o cliente? Onde ela deve ir?

**d)** Um colega propõe: "é só escrever um handler de `Exception` que devolve `400` com a mensagem da exceção, e pronto, todos os erros ficam tratados". Dê dois problemas dessa ideia, usando linhas do seu mapa.

**e)** Outro colega prefere devolver `200` em todos os casos, com `{"erro": "..."}` no corpo quando algo dá errado. O que o cliente perde com isso?

## Critérios de aceitação

- [ ] As 14 linhas da Parte 1 preenchidas
- [ ] Nenhuma situação previsível (linhas 1 a 13) ficou com `500`
- [ ] As 4 respostas da Parte 2 comentadas
- [ ] (a) a (e) respondidas com suas palavras

## Dica

Para escolher o tipo, pergunte "quem precisa mudar alguma coisa para dar certo?". Se é o conteúdo da requisição, é entrada. Se a requisição está certa, mas o estado atual dos dados não permite, é negócio. Se ninguém do lado do cliente pode resolver, é inesperado.
