# Revisão 2 — Os filtros do estoque (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h15 | consultas derivadas, `@RequestParam` obrigatório, opcional e com padrão |

## Objetivo

Responder perguntas sobre o estoque deixando o banco fazer o filtro.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = estoque` e as dependências **Spring Web**, **Spring Data JPA**, **H2 Database**.

`Peca`: `id`, `nome`, `marca`, `preco`, `estoque`. Carregue as quatro peças com o `data.sql`:

| nome | marca | preco | estoque |
| --- | --- | --- | --- |
| Pneu aro 29 | Trilha | 120 | 4 |
| Pneu aro 26 | Vento | 90 | 0 |
| Camara de ar | Vento | 30 | 12 |
| Corrente | Trilha | 75 | 2 |

- `GET /pecas?nome=pneu`: por parte do nome, sem diferenciar maiúsculas; sem o parâmetro, lista tudo por nome.
- `GET /pecas/em-falta?limite=3`: estoque menor que o limite, do menor para o maior; o padrão é `1`.
- `GET /pecas/marca?marca=Vento`: parâmetro obrigatório.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/crud-e-consultas/ex02/
  requisicoes.http
  src/main/java/com/trilhamvc/estoque/
    controller/
      PecaController.java
    model/
      Peca.java
    repository/
      PecaRepository.java
  src/main/resources/data.sql
```

## Exemplo de requisições e respostas

```text
GET /pecas?nome=pneu
-> 200
[
  {"estoque": 4, "id": 1, "marca": "Trilha", "nome": "Pneu aro 29", "preco": 120.0},
  {"estoque": 0, "id": 2, "marca": "Vento", "nome": "Pneu aro 26", "preco": 90.0}
]

GET /pecas/em-falta
-> 200
[{"estoque": 0, "id": 2, "marca": "Vento", "nome": "Pneu aro 26", "preco": 90.0}]

GET /pecas/em-falta?limite=3
-> 200
[
  {"estoque": 0, "id": 2, "marca": "Vento", "nome": "Pneu aro 26", "preco": 90.0},
  {"estoque": 2, "id": 4, "marca": "Trilha", "nome": "Corrente", "preco": 75.0}
]

GET /pecas?nome=selim
-> 200
[]
```

## Critérios de aceitação

- [ ] Nenhum filtro usa `for` sobre `findAll`
- [ ] Filtro sem resultado responde `200` com `[]`
- [ ] `/pecas/marca` sem parâmetro responde `400`

## Dica

O nome do método é a consulta: `findByEstoqueLessThanOrderByEstoqueAsc`.

---

Gabarito: [ex02-filtros-do-estoque](../../gabaritos/revisoes/crud-e-consultas/ex02-filtros-do-estoque/), depois de tentar, não antes.

Pré-requisito: [Módulo 10 — Consultas derivadas e filtros](../../modulo-10-consultas-derivadas/).
