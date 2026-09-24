# Exercício 01 — Trocando o Repository (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 45 min | `@Entity`, `JpaRepository`, `findAll`, `findById`, `save`, `count` |

## Objetivo

Sentir na prática a promessa da regra das setas: trocar o lugar onde os dados ficam mexendo só no Model. Você vai pegar a biblioteca do módulo 02, que guardava livros numa lista, e ligá-la ao banco com o Spring Data.

## Código de partida

Use a sua solução do [exercício 03 do módulo 02](../../modulo-02-separacao-de-responsabilidades/exercicios/EXERCICIO-03-biblioteca-em-pacotes.md) (se ela não ficou pronta, use o gabarito dela). Faça uma cópia antes de mexer: a versão em memória serve de comparação.

## Requisitos

### pom.xml e application.properties

- As mesmas dependências do exemplo do módulo
- Banco H2 em memória chamado `biblioteca`, console ligado e SQL no log

### Classe Livro (pacote `model`)

- Vira entidade, com `id` gerado pelo banco
- `titulo` e `autor`: colunas obrigatórias
- `anoPublicacao`: passa de `int` para `Integer`
- Construtor vazio continua existindo

### Interface LivroRepository (pacote `repository`)

- Vira uma interface que estende `JpaRepository`
- A lista, o `proximoId`, o construtor com `System.out.println` e todos os métodos escritos à mão somem

### Classe LivroController (pacote `controller`)

- Mesmas rotas e mesmas respostas de antes, agora usando `findAll`, `findById` e `save`
- O `POST` descarta qualquer `id` que venha no JSON antes de salvar
- A validação do ano passa a recusar também o ano ausente (`null`), com a mesma mensagem

### Classe EstatisticaController (pacote `controller`)

- `GET /estatisticas/total-de-livros` passa a usar `count()`
- A rota `GET /estatisticas/total-antes-de-2000` **sai do projeto por enquanto** (apague ou comente o método). O `JpaRepository` não traz nada pronto para "contar os livros antes de um ano", e escrever essa consulta é assunto do [módulo 10 — Consultas derivadas e filtros](../../modulo-10-consultas-derivadas/)

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/biblioteca/
  BibliotecaApplication.java
  model/
    Livro.java
  repository/
    LivroRepository.java      <- agora uma interface
  controller/
    LivroController.java
    EstatisticaController.java
src/main/resources/
  application.properties
requisicoes.http
```

## Roteiro de teste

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

```http
GET http://localhost:8080/estatisticas/total-de-livros
```

Resposta esperada:

```text
200 OK

Total de livros: 1
```

Por fim, abra o console do H2 (`jdbc:h2:mem:biblioteca`) e rode `SELECT * FROM LIVRO;`. Diferente do módulo 03, o Dom Casmurro está lá.

## Critérios de aceitação

- [ ] Todas as rotas que ficaram respondem como na versão em memória
- [ ] O livro cadastrado pela API aparece no `SELECT` do console
- [ ] `LivroRepository` é uma interface sem nenhum método declarado
- [ ] O `POST` com `"id": 1` no corpo cria um livro novo, sem sobrescrever o livro 1
- [ ] Um `POST` sem `anoPublicacao` responde `400`
- [ ] `requisicoes.http` entregue cobrindo as rotas e os erros

## Dica

Siga as setas de baixo para cima: primeiro o `Livro` (a API deve subir e o log mostrar o `create table livro`), depois o `LivroRepository` (o compilador vai apontar cada chamada antiga nos Controllers), por último os Controllers, trocando `listarTodos` por `findAll` e assim por diante.

## Para pensar (traga para a aula)

O `LivroRepository` perdeu o construtor que imprimia "criado pelo Spring": uma interface não tem construtor. Como você provaria agora que os dois Controllers recebem o mesmo Repository? E por que "pegar a lista do `findAll()` e contar os livros antes de 2000 num laço dentro do `EstatisticaController`" seria um jeito ruim de trazer a rota de volta?
