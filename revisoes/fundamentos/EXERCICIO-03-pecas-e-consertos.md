# Revisão 3 — Peças e consertos (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | dois Models, dois Repositories, um Controller que usa os dois |

## Objetivo

Ligar dois assuntos sem que um Repository precise conhecer o outro.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = oficina-memoria` e as dependências **Spring Web**.

Tudo em memória.

- `model/Peca`: `id`, `nome`, `estoque` (int).
- `model/Troca`: `id`, `pecaId` (long), `quantidade` (int).
- Um Repository para cada um.
- `POST /pecas`, `GET /pecas` e `GET /pecas/{id}`.
- `POST /trocas`: se a peça não existe, `404`; se a quantidade não é positiva ou passa do estoque, `400` com `Erro: quantidade invalida`; senão, desconta o estoque e guarda a troca.
- `GET /trocas`.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/fundamentos/ex03/
  requisicoes.http
  src/main/java/com/trilhamvc/oficina/
    controller/
      PecaController.java
      TrocaController.java
    model/
      Peca.java
      Troca.java
    repository/
      PecaRepository.java
      TrocaRepository.java
```

## Exemplo de requisições e respostas

```text
POST /pecas
{"nome": "Camara de ar", "estoque": 5}
-> 200
{"estoque": 5, "id": 1, "nome": "Camara de ar"}

POST /trocas
{"pecaId": 1, "quantidade": 2}
-> 200
{"id": 1, "pecaId": 1, "quantidade": 2}

POST /trocas
{"pecaId": 1, "quantidade": 9}
-> 400
Erro: quantidade invalida

POST /trocas
{"pecaId": 7, "quantidade": 1}
-> 404

GET /pecas/1
-> 200
{"estoque": 3, "id": 1, "nome": "Camara de ar"}
```

## Critérios de aceitação

- [ ] Uma troca recusada não muda o estoque
- [ ] Nenhum Repository conhece o outro
- [ ] Quem junta os dois é o `TrocaController`

## Dica

Faça todas as recusas antes de mexer no estoque.

---

Gabarito: [ex03-pecas-e-consertos](../../gabaritos/revisoes/fundamentos/ex03-pecas-e-consertos/), depois de tentar, não antes.

Pré-requisito: [Módulo 02 — Separação de responsabilidades](../../modulo-02-separacao-de-responsabilidades/).
