# Módulo 11 — Validação de entrada

Desde o módulo 01, toda rota que recebe dados começa com uma fila de `if`s: nome vazio, preço ausente, preço negativo. No módulo 10 essa fila já aparecia no POST, no PUT e no PATCH, e bastava esquecer um `if` numa rota nova para um produto inválido chegar ao banco. Aqui as regras ganham um lugar próprio: anotações na entidade, conferidas pelo Spring antes de o método do Controller rodar.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Declarar regras de entrada com `@NotBlank`, `@NotNull`, `@Size`, `@PositiveOrZero` e afins, com mensagens próprias
- [ ] Ativar a validação com `@Valid` e explicar por que o PATCH fica de fora
- [ ] Diferenciar `@NotNull`, `@NotEmpty` e `@NotBlank`
- [ ] Explicar por que validar no cliente não basta

## Pré-requisitos

[Módulo 10](../modulo-10-consultas-derivadas/) concluído: você tem a API da loja com CRUD completo e filtros, e sabe que o PUT substitui o produto inteiro enquanto o PATCH altera só o que veio.

## Conceito

### Os `if`s do módulo 01, e o que há de errado com eles

Onde mora hoje a regra "o preço não pode ser negativo"? No módulo 10, em três métodos. Este é o começo do POST:

```java
@PostMapping
public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
    if (produto.getNome() == null || produto.getNome().isBlank()) {
        return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
    }
    if (produto.getPreco() == null) {
        return ResponseEntity.badRequest().body("Erro: o preco e obrigatorio");
    }
    if (produto.getPreco() < 0) {
        return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
    }
    Produto salvo = repository.save(produto);
    // ...
}
```

O PUT tem os mesmos três `if`s, copiados. O PATCH tem uma variação deles. Os problemas:

- **Repetidos.** Mudou a regra? Você precisa lembrar de todos os lugares.
- **Esquecíveis.** Desde o módulo 07 um custo negativo passa, porque ninguém escreveu o `if` dele. O nome com mais de 100 letras também passa pela API e só estoura no banco, que tem a coluna limitada a 100.
- **No lugar errado.** "Preço não pode ser negativo" é um fato sobre o **produto**, não sobre a rota. Deveria estar escrito junto do produto, uma vez só.

### Validar no cliente não basta

Se o site da loja já recusa preço negativo no formulário, por que a API precisa conferir de novo? Porque a API não sabe quem está do outro lado. Você mesmo passa por cima de qualquer formulário toda vez que roda o `requisicoes.http`. Qualquer pessoa com um Postman faz o mesmo. E ainda existem o app antigo que ninguém atualizou, o bug no front-end e o outro sistema que manda dados para a sua API.

| | Validação no cliente | Validação na API |
| --- | --- | --- |
| Para que serve | Dar resposta rápida a quem está digitando | Proteger os dados do sistema |
| Dá para pular? | Sim, mandando a requisição direto | Não, toda requisição passa por ela |
| É obrigatória? | Não, é conforto | Sim, é segurança |

**Regra de ouro: a API nunca confia no que chega. Tudo que entra pela requisição é conferido no servidor.**

### A dependência `spring-boot-starter-validation`

Pense numa alfândega: toda bagagem que entra no país passa pela esteira, e as regras (o que pode, quanto pode) estão num regulamento escrito, não na cabeça de cada fiscal. A **Bean Validation** é esse regulamento para objetos Java: uma especificação (Jakarta Validation) com anotações que descrevem as regras de cada atributo. Quem faz a fiscalização é uma biblioteca chamada Hibernate Validator. O Spring Boot traz as duas num starter:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

Sem ela no `pom.xml`, as anotações nem existem: `import jakarta.validation.constraints.NotBlank;` não compila.

### Anotações de validação na entidade

As regras ficam nos atributos da entidade, cada uma com a mensagem que deve aparecer quando falhar (sem acento, porque ela sai no JSON):

```java
@NotBlank(message = "o nome e obrigatorio")
@Size(max = 100, message = "o nome deve ter no maximo 100 caracteres")
private String nome;

@NotNull(message = "o preco e obrigatorio")
@PositiveOrZero(message = "o preco deve ser maior ou igual a zero")
private Double preco;

@PositiveOrZero(message = "o custo deve ser maior ou igual a zero")
private Double custo;
```

As anotações mais usadas:

| Anotação | Usada em | Aceita | Recusa |
| --- | --- | --- | --- |
| `@NotNull` | qualquer tipo | qualquer valor presente | `null` |
| `@NotEmpty` | texto, lista | `" "`, `"a"` | `null`, `""` |
| `@NotBlank` | texto | `"a"` | `null`, `""`, `"   "` |
| `@Size(min = 2, max = 100)` | texto, lista | de 2 a 100 caracteres | `"A"`, 101 caracteres |
| `@Min(1)` / `@Max(10)` | números inteiros | de 1 a 10 | `0`, `11` |
| `@Positive` | números | `0.01`, `5` | `0`, `-1` |
| `@PositiveOrZero` | números | `0`, `5` | `-1` |
| `@Email` | texto | `"ana@escola.com"` | `"ana.escola.com"` |
| `@Past` | datas | ontem | hoje, amanhã |
| `@Pattern(regexp = "\\d{5}-\\d{3}")` | texto | `"01310-100"` | `"01310100"` |

Um detalhe que pega todo mundo: **só as três `@Not...` recusam `null`**. Para todas as outras, valor ausente é válido (um preço que não veio não é negativo). Por isso o `preco` tem duas anotações: `@NotNull` responde "veio?" e `@PositiveOrZero` responde "o valor faz sentido?". O `custo` tem só a segunda: pode faltar, mas, se vier, não pode ser negativo.

As três `@Not...` se confundem fácil. A diferença está no que cada uma considera "vazio":

| Valor enviado | `@NotNull` | `@NotEmpty` | `@NotBlank` |
| --- | --- | --- | --- |
| `null` (campo ausente) | recusa | recusa | recusa |
| `""` | aceita | recusa | recusa |
| `"   "` | aceita | aceita | recusa |
| `"Teclado"` | aceita | aceita | aceita |

Para nomes e textos digitados por pessoas, quase sempre a certa é `@NotBlank`.

### `@Valid` no `@RequestBody`

As anotações sozinhas não fazem nada: são o regulamento parado na gaveta. Quem liga a esteira é o `@Valid`, colocado no parâmetro que recebe o corpo:

```java
@PostMapping
public ResponseEntity<Produto> cadastrar(@Valid @RequestBody Produto produto) {
    Produto salvo = repository.save(produto);
    return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
}
```

O diagrama mostra o caminho de uma requisição até o método:

```mermaid
flowchart TD
    A["POST /produtos com JSON"] --> B["Jackson transforma o JSON em Produto"]
    B --> C{"@Valid: todas as anotações<br>do Produto passaram?"}
    C -- "não" --> D["400 Bad Request<br>(o método nem é chamado)"]
    C -- "sim" --> E["cadastrar() roda e salva"]
    E --> F["201 Created"]
```

Repare que a conferência acontece **antes** do método. Duas consequências: os `if`s somem, e um PUT inválido para um id que não existe recebe `400`, não `404`, porque o método que procuraria o id nunca chegou a rodar.

O PUT usa o mesmo `@Valid`, porque também recebe o produto inteiro. O PATCH não pode usar. O corpo de um PATCH traz só o que muda: `{ "preco": 99.0 }` chega com o nome nulo, e o `@NotBlank` recusaria um pedido correto. Por isso o PATCH do exemplo continua conferindo à mão os campos que vieram.

> **Cheiro de código.** As regras do PATCH estão escritas duas vezes: nas anotações e nos `if`s do método `alterar`. Se alguém mudar o limite do nome para 120, precisa lembrar dos dois lugares. O [módulo 12 — Tratamento de erros](../modulo-12-tratamento-de-erros/) dá a esse erro o mesmo formato dos outros; a repetição em si volta a ser discutida no [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/).

Existe ainda uma segunda barreira, que você vai encontrar no "Experimente:". Com o starter de validação no projeto, o Hibernate (a parte do JPA que grava no banco) confere as mesmas anotações antes de cada `INSERT` e `UPDATE`. Se um produto inválido escapar do Controller, a gravação é recusada. O produto não é salvo, mas a resposta vira `500`, como se o erro fosse da API. Conte com o `@Valid`; a segunda barreira é só a rede de segurança.

### A resposta padrão de erro, e por que ela ainda é feia

Mande um POST com o nome em branco. A resposta é esta:

```text
400 Bad Request

{
  "timestamp": "2026-09-22T13:45:10.123Z",
  "status": 400,
  "error": "Bad Request",
  "path": "/produtos"
}
```

O status está certo, mas **qual campo** falhou? A resposta não diz. A sua mensagem `"o nome e obrigatorio"` não aparece em lugar nenhum. Quem usa a API fica adivinhando. (Repare também que os campos não estão em ordem alfabética: esse corpo não vem de uma classe sua, e sim de um mapa montado pelo Spring Boot, que o Jackson escreve na ordem em que foi preenchido.)

A informação existe, mas ficou no terminal, onde só você vê:

```text
WARN ... DefaultHandlerExceptionResolver : Resolved [org.springframework.web.bind.MethodArgumentNotValidException:
Validation failed for argument [0] in public ... cadastrar(...): [Field error in object 'produto' on field 'nome':
rejected value [   ]; ... default message [o nome e obrigatorio]] ]
```

E o PATCH, com seus `if`s, responde com um texto solto (`Erro: o nome e obrigatorio`). Dois formatos diferentes para o mesmo tipo de erro. Levar a mensagem até o cliente, num formato único, é exatamente o trabalho do próximo módulo.

## Exemplo guiado

- [pom.xml](exemplo/pom.xml): a dependência nova, `spring-boot-starter-validation`.
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): as regras de entrada como anotações, com mensagens próprias.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): POST e PUT com `@Valid` e sem `if`s; o PATCH com a checagem manual e o comentário explicando por quê.
- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java) e [data.sql](exemplo/src/main/resources/data.sql): iguais aos do módulo 10.
- [requisicoes.http](exemplo/requisicoes.http): cada regra testada isoladamente, várias de uma vez, e o PATCH parcial.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. No `pom.xml`, ache a dependência nova (está marcada com um comentário).
2. No `Produto`, leia cada anotação e diga em voz alta um valor que ela recusa.
3. No `ProdutoController`, compare `cadastrar` e `atualizar` com os do módulo 10: os `if`s sumiram. Ache o `@Valid` nos dois.
4. Leia o `alterar` (PATCH) e o comentário acima dele. Explique com suas palavras por que ele não tem `@Valid`.
5. Rode o `requisicoes.http` de cima para baixo. A cada `400` do POST, olhe o terminal e ache a linha `Field error in object 'produto' on field ...`.

Experimente: tire o `@Valid` do `cadastrar`, reinicie e mande o POST com o nome só de espaços. A resposta não é `400` nem `201`. Qual é? O produto foi gravado (confira com `GET /produtos`)? Procure no terminal quem barrou o produto e descubra o motivo antes de ler "Erros comuns". Depois desfaça, apague a dependência de validação do `pom.xml` e tente compilar.

## Exercícios

1. [EXERCICIO-01-anotacao-certa.md](exercicios/EXERCICIO-01-anotacao-certa.md) (fixação): escolher a anotação certa para cada regra.
2. [EXERCICIO-02-validando-o-catalogo.md](exercicios/EXERCICIO-02-validando-o-catalogo.md) (aplicação): trocar todos os `if`s de validação do catálogo de filmes por anotações.
3. [EXERCICIO-03-regras-cruzadas.md](exercicios/EXERCICIO-03-regras-cruzadas.md) (desafio): uma regra que depende de dois campos, com `@AssertTrue`.

## Auto-avaliação

- [ ] Sei explicar por que validar no cliente não protege a API
- [ ] Sei dizer o que `@NotNull`, `@NotEmpty` e `@NotBlank` fazem com `""` e com `"   "`
- [ ] Sei explicar por que o `preco` precisa de `@NotNull` além de `@PositiveOrZero`
- [ ] Sei explicar por que o PATCH não usa `@Valid`
- [ ] Rodei o `requisicoes.http` e achei no terminal o campo que falhou em cada `400`
- [ ] Tirei o `@Valid` e sei explicar a resposta que apareceu

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| `500` num POST inválido, e o terminal mostra `ConstraintViolationException: Validation failed for classes [...Produto] during persist time` | Faltou o `@Valid` no parâmetro. O Controller não conferiu nada, e quem barrou foi o Hibernate na hora do `INSERT`. Coloque `@Valid` antes do `@RequestBody` |
| `package jakarta.validation.constraints does not exist` | Falta o `spring-boot-starter-validation` no `pom.xml` |
| Preço ausente passa, mesmo com `@PositiveOrZero` | Só as anotações `@Not...` recusam `null`. Junte `@NotNull` |
| Nome `"   "` passa, mesmo com `@NotNull` ou `@NotEmpty` | Espaços contam como texto para essas duas. Use `@NotBlank` |
| PATCH com um campo só responde `400` | Alguém colocou `@Valid` no PATCH. Corpo parcial sempre reprova nas regras de campo obrigatório |
| `400` sem dizer qual campo falhou | É o corpo padrão do Spring. O detalhe está no terminal (`Field error in object ...`); o módulo 12 leva a mensagem até o cliente |

---

Anterior: [Módulo 10](../modulo-10-consultas-derivadas/) | Próximo: [Módulo 12 — Tratamento de erros](../modulo-12-tratamento-de-erros/)
