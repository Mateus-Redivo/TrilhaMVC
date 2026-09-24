# Exercício 02 — Filtros do catálogo (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | query methods, `@RequestParam` obrigatório e opcional, ordenação |

## Objetivo

Dar ao catálogo de filmes as duas buscas que todo usuário pede: por gênero e por período de lançamento. Você escreve os query methods e as rotas que os usam.

## Código de partida

O seu projeto do exercício 02 do módulo 09 (ou o gabarito dele), com o CRUD completo de filmes.

## Requisitos

### data.sql

Troque o `data.sql` por estes oito filmes, nesta ordem (os três primeiros são os mesmos de antes):

| titulo | diretor | anoLancamento | duracaoMinutos | genero |
| --- | --- | --- | --- | --- |
| Cidade de Deus | Fernando Meirelles | 2002 | 130 | Drama |
| Central do Brasil | Walter Salles | 1998 | 113 | Drama |
| Interestelar | Christopher Nolan | 2014 | 169 | Aventura |
| A Origem | Christopher Nolan | 2010 | 148 | Suspense |
| Parasita | Bong Joon-ho | 2019 | 132 | Suspense |
| Ainda Estou Aqui | Walter Salles | 2024 | 137 | Drama |
| Jurassic Park | Steven Spielberg | 1993 | 127 | Aventura |
| O Iluminado | Stanley Kubrick | 1980 | 146 | Terror |

### FilmeRepository

Três query methods, nenhum com corpo:

- um que lista todos os filmes em ordem de título;
- um que lista os filmes de um gênero, sem diferenciar maiúsculas de minúsculas, em ordem de título;
- um que lista os filmes lançados entre dois anos (incluindo os dois), do mais antigo ao mais novo.

### FilmeController

- `GET /filmes`: ganha o parâmetro **opcional** `genero`. Sem ele (ou vazio), lista todos em ordem de título; com ele, só os do gênero.
- `GET /filmes/lancados-entre?inicio=1990&fim=2005`: os dois parâmetros são **obrigatórios**. Se `inicio` for maior que `fim`, responde `400` com `Erro: o inicio deve ser menor ou igual ao fim`.
- As outras rotas continuam iguais.

## Roteiro de teste

```http
GET http://localhost:8080/filmes?genero=DRAMA
```

Resposta esperada: `200 OK` com três filmes, nesta ordem: Ainda Estou Aqui, Central do Brasil, Cidade de Deus.

```http
GET http://localhost:8080/filmes/lancados-entre?inicio=1990&fim=1999
```

Resposta esperada:

```text
200 OK

[{"anoLancamento":1993,"diretor":"Steven Spielberg","duracaoMinutos":127,"genero":"Aventura","id":7,"titulo":"Jurassic Park"},{"anoLancamento":1998,"diretor":"Walter Salles","duracaoMinutos":113,"genero":"Drama","id":2,"titulo":"Central do Brasil"}]
```

```http
GET http://localhost:8080/filmes/lancados-entre?inicio=2000
```

Resposta esperada:

```text
400 Bad Request

(corpo de erro padrão do Spring, com "status": 400)
```

## Critérios de aceitação

- [ ] `GET /filmes` sem parâmetro lista os oito filmes em ordem de título, começando por "A Origem"
- [ ] `GET /filmes?genero=drama`, `?genero=Drama` e `?genero=DRAMA` dão o mesmo resultado
- [ ] `GET /filmes?genero=musical` responde `200 []`
- [ ] `lancados-entre` inclui os anos das pontas (`inicio=2002&fim=2002` traz Cidade de Deus)
- [ ] `lancados-entre` sem um dos parâmetros, com `inicio` maior que `fim` ou com um ano não numérico responde `400`
- [ ] Nenhum `for` filtrando lista no Controller: quem filtra é o banco
- [ ] `requisicoes.http` atualizado com todos os casos acima

## Dica

Escreva cada nome de método primeiro como frase em português e só depois traduza. Confira no terminal, ao chamar cada rota, se o `where` e o `order by` dizem o que você pediu.

## Desafio extra (opcional)

Acrescente `GET /filmes/quantidade-por-genero?genero=drama`, respondendo só o número de filmes daquele gênero. Qual prefixo de query method devolve um número em vez de uma lista?
