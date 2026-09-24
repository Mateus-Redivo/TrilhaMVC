# Exercício 03 — GET com map (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h | `map`, `orElse`, lambda, referência de método, `map` encadeado |

## Objetivo

Levar o catálogo de filmes do exercício 02 para o estilo `map`/`orElse` e descobrir que o `map` pode ser encadeado: cada um transforma o que está dentro da caixa, passo a passo.

## Código de partida

O seu projeto do exercício 02 (ou o gabarito dele).

## Requisitos

### Reescreva a busca por id

`GET /filmes/{id}` passa a ser escrito com `map` e `orElse`, numa única instrução `return`. Sem `if`, sem `isPresent()`, sem `get()` e sem `null`.

### Nova rota: duração formatada

`GET /filmes/{id}/duracao-formatada` responde, como texto, a duração do filme no formato `"Xh Ymin"`:

| duracaoMinutos | Resposta |
| --- | --- |
| 135 | `2h 15min` |
| 130 | `2h 10min` |
| 90 | `1h 30min` |

Filme inexistente responde `404`. Regras:

- Uma única instrução `return`, com **pelo menos dois `map` encadeados**: um que tira a duração de dentro do filme, outro que transforma os minutos no texto.
- Pelo menos um dos `map` usa referência de método (`Classe::metodo`).
- Sem `if`, `isPresent()`, `get()` e `null` no Controller.

## Roteiro de teste

```http
POST http://localhost:8080/filmes
Content-Type: application/json

{
  "titulo": "O Iluminado",
  "diretor": "Stanley Kubrick",
  "anoLancamento": 1980,
  "duracaoMinutos": 135,
  "genero": "Terror"
}
```

```http
GET http://localhost:8080/filmes/4/duracao-formatada
```

Resposta esperada:

```text
200 OK

2h 15min
```

```http
GET http://localhost:8080/filmes/99/duracao-formatada
```

Resposta esperada:

```text
404 Not Found

(sem corpo)
```

## Critérios de aceitação

- [ ] `GET /filmes/{id}` com um único `return` usando `map`/`orElse`
- [ ] `GET /filmes/{id}/duracao-formatada` com dois ou mais `map` encadeados
- [ ] Pelo menos uma referência de método no Controller
- [ ] Nenhum `if`, `isPresent()`, `get()` ou `null` nas duas buscas
- [ ] Todas as respostas do exercício 02 continuam iguais
- [ ] `requisicoes.http` atualizado com a rota nova (um filme existente e um inexistente)

## Dica

Escreva o tipo da caixa depois de cada passo: `findById` dá `Optional<Filme>`; depois do primeiro `map`, `Optional<Integer>`; depois do segundo, `Optional<String>`. O último `map` e o `orElse` montam a resposta.

## Para pensar (traga para a aula)

O `data.sql` pode inserir um filme com `duracao_minutos` nulo, porque ele não passa pelos `if`s do POST. O que a rota `duracao-formatada` responde para esse filme? Por que essa resposta engana quem usa a API?

## Desafio extra (opcional)

Filmes com menos de uma hora devem aparecer sem o `0h`: `45min` em vez de `0h 45min`. Dá para fazer sem `if`? Vale usar o operador ternário (`condicao ? valorSeSim : valorSeNao`).
