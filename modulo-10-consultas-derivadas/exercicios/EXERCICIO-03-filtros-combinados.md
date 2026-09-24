# Exercício 03 — Filtros combinados (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | query methods com `And`, vários `@RequestParam` opcionais, limite dos nomes derivados |

## Objetivo

Aceitar vários filtros opcionais na mesma rota, em qualquer combinação, e sentir na pele o que acontece com os query methods quando as combinações se multiplicam.

## Código de partida

O seu projeto do exercício 02 deste módulo (ou o gabarito dele), com os oito filmes no `data.sql`.

## Requisitos

### A rota

`GET /filmes` passa a aceitar três parâmetros, **todos opcionais** e combináveis entre si:

| Parâmetro | Filtra | Exemplo |
| --- | --- | --- |
| `genero` | gênero igual, sem diferenciar maiúsculas | `?genero=drama` |
| `diretor` | diretor **contendo** o texto, sem diferenciar maiúsculas | `?diretor=nolan` |
| `anoMinimo` | lançados neste ano ou depois | `?anoMinimo=2010` |

Quando vier mais de um, o filme precisa atender a **todos** (é um "e", não um "ou"). Sem nenhum, lista todos. O resultado vem sempre em ordem de título. Parâmetro de texto vazio (`?genero=`) conta como "não veio".

### As regras do jogo

- Quem filtra é o banco: um query method por combinação. Nada de `findAll` seguido de `for` filtrando no Java.
- O Controller decide qual query method chamar, conforme os parâmetros que vieram.
- `GET /filmes/lancados-entre` e o resto do CRUD continuam funcionando.

### DISCUSSAO.md

Na raiz do projeto, um arquivo `DISCUSSAO.md` curto respondendo:

**a)** Quantos query methods você precisou para cobrir todas as combinações? Mostre a conta.

**b)** Quantos seriam necessários com quatro filtros opcionais? E com cinco?

**c)** Qual é o nome mais longo que você escreveu? Ele passa na "regra de ouro" do README?

**d)** Uma alternativa seria buscar só pelo primeiro filtro que veio e aplicar os outros com um `for` no Java. O que você ganha e o que você perde?

## Roteiro de teste

```http
GET http://localhost:8080/filmes?diretor=salles&anoMinimo=2000
```

Resposta esperada:

```text
200 OK

[{"anoLancamento":2024,"diretor":"Walter Salles","duracaoMinutos":137,"genero":"Drama","id":6,"titulo":"Ainda Estou Aqui"}]
```

```http
GET http://localhost:8080/filmes?genero=suspense&diretor=nolan&anoMinimo=2011
```

Resposta esperada:

```text
200 OK

[]
```

## Critérios de aceitação

- [ ] As oito combinações (nenhum, só um, dois ou os três filtros) respondem certo
- [ ] `?diretor=nolan` traz A Origem e Interestelar; `?genero=drama&diretor=salles` traz Ainda Estou Aqui e Central do Brasil
- [ ] `?anoMinimo=2015` traz Ainda Estou Aqui e Parasita; `?anoMinimo=abc` responde `400`
- [ ] Resultados sempre em ordem de título
- [ ] Nenhum `for` filtrando no Controller
- [ ] `DISCUSSAO.md` com (a) a (d)
- [ ] `requisicoes.http` com uma requisição para cada uma das oito combinações

## Dica

Transforme cada parâmetro numa pergunta de sim ou não ("veio gênero?", "veio diretor?", "veio ano?"). Três perguntas de sim ou não dão quantas respostas diferentes? Cada resposta é um query method.

## Para pensar (traga para a aula)

Uma loja de verdade tem dez ou mais filtros (preço, marca, cor, avaliação, frete grátis...). Se nomes derivados não escalam e filtrar no Java desperdiça o banco, como você imagina que esses sites fazem?
