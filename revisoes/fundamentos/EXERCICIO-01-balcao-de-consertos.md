# Revisão 1 — O balcão de consertos (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 1h | pacotes, Model, Controller, `@Repository`, injeção de dependência |

## Objetivo

Montar do zero uma API em memória em que cada papel mora no seu pacote.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = balcao` e as dependências **Spring Web**.

Os dados ficam em memória, numa lista.

- `model/Conserto`: `id` (Long), `cliente`, `problema` (String) e `valor` (double).
- `repository/ConsertoRepository`: único lugar que conhece a lista. `listarTodos`, `buscarPorId` (devolve `null` quando não acha) e `salvar` (gera o id).
- `controller/ConsertoController`, em `/consertos`:
  - `GET /consertos` e `GET /consertos/{id}` (`404` quando não existe);
  - `POST /consertos`, que responde `400` com texto quando o cliente vem vazio (`Erro: o cliente e obrigatorio`) ou o valor não é positivo (`Erro: o valor deve ser maior que zero`).

## Estrutura de pastas

```text
minhas-solucoes/revisoes/fundamentos/ex01/
  requisicoes.http
  src/main/java/com/trilhamvc/balcao/
    controller/
      ConsertoController.java
    model/
      Conserto.java
    repository/
      ConsertoRepository.java
```

## Exemplo de requisições e respostas

```text
POST /consertos
{"cliente": "Ana", "problema": "pneu furado", "valor": 25.0}
-> 200
{"cliente": "Ana", "id": 1, "problema": "pneu furado", "valor": 25.0}

GET /consertos/99
-> 404

POST /consertos
{"cliente": " ", "valor": 10}
-> 400
Erro: o cliente e obrigatorio

POST /consertos
{"cliente": "Bia", "valor": 0}
-> 400
Erro: o valor deve ser maior que zero
```

## Critérios de aceitação

- [ ] Não há `new ConsertoRepository()` no projeto
- [ ] `model` e `repository` não importam nada do `controller`
- [ ] O `requisicoes.http` cobre o sucesso, o `404` e os dois `400`

## Dica

Escreva na ordem das setas: primeiro o `Conserto`, que não depende de ninguém, por último o Controller.

---

Gabarito: [ex01-balcao-de-consertos](../../gabaritos/revisoes/fundamentos/ex01-balcao-de-consertos/), depois de tentar, não antes.

Pré-requisito: [Módulo 02 — Separação de responsabilidades](../../modulo-02-separacao-de-responsabilidades/).
