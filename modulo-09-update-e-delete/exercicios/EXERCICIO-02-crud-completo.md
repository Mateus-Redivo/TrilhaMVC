# Exercício 02 — CRUD completo (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h30 | PUT, PATCH, DELETE, "buscar, alterar, salvar", lambda de várias linhas, `204` |

## Objetivo

Completar o catálogo de filmes dos exercícios do módulo 08 com as três operações que faltam. No fim, o catálogo tem o CRUD inteiro.

## Código de partida

O seu projeto do exercício 03 do módulo 08 (ou o gabarito dele): `Filme`, `FilmeRepository`, `FilmeController` com POST, GET de lista, GET por id e `duracao-formatada`, e o `data.sql` com três filmes.

## Requisitos

Só o `FilmeController` muda.

### `PUT /filmes/{id}`

- Substitui `titulo`, `diretor`, `anoLancamento`, `duracaoMinutos` e `genero`. Campo que não vier vira `null`.
- Valida como o POST: título obrigatório e duração maior que zero, com as mesmas mensagens. Inválido responde `400`.
- Filme inexistente responde `404`. Sucesso responde `200` com o filme atualizado.
- Escrito com `findById(id).map(existente -> { ... }).orElse(...)`: busca, altera, salva.
- O id que vale é o da URL.

### `PATCH /filmes/{id}`

- Altera só os campos que vierem não nulos; os outros continuam como estavam.
- Valida só o que veio: título vazio (`""` ou só espaços) responde `400` com `Erro: o titulo nao pode ficar vazio`; duração menor ou igual a zero responde `400` com `Erro: a duracao deve ser maior que zero`.
- Filme inexistente responde `404`. Sucesso responde `200` com o filme.

### `DELETE /filmes/{id}`

- `204` sem corpo quando remove; `404` quando o filme não existe.

## Roteiro de teste

```http
PATCH http://localhost:8080/filmes/3
Content-Type: application/json

{
  "duracaoMinutos": 170
}
```

Resposta esperada:

```text
200 OK

{"anoLancamento":2014,"diretor":"Christopher Nolan","duracaoMinutos":170,"genero":"Aventura","id":3,"titulo":"Interestelar"}
```

```http
PUT http://localhost:8080/filmes/3
Content-Type: application/json

{
  "titulo": "Interestelar",
  "duracaoMinutos": 169
}
```

Resposta esperada (repare que diretor, ano e gênero viraram `null`):

```text
200 OK

{"anoLancamento":null,"diretor":null,"duracaoMinutos":169,"genero":null,"id":3,"titulo":"Interestelar"}
```

```http
DELETE http://localhost:8080/filmes/2
```

Resposta esperada:

```text
204 No Content

(sem corpo)
```

Rodando o mesmo `DELETE` de novo, a resposta esperada é `404 Not Found`.

## Critérios de aceitação

- [ ] PUT substitui todos os campos e responde `200`; `404` para id inexistente; `400` para título vazio ou duração inválida
- [ ] PATCH altera só o que veio: um PATCH só com a duração não muda título, diretor, ano nem gênero
- [ ] PATCH com corpo `{}` responde `200` sem mudar nada
- [ ] Um PUT para `/filmes/1` com `"id": 2` no corpo altera o filme 1, e o filme 2 continua igual
- [ ] DELETE responde `204` e depois `404` na repetição
- [ ] PUT e PATCH usam `map` com lambda de várias linhas, sem `get()` e sem `orElse(null)`
- [ ] `requisicoes.http` atualizado com todos os caminhos de sucesso e de erro das três rotas novas

## Dica

Escreva primeiro o PUT inteiro e teste. O PATCH é o PUT com um `if (... != null)` em volta de cada `set`, e com a validação adaptada para "só o que veio".

## Para pensar (traga para a aula)

Agora os `if`s de validação do filme existem em três lugares. Conte quantas linhas do seu `FilmeController` são só validação. O que você teria de fazer se a duração mínima passasse a ser 1 minuto e a máxima 600?
