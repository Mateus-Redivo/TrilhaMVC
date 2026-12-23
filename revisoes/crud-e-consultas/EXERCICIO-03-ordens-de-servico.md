# Revisão 3 — As ordens de serviço (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h45 | CRUD, `PATCH`, filtros combinados, `Optional`, regras no status |

## Objetivo

Juntar escrita e consulta em um recurso que tem um ciclo de vida.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = ordens` e as dependências **Spring Web**, **Spring Data JPA**, **H2 Database**.

`Ordem`: `id`, `cliente`, `situacao` (texto: `aberta` ou `concluida`), `valor`.

- `POST /ordens`: a ordem sempre nasce `aberta`.
- `PATCH /ordens/{id}/conclusao`: conclui; `409` se já estava concluída.
- `DELETE /ordens/{id}`: só apaga ordem aberta; concluída responde `409`.
- `GET /ordens?situacao=aberta&cliente=an`: os dois filtros são opcionais e combinam. O do cliente é por parte do nome, sem diferenciar maiúsculas.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/crud-e-consultas/ex03/
  requisicoes.http
  src/main/java/com/trilhamvc/ordens/
    controller/
      OrdemController.java
    model/
      Ordem.java
    repository/
      OrdemRepository.java
```

## Exemplo de requisições e respostas

```text
POST /ordens
{"cliente": "Ana", "valor": 80.0, "situacao": "concluida"}
-> 201  Location: /ordens/1
{"cliente": "Ana", "id": 1, "situacao": "aberta", "valor": 80.0}

PATCH /ordens/1/conclusao
-> 200
{"cliente": "Ana", "id": 1, "situacao": "concluida", "valor": 80.0}

PATCH /ordens/1/conclusao
-> 409
Ordem ja concluida

DELETE /ordens/1
-> 409
Ordem concluida nao pode ser apagada

GET /ordens?situacao=concluida&cliente=an
-> 200
[{"cliente": "Ana", "id": 1, "situacao": "concluida", "valor": 80.0}]
```

## Critérios de aceitação

- [ ] `situacao` enviada no `POST` é ignorada
- [ ] Os quatro casos do filtro (nenhum, um, outro, os dois) funcionam
- [ ] Uma ordem concluída não é apagada

## Dica

Com dois filtros opcionais são quatro combinações. Escreva um método de consulta para cada uma e repare como isso cresceria com um terceiro.

---

Gabarito: [ex03-ordens-de-servico](../../gabaritos/revisoes/crud-e-consultas/ex03-ordens-de-servico/), depois de tentar, não antes.

Pré-requisito: [Módulo 10 — Consultas derivadas e filtros](../../modulo-10-consultas-derivadas/).
