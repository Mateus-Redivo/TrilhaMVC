# Exercício 02 — Validando o catálogo (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | `spring-boot-starter-validation`, anotações na entidade, `@Valid`, PATCH sem `@Valid` |

## Objetivo

Tirar do `FilmeController` todos os `if`s que conferem o corpo do POST e do PUT, levando as regras para a entidade `Filme`. No fim, as regras de um filme ficam escritas num lugar só, e o catálogo passa a conferir campos que antes ninguém conferia.

## Código de partida

O seu catálogo de filmes do módulo 10: de preferência o do exercício 03 (filtros combinados), ou o do exercício 02. Se não tiver nenhum dos dois funcionando, parta do gabarito `gabaritos/modulo-10/ex03-filtros-combinados`. Ele já tem a entidade `Filme` (`titulo`, `diretor`, `anoLancamento`, `duracaoMinutos`, `genero`), o CRUD completo e os filtros.

## Requisitos

### pom.xml

- Acrescente `spring-boot-starter-validation`, logo depois do `spring-boot-starter-data-jpa`.

### Classe Filme (pacote `model`)

Cada atributo ganha as anotações que garantem as regras abaixo. As mensagens são exatamente estas (sem acento, porque saem no JSON e no texto das respostas):

| Atributo | Regra | Mensagem(ns) |
| --- | --- | --- |
| `titulo` | Obrigatório, sem ser só espaços; no máximo 150 caracteres | `o titulo e obrigatorio` / `o titulo deve ter no maximo 150 caracteres` |
| `diretor` | Obrigatório, sem ser só espaços; no máximo 100 caracteres | `o diretor e obrigatorio` / `o diretor deve ter no maximo 100 caracteres` |
| `anoLancamento` | Obrigatório; 1888 ou depois (o ano do filme mais antigo que se conhece) | `o ano de lancamento e obrigatorio` / `o ano de lancamento deve ser 1888 ou depois` |
| `duracaoMinutos` | Obrigatória; maior que zero | `a duracao e obrigatoria` / `a duracao deve ser maior que zero` |
| `genero` | Obrigatório, sem ser só espaços; no máximo 30 caracteres | `o genero e obrigatorio` / `o genero deve ter no maximo 30 caracteres` |

### Classe FilmeController (pacote `controller`)

- `POST /filmes` e `PUT /filmes/{id}`: `@Valid` no corpo e **nenhum** `if` de validação do corpo. Os dois passam a devolver `ResponseEntity<Filme>` (não precisam mais do `?`, porque não devolvem mais texto de erro).
- `PATCH /filmes/{id}`: **sem** `@Valid`. Confere à mão cada campo que vier, com a mesma mensagem da tabela, prefixada com `Erro: ` (por exemplo, `Erro: a duracao deve ser maior que zero`). Campo ausente não é erro.
- `GET /filmes/lancados-entre`: o `if` de `inicio > fim` **fica**. Explique num comentário por que ele não virou anotação.
- As outras rotas não mudam.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/filmes/
  FilmesApplication.java
  model/
    Filme.java
  repository/
    FilmeRepository.java
  controller/
    FilmeController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

Com a API recém-iniciada (8 filmes no `data.sql`):

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{ "titulo": "O Auto da Compadecida", "diretor": "Guel Arraes", "anoLancamento": 2000, "duracaoMinutos": 104, "genero": "Comedia" }
```

Resposta esperada:

```text
201 Created

{"anoLancamento":2000,"diretor":"Guel Arraes","duracaoMinutos":104,"genero":"Comedia","id":9,"titulo":"O Auto da Compadecida"}
```

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{ "titulo": "Filme Sem Ano", "diretor": "Alguem", "duracaoMinutos": 90, "genero": "Drama" }
```

Resposta esperada (e, no terminal, uma linha com `on field 'anoLancamento'` e `o ano de lancamento e obrigatorio`):

```text
400 Bad Request

{"timestamp":"...","status":400,"error":"Bad Request","path":"/filmes"}
```

```http
PATCH http://localhost:8080/filmes/9
Content-Type: application/json

{ "duracaoMinutos": 0 }
```

Resposta esperada:

```text
400 Bad Request

Erro: a duracao deve ser maior que zero
```

```http
PATCH http://localhost:8080/filmes/9
Content-Type: application/json

{ "genero": "Comedia" }
```

Resposta esperada: `200 OK` com o filme 9 inteiro (os campos que não vieram continuam como estavam).

## Critérios de aceitação

- [ ] Nenhum `if` de validação do corpo no POST e no PUT
- [ ] Cada uma das regras da tabela recusada com `400` num POST (teste uma por vez)
- [ ] Um POST sem `diretor`, que antes passava, agora é recusado
- [ ] O PATCH com um campo só funciona, e o PATCH com valor inválido responde `400` com a mensagem em texto
- [ ] Um PUT inválido para um id inexistente responde `400` (e você sabe explicar por que não `404`)
- [ ] `requisicoes.http` com um caso de erro para cada regra da tabela

## Dica

Comece pela entidade e só depois apague os `if`s. Para cada atributo, pergunte "precisa vir?" (uma `@Not...`) e "se veio, o valor faz sentido?" (uma anotação de valor).

## Desafio extra (opcional)

Coloque um filme com título de 151 caracteres direto no `data.sql` e suba a API. Ela sobe? A regra do `@Size` vale para o `data.sql`? Explique o que você viu.
