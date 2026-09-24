# Exercício 02 — Catálogo de filmes (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h30 | entidade, `JpaRepository`, POST com 201 e `Location`, GET de lista, GET por id, `Optional` |

## Objetivo

Construir do zero o C e o R de uma API nova, juntando tudo o que você viu dos módulos 03 a 08. Este catálogo de filmes acompanha você até o módulo 12: guarde bem o projeto.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = filmes` e as dependências **Spring Web**, **Spring Data JPA** e **H2 Database**. Acrescente ao `pom.xml` a dependência do console do H2, igual à do exemplo do módulo:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-h2console</artifactId>
</dependency>
```

### application.properties

Igual ao do exemplo, trocando o nome da aplicação para `filmes` e o banco para `jdbc:h2:mem:filmes`.

### Classe Filme (pacote `model`)

Uma entidade com os atributos:

- `id` (Long): gerado pelo banco; o cliente não consegue escolher (sai na resposta, não entra)
- `titulo` (String): coluna obrigatória, até 150 caracteres
- `diretor` (String)
- `anoLancamento` (Integer)
- `duracaoMinutos` (Integer)
- `genero` (String)

Construtor vazio, getters e setters.

### Interface FilmeRepository (pacote `repository`)

Estende `JpaRepository`. Nenhum método a mais.

### Classe FilmeController (pacote `controller`)

- `POST /filmes`: cadastra. Responde `400` com um texto de erro quando o título vier vazio ou nulo, ou quando a duração vier nula ou menor ou igual a zero. Em caso de sucesso, `201` com o cabeçalho `Location` e o filme salvo no corpo.
- `GET /filmes`: lista todos (lista vazia é `200 []`).
- `GET /filmes/{id}`: `200` com o filme ou `404`. Escreva esta busca com `isPresent()` e `get()` (a versão 2 do README). O exercício 03 vai reescrevê-la.

### data.sql

Três filmes iniciais, nesta ordem:

| titulo | diretor | anoLancamento | duracaoMinutos | genero |
| --- | --- | --- | --- | --- |
| Cidade de Deus | Fernando Meirelles | 2002 | 130 | Drama |
| Central do Brasil | Walter Salles | 1998 | 113 | Drama |
| Interestelar | Christopher Nolan | 2014 | 169 | Aventura |

Não esqueça a linha do `application.properties` que faz o `data.sql` rodar depois da criação das tabelas.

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

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{
  "titulo": "Ainda Estou Aqui",
  "diretor": "Walter Salles",
  "anoLancamento": 2024,
  "duracaoMinutos": 137,
  "genero": "Drama"
}
```

Resposta esperada (com o cabeçalho `Location: /filmes/4`):

```text
201 Created

{"anoLancamento":2024,"diretor":"Walter Salles","duracaoMinutos":137,"genero":"Drama","id":4,"titulo":"Ainda Estou Aqui"}
```

```http
GET http://localhost:8080/filmes/99
```

Resposta esperada:

```text
404 Not Found

(sem corpo)
```

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{
  "titulo": "Filme sem duracao"
}
```

Resposta esperada:

```text
400 Bad Request

Erro: a duracao deve ser maior que zero
```

## Critérios de aceitação

- [ ] A API sobe e o `GET /filmes` mostra os três filmes do `data.sql`
- [ ] O POST válido responde `201` com `Location`, e o `GET` nesse endereço encontra o filme
- [ ] Um POST com `"id": 1` no corpo cria um filme novo, sem alterar o filme 1
- [ ] Título vazio, título nulo, duração nula e duração zero respondem `400`
- [ ] O `GET /filmes/{id}` usa `isPresent()`/`get()`, sem `orElse(null)`
- [ ] `requisicoes.http` entregue cobrindo as três rotas e os quatro casos de erro

## Dica

Monte o projeto na ordem das setas: primeiro a entidade (suba a API e veja a tabela no console do H2), depois o Repository, por último o Controller.

## Desafio extra (opcional)

Acrescente `GET /filmes/quantidade`, respondendo o total de filmes cadastrados. Qual método pronto do `JpaRepository` resolve isso?
