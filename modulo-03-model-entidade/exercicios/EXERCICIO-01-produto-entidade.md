# Exercício 01 — Produto entidade (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | `@Entity`, `@Id`, `@GeneratedValue`, `@Column`, `Double` × `double`, console do H2 |

## Objetivo

Refazer, com as próprias mãos, a transformação do módulo: pegar o `Produto` do módulo 01, que só existia na memória, e transformá-lo numa entidade com tabela no banco. De quebra, você acrescenta um atributo novo e vê a coluna nascer.

## Código de partida

Copie a pasta [versao-mvc do módulo 01](../../modulo-01-por-que-arquitetura/exemplo/versao-mvc/) para a sua pasta de soluções. É dela que você parte: `Produto` com `double preco`, `ProdutoRepository` com lista e `ProdutoController` com três rotas.

## Requisitos

### pom.xml

- Acrescente as três dependências do módulo: `spring-boot-starter-data-jpa`, `spring-boot-h2console` e `com.h2database:h2` (com `<scope>runtime</scope>`)

### application.properties

- Banco H2 em memória chamado `loja`, console ligado e SQL aparecendo no log

### Classe Produto (pacote `model`)

- Vira entidade, com `id` gerado pelo banco
- `nome`: coluna obrigatória, com no máximo 100 caracteres
- `preco`: passa de `double` para `Double`
- **Novo** atributo `estoque` (Integer), opcional, com getter e setter
- Construtor vazio; `getPrecoPix()` continua existindo e não pode lançar exceção quando o preço for `null`

### Classe ProdutoController (pacote `controller`)

- `POST /produtos` recusa com `400` o preço ausente ou negativo, com a mensagem `Erro: o preco e obrigatorio e deve ser maior ou igual a zero`
- O resto continua igual

### Classe ProdutoRepository (pacote `repository`)

- Não mexa. Ela continua com a lista, como no exemplo do módulo.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/loja/
  LojaApplication.java
  model/
    Produto.java
  repository/
    ProdutoRepository.java
  controller/
    ProdutoController.java
src/main/resources/
  application.properties
requisicoes.http
```

## Roteiro de teste

```http
POST http://localhost:8080/produtos
Content-Type: application/json

{ "nome": "Teclado", "preco": 150.0, "estoque": 10 }
```

Resposta esperada:

```text
200 OK

{"estoque":10,"id":1,"nome":"Teclado","preco":150.0,"precoPix":135.0}
```

```http
POST http://localhost:8080/produtos
Content-Type: application/json

{ "nome": "Mouse" }
```

Resposta esperada:

```text
400 Bad Request

Erro: o preco e obrigatorio e deve ser maior ou igual a zero
```

Depois, no console do H2 (`http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:loja`, usuário `sa`, senha em branco):

```sql
SELECT * FROM PRODUTO;
INSERT INTO PRODUTO (NOME, PRECO) VALUES ('Cadeira', 500.0);
SELECT * FROM PRODUTO;
```

Resultado esperado: o primeiro `SELECT` volta vazio; o `INSERT` funciona mesmo sem `ESTOQUE`; o segundo `SELECT` mostra a Cadeira com `ESTOQUE` em `NULL`.

## Perguntas

**a)** Copie do log a linha `Hibernate: create table produto (...)`. Qual trecho dela veio do atributo `estoque`? E qual veio do `@Column` do `nome`?

**b)** Depois do `POST` do Teclado, por que o primeiro `SELECT` voltou vazio?

**c)** Se você tivesse mantido `double preco`, o que o `POST` do Mouse teria respondido? Por quê?

## Critérios de aceitação

- [ ] A API sobe sem erro e o log mostra o `create table produto`
- [ ] As duas requisições do roteiro respondem exatamente como o esperado
- [ ] A tabela `PRODUTO` aparece no console, com as colunas `ESTOQUE`, `ID`, `NOME` e `PRECO`
- [ ] O `ProdutoRepository` não foi alterado
- [ ] Perguntas (a), (b) e (c) respondidas

## Dica

Faça uma mudança de cada vez e suba a API depois de cada uma: primeiro o `pom.xml` e o `application.properties` (a API deve subir igual a antes), depois as anotações (a tabela deve aparecer no log), por último o `Double` e o `estoque`. Se algo quebrar, você sabe exatamente qual passo foi.
