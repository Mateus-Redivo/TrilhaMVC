# Revisão 1 — Os erros que explicam (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 1h30 | Bean Validation, `@Valid`, `@RestControllerAdvice`, exceções próprias, status |

## Objetivo

Recusar entrada ruim com uma resposta que diz o que consertar, sem `if` espalhado.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = mecanicos` e as dependências **Spring Web**, **Spring Data JPA**, **Validation**, **H2 Database**.

`Mecanico`: `id`, `nome` (obrigatório), `matricula` (obrigatória, exatamente 6 caracteres), `valorHora` (obrigatório, positivo). Em `/mecanicos`: `POST` e `GET /{id}`.

- Matrícula repetida: `409`.
- Id inexistente: `404`.
- Dados inválidos: `400`, com um mapa `campos` em ordem alfabética.

Todos os erros saem no formato `{status, mensagem, campos}`, sem `campos` quando não há.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/robustez-e-relacoes/ex01/
  requisicoes.http
  src/main/java/com/trilhamvc/mecanicos/
    controller/
      MecanicoController.java
    exception/
      RecursoNaoEncontradoException.java
      RegraDeNegocioException.java
      ErroResposta.java
      GlobalExceptionHandler.java
    model/
      Mecanico.java
    repository/
      MecanicoRepository.java
```

## Exemplo de requisições e respostas

```text
POST /mecanicos
{"nome": "", "matricula": "1", "valorHora": -1}
-> 400
{"status": 400, "mensagem": "dados invalidos", "campos": {"matricula": "a matricula deve ter 6 caracteres", "nome": "o nome e obrigatorio", "valorHora": "o valor da hora deve ser maior que zero"}}

POST /mecanicos
{"nome": "Lia", "matricula": "MEC001", "valorHora": 70.0}
-> 409
{"status": 409, "mensagem": "matricula ja cadastrada"}

GET /mecanicos/9
-> 404
{"status": 404, "mensagem": "mecanico com id 9 nao existe"}
```

## Critérios de aceitação

- [ ] O Controller não tem `try/catch` nem `if` de formato
- [ ] Três campos errados aparecem juntos na mesma resposta
- [ ] `campos` não aparece no `404` nem no `409`

## Dica

`@JsonInclude(JsonInclude.Include.NON_NULL)` na classe de erro esconde o que for `null`.

---

Gabarito: [ex01-erros-que-explicam](../../gabaritos/revisoes/robustez-e-relacoes/ex01-erros-que-explicam/), depois de tentar, não antes.

Pré-requisito: [Módulo 14 — Limites do Controller](../../modulo-14-limites-do-controller/).
