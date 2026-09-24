# Exercício 03 — Biblioteca em pacotes (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | pacotes, regra das setas, `@Repository`, injeção de dependência pelo construtor |

## Objetivo

Montar do zero uma API de livros com os três papéis separados, e provar com requisições (e com o terminal) que dois Controllers diferentes enxergam os mesmos dados porque recebem o mesmo Repository. Não há código de partida: você decide cada linha.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = biblioteca` e a dependência **Spring Web**. Os dados ficam em memória, numa lista, como no exemplo do módulo.

### Classe Livro (pacote `model`)

- Atributos `id` (Long), `titulo` (String), `autor` (String), `anoPublicacao` (int), com getters e setters
- Construtor vazio
- Nenhum `import` de outro pacote do projeto

### Classe LivroRepository (pacote `repository`)

- Anotada com `@Repository`
- É a única classe que conhece a lista de livros
- Construtor sem parâmetros que imprime `LivroRepository criado pelo Spring`
- Métodos `listarTodos()`, `buscarPorId(long id)` (devolve `null` quando não acha), `salvar(Livro livro)` (gera o id: 1, 2, 3...) e `contar()`
- Um método que conte quantos livros foram publicados antes de um ano recebido como parâmetro (o nome é com você)

### Classe LivroController (pacote `controller`)

- Prefixo `/livros`, recebe o `LivroRepository` pelo construtor
- `GET /livros`: lista todos
- `GET /livros/{id}`: devolve o livro ou `404`
- `POST /livros`: cadastra e devolve o livro com o id. Responde `400` com uma mensagem de texto quando:
  - o título está vazio ou ausente: `Erro: o titulo e obrigatorio`
  - o autor está vazio ou ausente: `Erro: o autor e obrigatorio`
  - o ano é menor ou igual a zero: `Erro: o ano de publicacao deve ser maior que zero`

### Classe EstatisticaController (pacote `controller`)

- Prefixo `/estatisticas`, recebe o **mesmo** `LivroRepository` pelo construtor
- `GET /estatisticas/total-de-livros`: responde o texto `Total de livros: N`
- `GET /estatisticas/total-antes-de-2000`: responde o texto `Livros publicados antes de 2000: N`
- Não conhece a lista e não dá `new` em nada do projeto

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/biblioteca/
  BibliotecaApplication.java
  model/
    Livro.java
  repository/
    LivroRepository.java
  controller/
    LivroController.java
    EstatisticaController.java
requisicoes.http
```

## Roteiro de teste

Com a API recém-iniciada, cadastre três livros:

```http
POST http://localhost:8080/livros
Content-Type: application/json

{ "titulo": "Dom Casmurro", "autor": "Machado de Assis", "anoPublicacao": 1899 }
```

Resposta esperada:

```text
200 OK

{"anoPublicacao":1899,"autor":"Machado de Assis","id":1,"titulo":"Dom Casmurro"}
```

Cadastre também `O Alquimista` (Paulo Coelho, 1988) e `Torto Arado` (Itamar Vieira Junior, 2019). Depois:

```http
GET http://localhost:8080/estatisticas/total-antes-de-2000
```

Resposta esperada:

```text
200 OK

Livros publicados antes de 2000: 2
```

E um cadastro inválido:

```http
POST http://localhost:8080/livros
Content-Type: application/json

{ "titulo": "Sem Autor", "anoPublicacao": 2020 }
```

Resposta esperada:

```text
400 Bad Request

Erro: o autor e obrigatorio
```

## Critérios de aceitação

- [ ] A linha `LivroRepository criado pelo Spring` aparece **uma** vez no terminal
- [ ] `GET /estatisticas/total-de-livros` responde `Total de livros: 3` depois dos três cadastros
- [ ] Nenhum `new LivroRepository()` no projeto
- [ ] Os `import` respeitam a regra das setas: `model` não importa nada do projeto; `repository` importa só `model`
- [ ] A contagem "antes de 2000" não percorre a lista dentro de um Controller
- [ ] `requisicoes.http` entregue cobrindo as cinco rotas, os três erros de validação e um `404`

## Dica

Comece pelo `Livro` e suba em direção ao Controller, na ordem das setas ao contrário: primeiro quem não conhece ninguém, por último quem conhece todo mundo. Assim cada classe nova já encontra pronto tudo de que precisa.

## Para pensar (traga para a aula)

Para contar os livros antes de 2000, o Repository percorre a lista inteira. Com dez livros, tudo bem. E com um milhão? Pense em quem deveria fazer essa contagem num sistema com banco de dados. Os módulos 04 e 10 voltam a essa pergunta.

## Desafio extra (opcional)

Adicione `GET /estatisticas/total-do-autor/{autor}`, que responde quantos livros o autor tem. Onde mora o laço que conta? Em quantas classes você mexeu?
