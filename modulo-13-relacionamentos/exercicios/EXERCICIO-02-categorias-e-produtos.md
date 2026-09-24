# Exercício 02 — Categorias e produtos (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h30 | `@ManyToOne`, `@OneToMany(mappedBy)`, `@JsonIgnoreProperties`, busca do pai antes de salvar |

## Objetivo

Montar do zero o relacionamento categoria e produto numa lojinha menor que o exemplo, sem copiar o `ProdutoController` do módulo. A diferença de propósito: aqui a **categoria mostra os seus produtos** quando é buscada, então o `@JsonIgnore` do exemplo não serve. Você vai cortar o JSON infinito com `@JsonIgnoreProperties`, dos dois lados.

## Requisitos

Gere um projeto no Initializr com `Artifact = lojinha` e as dependências **Spring Web**, **Spring Data JPA**, **Validation** e **H2 Database** (e acrescente o `spring-boot-h2console` no `pom.xml`, como no exemplo). Banco `jdbc:h2:mem:lojinha`.

### Classe Categoria (pacote `model`)

- `id` (Long, gerado pelo banco)
- `nome` (String), obrigatório: `"o nome da categoria e obrigatorio"`
- `produtos` (List de Produto), o lado `@OneToMany(mappedBy)`. **Sai** na resposta de `GET /categorias/{id}`, mas cada produto da lista aparece **sem** a categoria. Não **entra** no `POST /categorias`
- Só o construtor vazio

### Classe Produto (pacote `model`)

- `id` (Long, gerado pelo banco, sai na resposta mas não entra)
- `nome` (String), obrigatório: `"o nome e obrigatorio"`
- `preco` (Double), obrigatório e maior ou igual a zero
- `categoria` (Categoria), obrigatória: `"a categoria e obrigatoria"`. Na resposta, aparece com `id` e `nome`, sem a lista de produtos
- Só o construtor vazio

### Repositories (pacote `repository`)

- `CategoriaRepository` e `ProdutoRepository`, os dois com `JpaRepository`

### Pacote `exception`

- `RecursoNaoEncontradoException` e `ErroResposta` como no módulo 12
- `GlobalExceptionHandler` tratando só dois casos: `RecursoNaoEncontradoException` → `404` e `MethodArgumentNotValidException` → `400` com os `campos`

### Controllers (pacote `controller`)

| Verbo e rota | Sucesso | Erros |
| --- | --- | --- |
| `GET /categorias` | `200` | |
| `GET /categorias/{id}` | `200` com a lista de produtos | `404` |
| `POST /categorias` | `201` + `Location` | `400` |
| `GET /produtos` | `200` | |
| `GET /produtos/{id}` | `200` com a categoria | `404` |
| `POST /produtos` (corpo com `"categoria": {"id": 1}`) | `201` + `Location` | `400` (campos, ou categoria sem id), `404` (categoria inexistente) |

### data.sql

- Categorias `Bebidas` (1) e `Salgados` (2)
- Produtos `Suco de laranja` 8.0 e `Refrigerante` 6.0 na categoria 1; `Coxinha` 7.5 e `Pastel` 9.0 na categoria 2

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/lojinha/
  LojinhaApplication.java
  model/
    Categoria.java
    Produto.java
  repository/
    CategoriaRepository.java
    ProdutoRepository.java
  exception/
    ErroResposta.java
    GlobalExceptionHandler.java
    RecursoNaoEncontradoException.java
  controller/
    CategoriaController.java
    ProdutoController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/categorias/1
```

Resposta esperada:

```text
200 OK

{"id":1,"nome":"Bebidas","produtos":[{"id":1,"nome":"Suco de laranja","preco":8.0},{"id":2,"nome":"Refrigerante","preco":6.0}]}
```

```http
GET http://localhost:8080/produtos/3
```

Resposta esperada:

```text
200 OK

{"categoria":{"id":2,"nome":"Salgados"},"id":3,"nome":"Coxinha","preco":7.5}
```

```http
POST http://localhost:8080/produtos
Content-Type: application/json

{ "nome": "Agua", "preco": 4.0, "categoria": { "id": 1 } }
```

Resposta esperada:

```text
201 Created
Location: /produtos/5

{"categoria":{"id":1,"nome":"Bebidas"},"id":5,"nome":"Agua","preco":4.0}
```

Com `"categoria": { "id": 99 }`, a resposta deve ser `404` com `"mensagem": "categoria com id 99 nao existe"`. Sem o campo `categoria`, `400` com `"campos": {"categoria": "a categoria e obrigatoria"}`.

## Critérios de aceitação

- [ ] Nenhuma resposta entra em ciclo, e nenhuma entidade usa `@JsonIgnore` para cortá-lo
- [ ] `GET /categorias/{id}` mostra os produtos; `GET /produtos/{id}` mostra a categoria sem a lista
- [ ] O `POST /produtos` busca a categoria no Repository antes de salvar, e a resposta traz o `nome` da categoria preenchido
- [ ] Mandar `"produtos"` no `POST /categorias` não tem efeito nenhum
- [ ] `requisicoes.http` cobre as seis rotas e os casos de `400` e `404`

## Dica

`@JsonIgnoreProperties("x")` em cima de um atributo quer dizer: "quando escrever este atributo, pule a propriedade `x` dele". Pergunte-se, para cada lado, qual propriedade do **outro** lado faria o ciclo recomeçar.

## Desafio extra (opcional)

Acrescente `DELETE /categorias/{id}`, respondendo `409` quando a categoria ainda tiver produtos. Quantos arquivos você precisou abrir?

## Para pensar (traga para a aula)

Agora `GET /categorias` traz todas as categorias com todos os produtos de cada uma. Com 50 categorias e 10 mil produtos, isso é um problema? E se uma tela quisesse só os nomes das categorias, e outra quisesse as categorias com os produtos, dá para atender as duas com anotações na entidade?
