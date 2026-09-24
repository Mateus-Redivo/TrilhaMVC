# Exercício 03 — Erros de validação legíveis (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 2h | `GlobalExceptionHandler`, `MethodArgumentNotValidException`, `HttpMessageNotReadableException`, causa de uma exceção, respostas previsíveis |

## Objetivo

O `ErroResposta` do exemplo guarda **uma** mensagem por campo, e o erro de uma data mal escrita sai como um genérico `corpo da requisicao invalido`. Aqui você resolve os dois problemas na API de eventos: todas as falhas de cada campo aparecem, sempre na mesma ordem, e um valor mal escrito é apontado pelo nome do campo.

## Código de partida

O seu projeto de eventos do exercício 03 do módulo 11 (regras cruzadas). Se ele não estiver funcionando, parta do gabarito `gabaritos/modulo-11/ex03-regras-cruzadas`. Ele tem a entidade `Evento` (`nome`, `local`, `dataInicio`, `dataFim` no formato `dd/MM/yyyy`, `vagas`) e a regra do período com `@AssertTrue`.

## O problema

Mude a regra do nome do `Evento` para `@Size(min = 3, max = 100, message = "o nome deve ter entre 3 e 100 caracteres")` e mande um nome vazio. Ele falha em **duas** regras: `@NotBlank` e `@Size`. Com um `Map<String, String>`, como no exemplo do módulo, a segunda mensagem sobrescreve a primeira, e qual das duas sobra muda de uma execução para outra, porque o Spring não garante a ordem dos erros. O cliente vê um erro diferente para a mesma requisição.

E mande `"dataInicio": "2026-12-10"` (o formato americano). O `@Valid` nem chega a rodar: o Jackson não consegue transformar o texto em `LocalDate`, e o cliente recebe só `corpo da requisicao invalido`, sem saber qual campo corrigir.

## Peça nova: a causa de uma exceção

Toda exceção Java pode carregar outra dentro dela, a **causa**, que se obtém com `getCause()`. O `HttpMessageNotReadableException` é o embrulho que o Spring coloca em volta do erro original do Jackson. Quando o problema é um valor que não virou o tipo do atributo (texto num `Integer`, data fora do formato), essa causa é uma `MismatchedInputException`:

```java
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

if (e.getCause() instanceof MismatchedInputException) {
    MismatchedInputException causa = (MismatchedInputException) e.getCause();
    List<JacksonException.Reference> caminho = causa.getPath();   // o caminho até o valor com problema
    String campo = caminho.get(caminho.size() - 1).getPropertyName();   // o último passo é o campo
    Class<?> tipo = causa.getTargetType();                          // o tipo que o Jackson tentava criar
}
```

Repare no pacote: as **anotações** do Jackson continuam em `com.fasterxml.jackson.annotation`, mas as classes do Jackson 3 em si ficam em `tools.jackson`. Quando o JSON está malformado, a causa é outra exceção e não há campo a apontar.

## Requisitos

### Classe Evento (pacote `model`)

- A regra do nome passa a ser a do quadro acima (`@NotBlank` e `@Size(min = 3, max = 100)`). O resto não muda.

### Pacote `exception`

- `RecursoNaoEncontradoException`, como no exercício 02 (`evento 99 nao encontrado`).
- `ErroResposta`: igual à do exemplo, com uma diferença: `campos` é um `Map<String, List<String>>`, uma **lista** de mensagens por campo.
- `GlobalExceptionHandler` com os handlers do exemplo que fazem sentido aqui (`404`, `400` de tipo na URL, `415`, rota inexistente, `405` e `500`), mais estes dois:

| Exceção | O que muda |
| --- | --- |
| `MethodArgumentNotValidException` | Cada campo lista **todas** as mensagens dele. Os campos saem em ordem alfabética, e as mensagens de cada campo também |
| `HttpMessageNotReadableException` | Se a causa é uma `MismatchedInputException` com caminho, responde `400`, `mensagem` `dados invalidos` e o campo em `campos`. A mensagem do campo é `data invalida, use o formato dd/MM/yyyy` quando o tipo de destino é `LocalDate` e `valor em formato invalido` nos outros casos. Qualquer outra causa continua como `corpo da requisicao invalido`, sem `campos` |

### Classe EventoController

- `GET /eventos/{id}` e `PUT /eventos/{id}` lançam `RecursoNaoEncontradoException` com `orElseThrow` e devolvem `Evento` direto.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/eventos/
  EventosApplication.java
  model/
    Evento.java
  repository/
    EventoRepository.java
  controller/
    EventoController.java
  exception/
    ErroResposta.java
    GlobalExceptionHandler.java
    RecursoNaoEncontradoException.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

Com a API recém-iniciada (2 eventos no `data.sql`):

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "", "local": "Quadra", "dataInicio": "01/12/2026", "dataFim": "03/12/2026", "vagas": 300 }
```

Resposta esperada, **sempre** nesta ordem, por mais que você repita:

```text
400 Bad Request

{"campos":{"nome":["o nome deve ter entre 3 e 100 caracteres","o nome e obrigatorio"]},"mensagem":"dados invalidos","momento":"23/09/2026 23:43:49","status":400}
```

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "Ab", "local": " ", "dataInicio": "01/12/2026", "vagas": 0 }
```

Resposta esperada:

```text
400 Bad Request

{"campos":{"dataFim":["a data de fim e obrigatoria"],"local":["o local e obrigatorio"],"nome":["o nome deve ter entre 3 e 100 caracteres"],"vagas":["o numero de vagas deve ser maior que zero"]},"mensagem":"dados invalidos","momento":"23/09/2026 23:43:49","status":400}
```

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "Evento Americano", "local": "Quadra", "dataInicio": "2026-12-10", "dataFim": "12/12/2026", "vagas": 50 }
```

Resposta esperada:

```text
400 Bad Request

{"campos":{"dataInicio":["data invalida, use o formato dd/MM/yyyy"]},"mensagem":"dados invalidos","momento":"23/09/2026 23:43:49","status":400}
```

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "Evento Lotado", "local": "Quadra", "dataInicio": "10/12/2026", "dataFim": "12/12/2026", "vagas": "muitas" }
```

Resposta esperada:

```text
400 Bad Request

{"campos":{"vagas":["valor em formato invalido"]},"mensagem":"dados invalidos","momento":"23/09/2026 23:43:49","status":400}
```

Um JSON sem a `}` final continua respondendo `400` com `"mensagem":"corpo da requisicao invalido"` e sem `campos`.

## Critérios de aceitação

- [ ] Um campo que falha em duas regras mostra as duas mensagens
- [ ] A mesma requisição inválida devolve sempre o mesmo corpo (fora o `momento`), com campos e mensagens em ordem alfabética
- [ ] Data fora do formato e número escrito como texto apontam o campo, com as mensagens do requisito
- [ ] JSON malformado continua respondendo `corpo da requisicao invalido`, sem `campos`
- [ ] Nenhum erro previsível do `requisicoes.http` responde `500`
- [ ] `requisicoes.http` com os casos do roteiro, mais o PUT com data errada e o id inexistente

## Dica

Monte o mapa em duas passadas. Na primeira, percorra os erros e vá juntando as mensagens na lista de cada campo (crie a lista na primeira vez que o campo aparecer). Na segunda, ordene cada lista com `Collections.sort`. O `TreeMap` cuida da ordem dos campos.

## Desafio extra (opcional)

Mande `"dataInicio": "31/02/2027"`. A resposta é `201`, e o evento é gravado com uma data que ninguém digitou. Descubra o que aconteceu e faça a API recusar datas impossíveis. Pista: procure o atributo `lenient` do `@JsonFormat`, que recebe um valor de `OptBoolean`. E a regra do período sai com o campo `periodoValido`, que o cliente nunca mandou. Como você faria o erro aparecer em `dataFim`?
