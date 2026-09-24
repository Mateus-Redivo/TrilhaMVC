# Módulo 12 — Tratamento de erros

A API já recusa dados inválidos, mas quem a usa recebe um formato diferente para cada erro: JSON do Spring num `400`, texto solto noutro `400`, `404` com corpo vazio, e um `500` quando algo escapa. Quem escreve o cliente precisa tratar quatro formatos e ainda adivinhar qual campo falhou. Aqui todos os erros passam por um lugar só e saem com a mesma cara.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Criar exceções personalizadas para os erros do domínio e lançá-las no Controller
- [ ] Centralizar o tratamento com `@RestControllerAdvice` e `@ExceptionHandler`
- [ ] Padronizar o corpo de todo erro da API numa classe só
- [ ] Classificar um erro em entrada, negócio ou inesperado e escolher o status de cada um
- [ ] Garantir que nenhum erro previsível vire `500`

## Pré-requisitos

[Módulo 11](../modulo-11-validacao-de-entrada/) concluído: a loja valida a entrada com Bean Validation, o POST e o PUT usam `@Valid` e o PATCH confere à mão os campos que vieram.

## Conceito

### Os erros que a API já devolve, lado a lado

Como o cliente descobre o que deu errado? Depende do erro. Estas são respostas reais do exemplo do módulo 11:

| Situação | Status | Corpo |
| --- | --- | --- |
| POST com o nome em branco (`@Valid`) | `400` | `{"timestamp":"2026-09-22T13:45:10.123Z","status":400,"error":"Bad Request","path":"/produtos"}` |
| PATCH com preço negativo (`if` manual) | `400` | `Erro: o preco deve ser maior ou igual a zero` (texto, não JSON) |
| GET de um id que não existe | `404` | vazio |
| POST inválido sem o `@Valid` (o "Experimente:" do módulo 11) | `500` | `{"timestamp":"...","status":500,"error":"Internal Server Error","path":"/produtos"}` |

Dois `400` com formatos diferentes, um `404` mudo e um `500` para um erro que era do cliente. E o primeiro `400` nem diz qual campo falhou. O cliente que consome essa API precisa de um `if` para cada formato.

Existe um segundo problema, este dentro do código. Cada método do Controller decide sozinho como responder ao erro: `ResponseEntity.badRequest().body("Erro: ...")` aqui, `ResponseEntity.notFound().build()` ali. Quem escreve uma rota nova escolhe um terceiro jeito.

### Exceção personalizada: `RecursoNaoEncontradoException`

O que o Controller faz quando o produto não existe? Até agora, ele mesmo montava a resposta. A ideia deste módulo é outra: o Controller só **avisa** que algo deu errado, lançando uma exceção, e segue a vida. Outra classe decide o que o cliente recebe.

Para isso, cada erro do domínio ganha uma exceção com nome próprio:

```java
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " nao encontrado");
    }
}
```

Ela estende `RuntimeException`, e por isso é *unchecked*: o compilador não obriga ninguém a declarar `throws` nem a escrever `try/catch`. É o que queremos, porque o Controller não vai tratar a exceção, só lançar.

No Controller, o `Optional` do `findById` ganha um terceiro método, ao lado do `orElse` e do `map` do módulo 08:

```java
@GetMapping("/{id}")
public Produto buscar(@PathVariable Long id) {
    return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
}
```

`orElseThrow` devolve o produto se a caixa estiver cheia; se estiver vazia, lança a exceção que a lambda cria. A lambda não recebe nada, por isso começa com `()`. Repare no tipo de retorno: `Produto`, e não mais `ResponseEntity<Produto>`. Quando um método devolve o objeto direto, o Spring responde `200` com ele no corpo. O `ResponseEntity` só continua onde o sucesso não é `200`, como o `201` do POST e o `204` do DELETE.

O exemplo tem mais duas exceções. `RegraDeNegocioException` é para um pedido bem formado que a loja recusa: um segundo produto com o nome "Teclado". `CampoInvalidoException` é para um campo inválido que o `@Valid` não alcança, como no PATCH.

### `@RestControllerAdvice`: um lugar para todos os erros

Pense no balcão de reclamações de um shopping. Nenhuma loja atende reclamação no próprio caixa: todas encaminham o cliente para o mesmo balcão, que registra tudo no mesmo formulário. O `@RestControllerAdvice` é esse balcão:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }
}
```

`@RestControllerAdvice` diz "os métodos desta classe valem para todos os controllers". `@ExceptionHandler(X.class)` diz "quando qualquer controller lançar X, chame este método". O diagrama mostra o caminho de um `GET /produtos/99`:

```mermaid
sequenceDiagram
    participant C as Cliente
    participant PC as ProdutoController
    participant R as ProdutoRepository
    participant S as Spring
    participant H as GlobalExceptionHandler
    C->>PC: GET /produtos/99
    PC->>R: findById(99)
    R-->>PC: Optional vazio
    PC->>PC: orElseThrow lança RecursoNaoEncontradoException
    PC-->>S: a exceção sobe
    S->>H: procura o @ExceptionHandler dessa exceção
    H-->>C: 404 com o corpo de erro padrão
```

Repare que o Controller nunca volta a ter o controle: a exceção interrompe o método, e quem responde é o handler. Por isso não existe nenhum `try/catch` no Controller.

O mesmo mecanismo pega exceções que o **Spring** lança antes de o seu método rodar: `MethodArgumentNotValidException` (o `@Valid` reprovou), `HttpMessageNotReadableException` (JSON malformado ou `"preco": "abc"`), `MethodArgumentTypeMismatchException` (`/produtos/abc`), `NoResourceFoundException` (rota que não existe). Um handler para cada uma, e todos os erros da API passam pelo balcão.

Quando mais de um handler serve, o Spring escolhe o da exceção **mais específica**. Por isso dá para ter um handler de `Exception`, a mãe de todas, como último recurso: ele só é chamado quando nenhum outro serve.

### Um formato único de erro

Todo handler devolve a mesma classe, `ErroResposta`:

```java
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResposta {
    private int status;
    private String mensagem;
    private Map<String, String> campos;
    private LocalDateTime momento = LocalDateTime.now();
    // getters e setters
}
```

`@JsonInclude(NON_NULL)` tira do JSON os atributos nulos: sem erro de campo, `campos` nem aparece. Agora os mesmos quatro erros da tabela do começo:

```text
POST com o nome em branco, preço e custo negativos:
400 {"campos":{"custo":"o custo deve ser maior ou igual a zero","nome":"o nome e obrigatorio","preco":"o preco deve ser maior ou igual a zero"},"mensagem":"dados invalidos","momento":"23/09/2026 23:32:45","status":400}

PATCH com preço negativo:
400 {"campos":{"preco":"o preco deve ser maior ou igual a zero"},"mensagem":"dados invalidos","momento":"23/09/2026 23:32:45","status":400}

GET /produtos/99:
404 {"mensagem":"produto 99 nao encontrado","momento":"23/09/2026 23:32:45","status":404}

Erro inesperado:
500 {"mensagem":"erro interno, tente novamente mais tarde","momento":"23/09/2026 23:33:24","status":500}
```

O cliente agora lê sempre os mesmos campos. O erro do `@Valid` e o do PATCH manual ficaram idênticos, e o `400` finalmente diz quais campos falharam, todos de uma vez. O handler monta `campos` num `TreeMap`, um mapa que mantém as chaves em ordem alfabética, igual ao resto do JSON.

### Erro de entrada × erro de negócio × erro inesperado

Quem errou? A resposta a essa pergunta escolhe o status:

| | Entrada | Negócio | Inesperado |
| --- | --- | --- | --- |
| Exemplos | nome em branco, JSON quebrado, `/produtos/abc`, parâmetro faltando | produto 99 não existe, nome repetido | bug no código, banco fora do ar |
| Quem detecta | o Spring (`@Valid`, Jackson, conversão de tipo) | o seu código, que lança a exceção | ninguém: ninguém previu |
| Status | `400` (e `415` sem `Content-Type`) | `404` não existe, `409` conflito com o que já existe | `500` |
| Mensagem ao cliente | o que corrigir, campo a campo | qual regra impediu | genérica |
| De quem é a culpa | do cliente | do pedido, diante do estado atual | da API |

Algumas APIs usam `422 Unprocessable Content` para regra de negócio. Esta trilha usa `409 Conflict`, porque as regras daqui são conflitos com dados que já existem (um nome que já está em uso).

O `500` merece cuidado especial. O detalhe técnico (a pilha de chamadas, o nome das classes, às vezes um trecho de SQL) ajuda quem mantém a API e ajuda também quem quer atacá-la. Por isso o handler de `Exception` escreve o detalhe no terminal, com um `Logger` (o jeito profissional de escrever no log, no lugar do `System.out.println`), e devolve ao cliente só uma frase genérica.

**Regra de ouro: nenhum erro previsível vira `500`. Um `500` é a API confessando que não esperava aquilo.**

> **Cheiro de código.** O POST recusa um nome repetido, mas o PUT deixa renomear o Mouse para "Teclado". Copiar o `if` resolveria e espalharia a regra por mais um método. E o PATCH ainda repete, em `if`s, as regras que já estão nas anotações. O [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/) volta a esses dois problemas.

## Exemplo guiado

- [RecursoNaoEncontradoException.java](exemplo/src/main/java/com/trilhamvc/loja/exception/RecursoNaoEncontradoException.java), [RegraDeNegocioException.java](exemplo/src/main/java/com/trilhamvc/loja/exception/RegraDeNegocioException.java) e [CampoInvalidoException.java](exemplo/src/main/java/com/trilhamvc/loja/exception/CampoInvalidoException.java): as exceções do domínio.
- [ErroResposta.java](exemplo/src/main/java/com/trilhamvc/loja/exception/ErroResposta.java): o formato único de erro.
- [GlobalExceptionHandler.java](exemplo/src/main/java/com/trilhamvc/loja/exception/GlobalExceptionHandler.java): o balcão, com um handler por tipo de erro, separados em blocos.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): lança exceções, não tem nenhum `try/catch` e devolve `Produto` direto quando o sucesso é `200`.
- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): ganhou `existsByNomeIgnoreCase`, usado na regra do nome repetido.
- [requisicoes.http](exemplo/requisicoes.http): um caso para cada handler, do `400` ao `415`.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra as três exceções e diga, para cada uma, que status ela deveria gerar.
2. No `GlobalExceptionHandler`, confira seu palpite. Depois leia o bloco "Erros de entrada" e ache o handler de cada linha da tabela do começo do módulo.
3. Leia o método `responder`, no fim do handler: todo erro passa por ele. É isso que garante o formato único.
4. No `ProdutoController`, compare `buscar`, `atualizar` e `remover` com os do módulo 11. Ache os `orElseThrow` e confira que nenhum método monta resposta de erro.
5. Rode o `requisicoes.http` de cima para baixo e repare que todo erro, de qualquer status, tem os mesmos campos.

Experimente: no `GlobalExceptionHandler`, comente a linha `@ExceptionHandler(NoResourceFoundException.class)`, reinicie e faça `GET /nao-existe`. A rota não existe, mas a resposta não é `404`. Qual é, e qual handler respondeu? Procure a linha `Erro inesperado` no terminal e descubra o motivo antes de ler "Erros comuns". Depois desfaça e repita o "Experimente:" do módulo 11: tire o `@Valid` do `cadastrar` e mande um nome só de espaços. Compare a resposta com a daquele módulo. Onde foi parar o detalhe do erro?

## Exercícios

1. [EXERCICIO-01-mapa-de-erros.md](exercicios/EXERCICIO-01-mapa-de-erros.md) (fixação): listar os erros possíveis do catálogo de filmes e o status de cada um.
2. [EXERCICIO-02-handler-global.md](exercicios/EXERCICIO-02-handler-global.md) (aplicação): centralizar os erros do catálogo num `GlobalExceptionHandler`.
3. [EXERCICIO-03-erros-de-validacao-legiveis.md](exercicios/EXERCICIO-03-erros-de-validacao-legiveis.md) (desafio): um formato de erro que mostra todas as falhas de cada campo e explica datas e números mal escritos.

## Auto-avaliação

- [ ] Sei explicar por que as exceções do domínio estendem `RuntimeException`
- [ ] Sei desenhar o caminho de uma exceção, do `orElseThrow` até a resposta
- [ ] Sei dizer por que o Controller deste módulo não tem nenhum `try/catch`
- [ ] Sei classificar um erro em entrada, negócio ou inesperado e dar o status de cada um
- [ ] Sei explicar por que o `500` não mostra o detalhe técnico ao cliente
- [ ] Comentei o handler de `NoResourceFoundException` e sei explicar o `500` que apareceu

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| Rota inexistente responde `500` com `"erro interno, tente novamente mais tarde"` | Falta o handler de `NoResourceFoundException`. Sem ele, a exceção da rota inexistente cai no handler de `Exception`. O terminal mostra `No static resource nao-existe` |
| Os erros continuam no formato do Spring (`{"timestamp":...,"status":500,"error":"Internal Server Error",...}`), mesmo com o handler escrito | Faltou o `@RestControllerAdvice` na classe, e o Spring ignora os métodos dela. Confira também se a classe está dentro do pacote base (`com.trilhamvc.loja`) |
| A API não sobe: `IllegalStateException: Ambiguous @ExceptionHandler method mapped for [...RecursoNaoEncontradoException...]` | Dois métodos com `@ExceptionHandler` para a mesma exceção. Deixe um só |
| `unreported exception RecursoNaoEncontradoException; must be caught or declared to be thrown` | A exceção estende `Exception` (checked). Faça ela estender `RuntimeException` |
| `"campos": null` em todo erro | Faltou o `@JsonInclude(JsonInclude.Include.NON_NULL)` na `ErroResposta` |
| A resposta de `500` mostra o nome de uma classe Java ou um trecho de SQL | O handler de `Exception` devolve `e.getMessage()` ao cliente. Registre o detalhe no log e responda uma mensagem genérica |

---

Anterior: [Módulo 11](../modulo-11-validacao-de-entrada/) | Próximo: [Módulo 13 — Relacionamentos entre entidades](../modulo-13-relacionamentos/)
