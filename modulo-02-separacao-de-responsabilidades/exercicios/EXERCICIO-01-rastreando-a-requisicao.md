# Exercício 01 — Rastreando a requisição (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 30 min | caminho da requisição, Model, View, Controller, injeção de dependência |

## Objetivo

Seguir uma requisição pelo código, classe por classe, do momento em que ela chega até a resposta sair. É o diagrama de sequência do README, só que desenhado por você e para três casos diferentes.

## Preparação

Suba o [exemplo do módulo](../exemplo/) e rode, nesta ordem, as requisições abaixo. Anote o status e o corpo de cada resposta.

```http
### A: cadastra o Teclado (só para ter um produto)
POST http://localhost:8080/produtos
Content-Type: application/json

{ "nome": "Teclado", "preco": 150.0 }

### B: busca o Teclado
GET http://localhost:8080/produtos/1

### C: tenta cadastrar com preço negativo
POST http://localhost:8080/produtos
Content-Type: application/json

{ "nome": "Monitor", "preco": -10 }

### D: pede o relatório
GET http://localhost:8080/relatorios/total-de-produtos
```

## Parte 1: o caminho de cada requisição

Para as requisições **B**, **C** e **D**, preencha uma tabela como a do modelo, com uma linha por passo, na ordem em que acontecem. Use os arquivos do `exemplo/` para descobrir o nome exato de cada método.

| Passo | Quem age | Método chamado | O que devolve |
| --- | --- | --- | --- |
| 1 | Spring | escolhe o método pelo verbo e pelo caminho | ... |
| 2 | ... | ... | ... |

Pare quando a resposta chegar ao cliente. O último passo de cada tabela precisa dizer o status e o corpo que você anotou.

## Parte 2: desenhe um diagrama

Escolha **uma** das três requisições e desenhe o diagrama de sequência dela, no papel ou em Mermaid, no mesmo estilo do README (participantes em colunas, setas cheias para chamadas, setas tracejadas para retornos).

## Perguntas

**a)** Na requisição C, o `ProdutoRepository` chegou a ser chamado? Aponte a linha do código que explica isso.

**b)** Na requisição B, quem chama o `getPrecoPix()`? Procure uma chamada a esse método no seu código. Você acha?

**c)** A classe `Produto` participa da requisição D? E a resposta de D é um JSON montado a partir de um Model?

**d)** O `RelatorioController` nunca cadastrou nada. Como a resposta D sabe que existe um produto? Responda usando a palavra "bean".

**e)** Imagine que a lista do `ProdutoRepository` vire um banco de dados. Quais passos da sua tabela da requisição B mudariam?

## Critérios de aceitação

- [ ] Três tabelas preenchidas (B, C e D), com o nome exato de cada método
- [ ] O último passo de cada tabela bate com o status e o corpo que você anotou
- [ ] Um diagrama de sequência desenhado
- [ ] Perguntas (a) a (e) respondidas com suas palavras, citando classes e métodos

## Dica

Comece pela anotação: o verbo e o caminho da requisição levam a um método do Controller. A partir dali, cada linha que chama um método de outra classe é um passo novo na tabela. Quando o método devolve algo, volte para quem chamou.
