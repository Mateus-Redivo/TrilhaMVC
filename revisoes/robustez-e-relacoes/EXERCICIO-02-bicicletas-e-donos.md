# Revisão 2 — Bicicletas e donos (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 2h | `@ManyToOne`, `@OneToMany(mappedBy)`, `@JsonIgnore`, rota aninhada, apagar o pai, validação e erros |

## Objetivo

Ligar dois recursos sem JSON infinito e sem deixar filho órfão.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = donos` e as dependências **Spring Web**, **Spring Data JPA**, **Validation**, **H2 Database**.

- `Dono`: `id`, `nome` (obrigatório), e a lista de bicicletas (fora do JSON).
- `Bicicleta`: `id`, `modelo` (obrigatório), `dono` (obrigatório).
- `POST /donos`, `GET /donos/{id}/bicicletas`, `DELETE /donos/{id}`.
- `POST /bicicletas`, recebendo `"dono": {"id": 1}` e respondendo com o dono completo.
- Dono inexistente: `404`. Apagar dono com bicicletas: `409`.

Os erros saem no formato `{status, mensagem, campos}`.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/robustez-e-relacoes/ex02/
  requisicoes.http
  src/main/java/com/trilhamvc/donos/
    controller/
      DonoController.java
      BicicletaController.java
    exception/
      RecursoNaoEncontradoException.java
      RegraDeNegocioException.java
      ErroResposta.java
      GlobalExceptionHandler.java
    model/
      Dono.java
      Bicicleta.java
    repository/
      DonoRepository.java
      BicicletaRepository.java
```

## Exemplo de requisições e respostas

```text
POST /bicicletas
{"modelo": "Urbana", "dono": {"id": 1}}
-> 201  Location: /bicicletas/1
{"dono": {"id": 1, "nome": "Ana"}, "id": 1, "modelo": "Urbana"}

GET /donos/1/bicicletas
-> 200
[{"dono": {"id": 1, "nome": "Ana"}, "id": 1, "modelo": "Urbana"}]

DELETE /donos/1
-> 409
{"status": 409, "mensagem": "o dono ainda tem bicicletas"}

POST /bicicletas
{"modelo": "Trilha"}
-> 400
{"status": 400, "mensagem": "dados invalidos", "campos": {"dono": "o dono e obrigatorio"}}
```

## Critérios de aceitação

- [ ] O JSON não entra em laço
- [ ] Dono sem bicicletas responde `200` com `[]`; dono inexistente, `404`
- [ ] Um dono com bicicletas não é apagado
- [ ] Bicicleta sem `dono`, ou com `"dono": {}`, responde `400`

## Dica

O corpo traz só o id do dono. Busque o dono de verdade no banco antes de salvar.

---

Gabarito: [ex02-bicicletas-e-donos](../../gabaritos/revisoes/robustez-e-relacoes/ex02-bicicletas-e-donos/), depois de tentar, não antes.

Pré-requisito: [Módulo 14 — Limites do Controller](../../modulo-14-limites-do-controller/).
