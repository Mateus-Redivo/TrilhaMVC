# Revisão 1 — O cadastro de peças (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 1h | `@Entity`, `@Column`, `JpaRepository`, `@RequestBody`, `201` com `Location` |

## Objetivo

Levar um cadastro até o banco, da entidade à resposta.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = pecas` e as dependências **Spring Web**, **Spring Data JPA**, **H2 Database**.

- `model/Peca`: `id` gerado pelo banco, `nome` (obrigatório, até 60 caracteres) e `preco`, gravado na coluna `preco_venda`.
- `repository/PecaRepository`, estendendo `JpaRepository`.
- `controller/PecaController`, em `/pecas`: `GET /pecas`, `GET /pecas/{id}` (`404` se não existe) e `POST /pecas`, que responde `201` com o cabeçalho `Location`.
- O cliente não escolhe o id.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/as-tres-partes/ex01/
  requisicoes.http
  src/main/java/com/trilhamvc/pecas/
    controller/
      PecaController.java
    model/
      Peca.java
    repository/
      PecaRepository.java
```

## Exemplo de requisições e respostas

```text
POST /pecas
{"id": 50, "nome": "Corrente", "preco": 45.0}
-> 201  Location: /pecas/1
{"id": 1, "nome": "Corrente", "preco": 45.0}

GET /pecas/1
-> 200
{"id": 1, "nome": "Corrente", "preco": 45.0}

GET /pecas/50
-> 404
```

## Critérios de aceitação

- [ ] No terminal, o `create table` mostra a coluna `preco_venda`
- [ ] Um `id` enviado no corpo é ignorado
- [ ] O `Location` aponta para a peça criada

## Dica

`ResponseEntity.created(URI.create(...))` já monta o status e o cabeçalho.

---

Gabarito: [ex01-cadastro-de-pecas](../../gabaritos/revisoes/as-tres-partes/ex01-cadastro-de-pecas/), depois de tentar, não antes.

Pré-requisito: [Módulo 07 — A View numa API](../../modulo-07-a-view-numa-api/).
