# Revisão 3 — As rotas da oficina (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | rotas, verbos, `@PathVariable`, status, entidade e repository |

## Objetivo

Desenhar rotas com substantivos e responder cada situação com o status certo.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = bicicletas` e as dependências **Spring Web**, **Spring Data JPA**, **H2 Database**.

`Bicicleta`: `id`, `modelo`, `naOficina` (boolean, começa em `false`).

| Rota | O que faz | Status |
| --- | --- | --- |
| `POST /bicicletas` | cadastra, sempre fora da oficina | `201` |
| `GET /bicicletas/{id}` | detalhe | `200` ou `404` |
| `POST /bicicletas/{id}/entrada` | marca que entrou | `200`, `404`, ou `409` se já estava |
| `POST /bicicletas/{id}/saida` | marca que saiu | `200`, `404`, ou `409` se não estava |

## Estrutura de pastas

```text
minhas-solucoes/revisoes/as-tres-partes/ex03/
  requisicoes.http
  src/main/java/com/trilhamvc/bicicletas/
    controller/
      BicicletaController.java
    model/
      Bicicleta.java
    repository/
      BicicletaRepository.java
```

## Exemplo de requisições e respostas

```text
POST /bicicletas
{"modelo": "Urbana", "naOficina": true}
-> 201  Location: /bicicletas/1
{"id": 1, "modelo": "Urbana", "naOficina": false}

POST /bicicletas/1/saida
-> 409
Situacao ja registrada

POST /bicicletas/1/entrada
-> 200
{"id": 1, "modelo": "Urbana", "naOficina": true}

POST /bicicletas/1/entrada
-> 409
Situacao ja registrada

POST /bicicletas/8/entrada
-> 404
```

## Critérios de aceitação

- [ ] Nenhuma rota tem verbo como `/cadastrar` ou `/buscar`
- [ ] `naOficina` só muda pelas rotas de entrada e saída
- [ ] Os quatro status aparecem no `requisicoes.http`

## Dica

Entrada e saída são a mesma operação com o valor trocado: um método privado serve às duas.

---

Gabarito: [ex03-rotas-da-oficina](../../gabaritos/revisoes/as-tres-partes/ex03-rotas-da-oficina/), depois de tentar, não antes.

Pré-requisito: [Módulo 07 — A View numa API](../../modulo-07-a-view-numa-api/).
