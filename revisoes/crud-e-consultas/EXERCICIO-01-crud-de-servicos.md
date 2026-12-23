# Revisão 1 — O CRUD de serviços (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 1h15 | `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `Optional`, status |

## Objetivo

Fechar o ciclo completo de um recurso, distinguindo substituir de alterar.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = servicos` e as dependências **Spring Web**, **Spring Data JPA**, **H2 Database**.

`Servico`: `id`, `nome`, `preco` (Double), `minutos` (Integer). Em `/servicos`:

- `GET` lista e `GET /{id}`;
- `POST` com `201` e `Location`;
- `PUT /{id}` substitui todos os campos;
- `PATCH /{id}` altera só o que veio no corpo;
- `DELETE /{id}` com `204`.

Todas as rotas com `{id}` respondem `404` quando o serviço não existe.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/crud-e-consultas/ex01/
  requisicoes.http
  src/main/java/com/trilhamvc/servicos/
    controller/
      ServicoController.java
    model/
      Servico.java
    repository/
      ServicoRepository.java
```

## Exemplo de requisições e respostas

```text
PATCH /servicos/1
{"preco": 90.0}
-> 200
{"id": 1, "minutos": 60, "nome": "Revisao", "preco": 90.0}

PUT /servicos/1
{"nome": "Revisao completa", "preco": 150.0}
-> 200
{"id": 1, "minutos": null, "nome": "Revisao completa", "preco": 150.0}

DELETE /servicos/1
-> 204

DELETE /servicos/1
-> 404
```

## Critérios de aceitação

- [ ] Um `PATCH` só com o preço mantém nome e minutos
- [ ] Um `PUT` sem `minutos` grava `null`: é substituição
- [ ] O segundo `DELETE` responde `404`

## Dica

Use tipos que aceitam `null` (`Double`, `Integer`): é assim que o `PATCH` sabe o que não veio.

---

Gabarito: [ex01-crud-de-servicos](../../gabaritos/revisoes/crud-e-consultas/ex01-crud-de-servicos/), depois de tentar, não antes.

Pré-requisito: [Módulo 10 — Consultas derivadas e filtros](../../modulo-10-consultas-derivadas/).
