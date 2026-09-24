# Exercício 02 — Rotas com path variable (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | `@RequestMapping` como prefixo, `@PathVariable` simples e duplo, `@PathVariable("nome")`, caminho fixo × variável |

## Objetivo

Construir uma API de escola com rotas de um e de dois parâmetros de caminho, distribuídas em dois Controllers que compartilham o mesmo Repository. É o exemplo do módulo aplicado a outro domínio, com uma hierarquia de verdade: alunos dentro de turmas.

## Requisitos

Gere um projeto no Initializr com `Artifact = escola` e as dependências **Spring Web**, **Spring Data JPA** e **H2 Database**, e acrescente no `pom.xml` a dependência `spring-boot-h2console`, como no exemplo do módulo. No `application.properties`, use o banco `jdbc:h2:mem:escola`.

### Classe Aluno (pacote `model`)

- Entidade com `id` (Long, gerado pelo banco), `nome` (String, obrigatório, até 100 caracteres) e `turmaId` (Long)
- Construtor vazio, getters e setters

Por enquanto não existe entidade `Turma`: a turma é só um número guardado no aluno.

### Interface AlunoRepository (pacote `repository`)

- Estende `JpaRepository<Aluno, Long>`

### Carga inicial (`data.sql`)

Seis alunos: Ana Souza, Bruno Lima e Carla Dias na turma 1; Diego Rocha e Elisa Nunes na turma 2; Felipe Alves na turma 3. Eles recebem os ids 1 a 6, nessa ordem.

### Classe AlunoController (pacote `controller`)

Prefixo `/alunos` na classe.

| Verbo | Caminho | Resposta |
| --- | --- | --- |
| `GET` | `/alunos` | Todos os alunos |
| `GET` | `/alunos/{id}` | O aluno, ou `404` se o id não existe |

### Classe TurmaController (pacote `controller`)

Prefixo `/turmas` na classe. Recebe o `AlunoRepository` pelo construtor.

| Verbo | Caminho | Resposta |
| --- | --- | --- |
| `GET` | `/turmas/{turmaId}/alunos` | Os alunos daquela turma (lista vazia se a turma não tem ninguém) |
| `GET` | `/turmas/{turmaId}/alunos/quantidade` | Quantos alunos a turma tem (um número) |
| `GET` | `/turmas/{turmaId}/alunos/{alunoId}` | O aluno, se ele existe **e** é daquela turma; senão, `404` |

Na última rota, os parâmetros Java devem se chamar `idDaTurma` e `idDoAluno`. Como eles não batem com os nomes entre chaves, você vai precisar de `@PathVariable("...")`.

Para filtrar os alunos de uma turma, percorra o `findAll()` com um `for`. (No [módulo 10 — Consultas derivadas e filtros](../../modulo-10-consultas-derivadas/) o Repository aprende a fazer isso sozinho.)

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/escola/
  EscolaApplication.java
  model/
    Aluno.java
  repository/
    AlunoRepository.java
  controller/
    AlunoController.java
    TurmaController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/turmas/1/alunos/2
```

Resposta esperada:

```text
200 OK

{"id": 2, "nome": "Bruno Lima", "turmaId": 1}
```

```http
GET http://localhost:8080/turmas/2/alunos/1
```

Resposta esperada (a Ana existe, mas é da turma 1):

```text
404 Not Found
```

```http
GET http://localhost:8080/turmas/1/alunos/quantidade
```

Resposta esperada:

```text
200 OK

3
```

Teste também: `GET /turmas/2/alunos` (Diego e Elisa), `GET /turmas/9/alunos` (`200` com `[]`), `GET /alunos/abc` (`400`) e `GET /turmas/1/alunos/abc` (`400`).

## Critérios de aceitação

- [ ] Nenhum método repete `/alunos` ou `/turmas` no caminho: o prefixo está na classe
- [ ] A rota de dois parâmetros usa `@PathVariable("turmaId")` e `@PathVariable("alunoId")` com os nomes Java pedidos
- [ ] `GET /turmas/1/alunos/quantidade` responde `3`, e não `400`
- [ ] `GET /turmas/2/alunos/1` responde `404`
- [ ] `requisicoes.http` entregue com todas as rotas e os quatro casos de erro (`404` de aluno, `404` de turma errada, dois `400`)

## Dica

`turmaId` é um `Long`, e `Long` é um objeto. Compare dois `Long` com `equals`, não com `==`: o `==` compara se são o mesmo objeto na memória, e isso pode dar `false` para dois números iguais.

## Para pensar (traga para a aula)

A turma não existe como entidade: nada impede um aluno de ser cadastrado na turma 999, que ninguém criou. E se a turma tivesse nome, professor e sala, onde esses dados ficariam? O [módulo 13 — Relacionamentos entre entidades](../../modulo-13-relacionamentos/) responde.

## Desafio extra (opcional)

Acrescente `GET /turmas/{turmaId}/alunos/{alunoId}/colegas`: os outros alunos da mesma turma, sem o próprio aluno.
