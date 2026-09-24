# Exercício 03 — Playlist persistente (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | entidade, `JpaRepository`, `data.sql`, regras do Model, onde mora cada código |

## Objetivo

Levar a playlist do módulo 01 para o banco, com dados iniciais e as mesmas respostas de antes. O desafio não está nas anotações: está em decidir para onde vai o código que morava no Repository escrito à mão, agora que ele virou uma interface de uma linha.

## Código de partida

A sua solução do [exercício 03 do módulo 01](../../modulo-01-por-que-arquitetura/exercicios/EXERCICIO-03-separando-a-playlist.md) (ou o gabarito dela): `Musica`, `MusicaRepository` com lista e `MusicaController` com quatro rotas, incluindo `GET /musicas/duracao-total`.

## Requisitos

### Configuração

- As mesmas dependências do exemplo do módulo; banco H2 em memória chamado `playlist`, console ligado, SQL no log, `data.sql` habilitado

### Classe Musica (pacote `model`)

- Entidade com `id` gerado pelo banco, `titulo` (obrigatório, até 150), `artista` (opcional, até 100) e `duracaoSegundos` (obrigatório)
- `duracaoSegundos` passa a ser `Integer`
- A regra "sem artista, a resposta mostra `Desconhecido`" continua valendo
- A regra "o título é gravado sem espaços nas pontas" continua valendo. No módulo 01 ela podia estar no `salvar` do Repository; agora o Repository é uma interface. Decida para onde ela vai e justifique num comentário

### Interface MusicaRepository (pacote `repository`)

- Estende `JpaRepository`, sem nenhum método declarado

### Classe MusicaController (pacote `controller`)

- As quatro rotas do módulo 01, com as mesmas respostas: `GET /musicas`, `GET /musicas/{id}`, `POST /musicas` e `GET /musicas/duracao-total`
- A rota `duracao-total` usa `findAll()`
- Nova rota `GET /musicas/quantidade`, com `count()`
- A validação de duração recusa também a duração ausente (`null`), com a mesma mensagem

### data.sql

Três músicas, sem informar o id:

| Título | Artista | Duração (segundos) |
| --- | --- | --- |
| Aquarela | Toquinho | 250 |
| Vinheta | (sem artista) | 130 |
| Trem-Bala | Ana Vilela | 200 |

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/playlist/
  PlaylistApplication.java
  model/
    Musica.java
  repository/
    MusicaRepository.java
  controller/
    MusicaController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

Com a API recém-iniciada:

```http
GET http://localhost:8080/musicas/2
```

Resposta esperada:

```text
200 OK

{"artista":"Desconhecido","duracaoSegundos":130,"id":2,"titulo":"Vinheta"}
```

```http
GET http://localhost:8080/musicas/duracao-total
```

Resposta esperada:

```text
200 OK

9 min 40 s
```

```http
POST http://localhost:8080/musicas
Content-Type: application/json

{ "titulo": "   Epitafio   ", "artista": "Titas", "duracaoSegundos": 205 }
```

Resposta esperada:

```text
200 OK

{"artista":"Titas","duracaoSegundos":205,"id":4,"titulo":"Epitafio"}
```

## Perguntas

**a)** No console do H2, rode `SELECT * FROM MUSICA;`. Qual é o valor da coluna `ARTISTA` da Vinheta? E no JSON? Explique a diferença.

**b)** Para onde foi a regra do título sem espaços, e por que ali? Cite pelo menos um lugar onde ela **não** deveria ir.

**c)** Reinicie a API. Quais músicas continuam lá? A Epitafio voltou?

## Critérios de aceitação

- [ ] As respostas do roteiro batem exatamente, inclusive `9 min 40 s`
- [ ] `MusicaRepository` é uma interface sem nenhum método declarado
- [ ] Nenhuma lista guardando músicas em nenhuma classe
- [ ] O comentário justificando o lugar da regra do título está escrito
- [ ] Perguntas (a), (b) e (c) respondidas
- [ ] `requisicoes.http` entregue cobrindo as cinco rotas e os casos de erro (título vazio, duração zero, duração ausente, id inexistente)

## Dica

Antes de escrever, liste num papel todo o código que existia no `MusicaRepository` do módulo 01. Para cada item, pergunte: "o `JpaRepository` já faz isso?". O que sobrar precisa de uma casa nova.

## Para pensar (traga para a aula)

A `duracao-total` busca **todas** as músicas do banco, traz para a memória da API e soma uma por uma. Com uma playlist de 100 mil músicas, isso ainda é uma boa ideia? Quem sabe somar mais rápido: o Java ou o banco? E a pergunta do módulo 01 continua de pé: o Controller é o lugar certo para essa conta? O [módulo 14 — Limites do Controller](../../modulo-14-limites-do-controller/) volta a ela.
