# Revisão 2 — O cliente sem segredo (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h15 | `WRITE_ONLY`, `READ_ONLY`, `@JsonFormat`, getter calculado |

## Objetivo

Decidir, campo a campo, o que entra e o que sai pela API.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = clientes` e as dependências **Spring Web**, **Spring Data JPA**, **H2 Database**.

`Cliente` tem:

| Campo | Entra? | Sai? |
| --- | --- | --- |
| `id` | não | sim |
| `nome` | sim | sim |
| `documento` | sim | não |
| `cadastro` (data e hora, preenchida pelo servidor) | não | sim, como `dd/MM/yyyy` |
| `primeiroNome` (calculado, sem atributo) | não | sim |

Faça `POST /clientes` (`201`) e `GET /clientes/{id}`, e um `GET /clientes/{id}/documento-final` que responde só os três últimos caracteres do documento, em texto.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/as-tres-partes/ex02/
  requisicoes.http
  src/main/java/com/trilhamvc/clientes/
    controller/
      ClienteController.java
    model/
      Cliente.java
    repository/
      ClienteRepository.java
```

## Exemplo de requisições e respostas

```text
POST /clientes
{"nome": "Ana Lima", "documento": "123456789", "cadastro": "01/01/2000"}
-> 201  Location: /clientes/1
{"cadastro": "23/12/2026", "id": 1, "nome": "Ana Lima", "primeiroNome": "Ana"}

GET /clientes/1/documento-final
-> 200
789
```

## Critérios de aceitação

- [ ] O documento não aparece em nenhum JSON
- [ ] Uma data enviada pelo cliente é ignorada
- [ ] `primeiroNome` sai no JSON sem existir como coluna

## Dica

Um getter público vira campo do JSON mesmo sem atributo com o mesmo nome.

---

Gabarito: [ex02-cliente-sem-segredo](../../gabaritos/revisoes/as-tres-partes/ex02-cliente-sem-segredo/), depois de tentar, não antes.

Pré-requisito: [Módulo 07 — A View numa API](../../modulo-07-a-view-numa-api/).
