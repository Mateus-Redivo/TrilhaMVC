# Revisão 3 — O limite por mecânico (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 2h | relacionamento, validação, tratamento de erros, regra de negócio, limites do Controller |

## Objetivo

Implementar uma regra que depende do banco e enxergar por que o Controller não é um bom lugar para ela.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = limite` e as dependências **Spring Web**, **Spring Data JPA**, **Validation**, **H2 Database**.

- `Mecanico`: `id`, `nome` (obrigatório). `POST /mecanicos`.
- `Ordem`: `id`, `descricao` (obrigatória), `concluida` (só o servidor muda), `mecanico` (obrigatório).
- `POST /ordens`: recusa com `409` se o mecânico já tem 2 ordens abertas.
- `PATCH /ordens/{id}/mecanico`, corpo `{"id": 2}`: transfere a ordem, respeitando o mesmo limite.
- `PATCH /ordens/{id}/conclusao`: conclui; `409` se já estava.
- Ids inexistentes: `404`.

Depois, responda em `RESPOSTAS.md`:

1. Em quantos métodos a regra do limite precisa ser lembrada?
2. Por que ela não cabe na Bean Validation nem na entidade?
3. Para onde você a moveria, e o que o Controller passaria a fazer?

## Estrutura de pastas

```text
minhas-solucoes/revisoes/robustez-e-relacoes/ex03/
  requisicoes.http
  src/main/java/com/trilhamvc/limite/
    controller/
      MecanicoController.java
      OrdemController.java
    exception/
      RecursoNaoEncontradoException.java
      RegraDeNegocioException.java
      ErroResposta.java
      GlobalExceptionHandler.java
    model/
      Mecanico.java
      Ordem.java
    repository/
      MecanicoRepository.java
      OrdemRepository.java
  RESPOSTAS.md
```

## Exemplo de requisições e respostas

```text
POST /ordens
{"descricao": "banco", "mecanico": {"id": 1}}
-> 409
{"status": 409, "mensagem": "Rui ja tem 2 ordens abertas"}

PATCH /ordens/3/mecanico
{"id": 1}
-> 409
{"status": 409, "mensagem": "Rui ja tem 2 ordens abertas"}

PATCH /ordens/3/mecanico
{"id": 1}
-> 200
{"concluida": false, "descricao": "banco", "id": 3, "mecanico": {"id": 1, "nome": "Rui"}}

POST /ordens
{"descricao": ""}
-> 400
{"status": 400, "mensagem": "dados invalidos", "campos": {"descricao": "a descricao e obrigatoria", "mecanico": "o mecanico e obrigatorio"}}
```

## Critérios de aceitação

- [ ] O limite vale para abrir e para transferir
- [ ] O número 2 está escrito uma vez só
- [ ] Concluir uma ordem libera a vaga do mecânico
- [ ] Um mecânico sem `id` no corpo responde `400`, não `500`
- [ ] As três perguntas estão respondidas

## Dica

`countByMecanicoIdAndConcluidaFalse` faz a conta no banco.

---

Gabarito: [ex03-limite-por-mecanico](../../gabaritos/revisoes/robustez-e-relacoes/ex03-limite-por-mecanico/), depois de tentar, não antes.

Pré-requisito: [Módulo 14 — Limites do Controller](../../modulo-14-limites-do-controller/).
