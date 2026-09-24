# Exercício 03 — Cadastro com 201 (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | `@RequestBody`, `201 Created`, cabeçalho `Location`, `204`, `404`, `400` |

## Objetivo

Construir do zero uma API de tarefas em que o cadastro responde do jeito certo, e provar que o `Location` serve para alguma coisa: o seu `requisicoes.http` vai ler o cabeçalho da resposta do `POST` e usá-lo na requisição seguinte, sem você digitar o id.

## Requisitos

Gere um projeto no Initializr com `Artifact = tarefas` e as mesmas dependências do exemplo do módulo. Banco: `jdbc:h2:mem:tarefas`.

### Classe Tarefa (pacote `model`)

- Entidade com `id` (Long, gerado pelo banco), `titulo` (String, obrigatório, até 120 caracteres), `descricao` (String, opcional) e `concluida` (boolean)
- Construtor vazio, getters e setters (para o `boolean`, use `isConcluida()`)

### Interface TarefaRepository (pacote `repository`)

- Estende `JpaRepository<Tarefa, Long>`

### Carga inicial (`data.sql`)

Duas tarefas: "Estudar o modulo 06" (pendente) e "Instalar o JDK" (concluída).

### Classe TarefaController (pacote `controller`)

| Verbo | Caminho | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET` | `/tarefas` | `200` com a lista | |
| `GET` | `/tarefas/{id}` | `200` com a tarefa | `404` |
| `POST` | `/tarefas` | `201` com a tarefa e `Location` | `400` se o título estiver vazio ou passar de 120 caracteres |
| `DELETE` | `/tarefas/{id}` | `204` | `404` |

Uma regra a mais: **toda tarefa nova começa pendente**. Se o cliente mandar `"concluida": true` no `POST`, a tarefa é salva como pendente mesmo assim.

### O `requisicoes.http`

Além das requisições normais, ele deve ter um `POST` com nome e um `GET` que usa o `Location` da resposta desse `POST`. O REST Client do VS Code permite isso:

```http
# @name criar
POST http://localhost:8080/tarefas
Content-Type: application/json

{ "titulo": "Fazer o exercicio 03" }

### Busca a tarefa recém-criada, seguindo o Location da resposta anterior
GET http://localhost:8080{{criar.response.headers.Location}}
```

A linha `# @name criar` dá um nome à requisição, e `{{criar.response.headers.Location}}` é trocado pelo valor do cabeçalho `Location` da última resposta dela. Rode o `POST` antes do `GET`.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/tarefas/
  TarefasApplication.java
  model/
    Tarefa.java
  repository/
    TarefaRepository.java
  controller/
    TarefaController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
POST http://localhost:8080/tarefas
Content-Type: application/json

{
  "titulo": "Revisar status HTTP",
  "concluida": true
}
```

Resposta esperada (com a API recém-iniciada):

```text
201 Created
Location: /tarefas/3

{"concluida": false, "descricao": null, "id": 3, "titulo": "Revisar status HTTP"}
```

```http
POST http://localhost:8080/tarefas
Content-Type: application/json

{
  "descricao": "sem titulo"
}
```

Resposta esperada:

```text
400 Bad Request

Erro: o titulo e obrigatorio
```

## Critérios de aceitação

- [ ] O `POST` válido responde `201`, com o `Location` apontando para a tarefa criada
- [ ] O `GET` que segue o `Location` responde `200` com a mesma tarefa, sem id digitado à mão
- [ ] `"concluida": true` no `POST` é ignorado: a tarefa nasce pendente
- [ ] Título vazio, ausente ou com mais de 120 caracteres responde `400` com mensagem sem acento
- [ ] `DELETE` responde `204` e, repetido, `404`
- [ ] `requisicoes.http` entregue com todas as rotas e todos os erros

## Dica

O `Location` só pode ser montado depois do `save`: antes dele, a tarefa ainda não tem id. E a regra "nasce pendente" precisa acontecer antes do `save`, não depois.

## Para pensar (traga para a aula)

A regra "toda tarefa nova começa pendente" ficou dentro do Controller. Ela é uma regra sobre HTTP ou sobre tarefas? Se amanhã as tarefas também forem criadas por outro caminho (uma importação de planilha, por exemplo), a regra continua valendo? Guarde a resposta para o [módulo 14 — Limites do Controller](../../modulo-14-limites-do-controller/).

## Desafio extra (opcional)

O `Location` do exemplo é relativo (`/tarefas/3`). Pesquise a classe `ServletUriComponentsBuilder` do Spring e faça o `Location` sair completo (`http://localhost:8080/tarefas/3`).
