# Exercício 01 — Olá, API (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | Spring Initializr, subir a API, requisição e resposta |

## Objetivo

Gerar um projeto do zero, subir a API e fazer ela responder algo seu.

## Requisitos

1. Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = cartao` e a dependência **Spring Web**.
2. Crie o pacote `controller` e, dentro dele, uma classe `CartaoController` copiando a estrutura do `OlaController` do exemplo.
3. Crie três endpoints `GET`, cada um devolvendo um texto:
   - `/nome`: seu nome
   - `/curso`: o nome do seu curso
   - `/cartao`: nome e curso juntos numa linha só
4. Escreva um `requisicoes.http` com as três requisições.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/cartao/
  CartaoApplication.java
  controller/
    CartaoController.java
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/cartao
```

Resposta esperada:

```text
200 OK

Ana Souza | Tecnico em Desenvolvimento de Sistemas
```

## Critérios de aceitação

- [ ] A API sobe sem erro
- [ ] Os três endpoints respondem `200`
- [ ] `requisicoes.http` entregue com as três requisições
- [ ] O `CartaoController` está no pacote `controller`

## Desafio extra (opcional)

Mude a porta da API para `8081` adicionando uma linha no `application.properties`. Descubra qual linha pesquisando na documentação do Spring Boot, e atualize o `requisicoes.http`.
