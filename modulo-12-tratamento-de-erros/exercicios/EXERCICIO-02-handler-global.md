# Exercício 02 — Handler global (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h30 | exceções personalizadas, `orElseThrow`, `@RestControllerAdvice`, `@ExceptionHandler`, formato único de erro, `409` |

## Objetivo

Levar para o catálogo de filmes tudo o que o exemplo fez com a loja: nenhuma resposta de erro montada no Controller, todas as exceções tratadas num `GlobalExceptionHandler` e todo erro saindo no mesmo formato. No caminho, o catálogo ganha a primeira regra de negócio dele.

## Código de partida

O seu catálogo de filmes do exercício 02 do módulo 11 (validando o catálogo). Se ele não estiver funcionando, parta do gabarito `gabaritos/modulo-11/ex02-validando-o-catalogo`.

## Requisitos

### Pacote `exception`

Crie o pacote com as classes abaixo. Os nomes e as mensagens são exatamente estes (sem acento, porque saem no JSON).

- `RecursoNaoEncontradoException` (estende `RuntimeException`): construtor `(String recurso, Long id)` que gera a mensagem `filme 99 nao encontrado`.
- `RegraDeNegocioException` (estende `RuntimeException`): construtor `(String mensagem)`.
- `CampoInvalidoException` (estende `RuntimeException`): construtor `(String campo, String mensagem)` e um `getCampo()`.
- `ErroResposta`: `status` (`int`), `mensagem` (`String`), `campos` (`Map<String, String>`, não aparece no JSON quando é nulo) e `momento` (`LocalDateTime` com o instante do erro, formato `dd/MM/yyyy HH:mm:ss`). Só o construtor vazio.
- `GlobalExceptionHandler`, com um handler para cada linha:

| Exceção | Status | `mensagem` | `campos` |
| --- | --- | --- | --- |
| `RecursoNaoEncontradoException` | `404` | a da exceção | não |
| `RegraDeNegocioException` | `409` | a da exceção | não |
| `CampoInvalidoException` | `400` | `dados invalidos` | o campo e a mensagem da exceção |
| `MethodArgumentNotValidException` | `400` | `dados invalidos` | todos os campos reprovados pelo `@Valid`, em ordem alfabética |
| `HttpMessageNotReadableException` | `400` | `corpo da requisicao invalido` | não |
| `MethodArgumentTypeMismatchException` | `400` | `valor invalido para o parametro ` + o nome do parâmetro | não |
| `MissingServletRequestParameterException` | `400` | `parametro obrigatorio ausente: ` + o nome do parâmetro | não |
| `HttpMediaTypeNotSupportedException` | `415` | `tipo de conteudo nao suportado, envie application/json` | não |
| `NoResourceFoundException` | `404` | `rota nao encontrada` | não |
| `HttpRequestMethodNotSupportedException` | `405` | `metodo ` + o método + ` nao permitido nesta rota` | não |
| `Exception` | `500` | `erro interno, tente novamente mais tarde` | não, e o erro vai para o log |

### A regra de negócio nova

O catálogo não pode ter dois filmes com o **mesmo título e o mesmo ano** (sem diferenciar maiúsculas). O mesmo título em outro ano é permitido, porque refilmagens existem. No `POST /filmes`, um filme repetido é recusado com `409` e a mensagem `ja existe o filme <titulo> de <ano>`. Crie no `FilmeRepository` o query method que responde "já existe?".

### Classe FilmeController

- Nenhum `try/catch`, nenhum `ResponseEntity.badRequest()` e nenhum `ResponseEntity.notFound()`.
- `GET /filmes/{id}`, `GET /filmes/{id}/duracao-formatada`, `PUT` e `PATCH`: filme inexistente lança `RecursoNaoEncontradoException` com `orElseThrow`.
- Os métodos que respondem `200` devolvem o tipo direto (`Filme`, `List<Filme>`, `String`). Só o POST (`201`) e o DELETE (`204`) continuam com `ResponseEntity`.
- `PATCH`: os `if`s continuam, mas agora lançam `CampoInvalidoException` com o nome do campo e a mesma mensagem do módulo 11, sem o prefixo `Erro: `.
- `GET /filmes/lancados-entre`: início depois do fim lança `CampoInvalidoException` para o campo `inicio`, com a mensagem `o inicio deve ser menor ou igual ao fim`.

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
  exception/
    CampoInvalidoException.java
    ErroResposta.java
    GlobalExceptionHandler.java
    RecursoNaoEncontradoException.java
    RegraDeNegocioException.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

Com a API recém-iniciada (8 filmes no `data.sql`; o filme 1 é "Cidade de Deus", de 2002):

```http
GET http://localhost:8080/filmes/99
```

Resposta esperada:

```text
404 Not Found

{"mensagem":"filme 99 nao encontrado","momento":"23/09/2026 23:41:05","status":404}
```

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{ "titulo": "cidade de deus", "diretor": "Outro Diretor", "anoLancamento": 2002, "duracaoMinutos": 100, "genero": "Drama" }
```

Resposta esperada:

```text
409 Conflict

{"mensagem":"ja existe o filme cidade de deus de 2002","momento":"23/09/2026 23:41:05","status":409}
```

O mesmo corpo com `"anoLancamento": 2030` responde `201 Created`.

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{ "titulo": "", "diretor": "Alguem", "anoLancamento": 1500, "duracaoMinutos": 0, "genero": "Drama" }
```

Resposta esperada:

```text
400 Bad Request

{"campos":{"anoLancamento":"o ano de lancamento deve ser 1888 ou depois","duracaoMinutos":"a duracao deve ser maior que zero","titulo":"o titulo e obrigatorio"},"mensagem":"dados invalidos","momento":"23/09/2026 23:41:05","status":400}
```

```http
PATCH http://localhost:8080/filmes/1
Content-Type: application/json

{ "duracaoMinutos": 0 }
```

Resposta esperada (o mesmo formato do erro de `@Valid`):

```text
400 Bad Request

{"campos":{"duracaoMinutos":"a duracao deve ser maior que zero"},"mensagem":"dados invalidos","momento":"23/09/2026 23:41:05","status":400}
```

```http
GET http://localhost:8080/filmes/lancados-entre?inicio=2000&fim=1990
```

Resposta esperada:

```text
400 Bad Request

{"campos":{"inicio":"o inicio deve ser menor ou igual ao fim"},"mensagem":"dados invalidos","momento":"23/09/2026 23:41:05","status":400}
```

```http
GET http://localhost:8080/series
```

Resposta esperada:

```text
404 Not Found

{"mensagem":"rota nao encontrada","momento":"23/09/2026 23:41:05","status":404}
```

## Critérios de aceitação

- [ ] Todas as exceções do domínio estendem `RuntimeException`
- [ ] O `FilmeController` não tem `try/catch` nem monta nenhuma resposta de erro
- [ ] Todo erro da API, de qualquer status, sai com `mensagem`, `momento` e `status`, e só os erros de campo têm `campos`
- [ ] Um POST com três campos inválidos devolve os três em `campos`, em ordem alfabética
- [ ] O PATCH inválido e o POST inválido respondem no mesmo formato
- [ ] Filme repetido responde `409`; o mesmo título em outro ano responde `201`
- [ ] Rota inexistente responde `404`, e não `500`
- [ ] `requisicoes.http` com pelo menos um caso para cada linha da tabela de handlers (menos a de `Exception`)

## Dica

Escreva o pacote `exception` inteiro antes de mexer no Controller. Depois, troque uma rota por vez e rode o `requisicoes.http` a cada troca: se um erro sair no formato antigo, a rota ainda está montando a resposta sozinha.

## Para pensar (traga para a aula)

A regra do título repetido está no POST. E no PUT? Renomear o filme 2 para "Cidade de Deus", de 2002, passa. Copiar o `if` para o PUT resolve, mas agora a mesma regra mora em dois métodos, e o PATCH seria o terceiro. Onde essa regra deveria morar? O [módulo 14 — Limites do Controller](../../modulo-14-limites-do-controller/) começa por essa pergunta.
