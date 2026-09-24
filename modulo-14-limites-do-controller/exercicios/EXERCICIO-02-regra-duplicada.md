# Exercício 02 — Regra duplicada (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | regra duplicada, divergência entre cópias, prova com requisições |

## Objetivo

Uma regra copiada em vários lugares não fica igual por muito tempo. Neste exercício você caça as cópias de duas regras no `ProdutoController` do exemplo, descobre em que elas diferem e prova cada diferença com uma requisição. É o trabalho que um programador faz antes de juntar as cópias num lugar só.

## As duas regras, como o cliente pediu

- **Regra do custo** (março): "a loja nunca vende abaixo do custo". Vender pelo preço de custo, sem lucro, é permitido.
- **Regra do nome** (desde o módulo 12): "não podem existir dois produtos com o mesmo nome", sem diferenciar maiúsculas de minúsculas ("Mouse" e "mouse" são o mesmo nome).

## Parte 1: a regra do custo

**1.** Ache no [ProdutoController](../exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java) todos os métodos que conferem preço contra custo. Para cada um, copie a condição do `if` e a mensagem.

| Método | Condição do `if` | Mensagem |
| --- | --- | --- |
| | | |

**2.** Preencha com **aceita** ou **recusa** o que cada método faz hoje (o `data.sql` está no exemplo; o Teclado tem custo 90):

| Cenário | POST | PUT | PATCH | reajuste |
| --- | --- | --- | --- | --- |
| A. Preço igual ao custo (40 e 40) | | | | não se aplica |
| B. Preço 30 e custo 45, os dois no corpo | | | | não se aplica |
| C. Só o preço 50 no corpo, para o Teclado | não se aplica | não se aplica | | não se aplica |
| D. Reajuste que deixaria o preço igual ao custo | não se aplica | não se aplica | não se aplica | |

**3.** Compare cada linha com a regra do cliente. Quais métodos estão errados, e em qual cenário?

## Parte 2: a regra do nome

**4.** Faça o mesmo para a regra do nome: em que métodos ela aparece, e como cada um confere?

| Método | Como confere | Diferencia maiúsculas? |
| --- | --- | --- |
| | | |

**5.** Com a API recém-iniciada, o que acontece em cada caso? Responda antes de rodar e depois confira.

| Pedido | Sua previsão | Resposta real |
| --- | --- | --- |
| `POST /produtos` com o nome `"MOUSE"` | | |
| `PUT /produtos/3` renomeando o Monitor para `"MOUSE"` | | |
| `PUT /produtos/3` renomeando o Monitor para `"Mouse"` | | |
| `PATCH /produtos/1` com `{ "nome": "Mouse" }` | | |

## Parte 3: prove com requisições

**6.** Escreva um arquivo `divergencias.http` com uma requisição para **cada** erro que você encontrou nas partes 1 e 2. O comentário `###` de cada uma diz o status que a API devolve hoje e o status que ela deveria devolver pela regra do cliente.

## Perguntas

**a)** Todas as cópias da regra do custo nasceram de um mesmo `if`, o do POST. Como você acha que as diferenças apareceram?

**b)** O cliente agora quer aceitar preços até 5% abaixo do custo. Quantos lugares precisam mudar? Qual é o risco?

**c)** Suponha que você crie um método `private` no Controller, `conferirCusto(Double preco, Double custo)`, e chame nos quatro lugares. Que erros da Parte 1 somem? Algum continua? (Pense no cenário C: com que valores o PATCH chamaria esse método?)

**d)** A regra do custo fala de **um** produto: o preço e o custo dele. A regra do nome fala de **todos** os produtos. Por que essa diferença importa na hora de decidir onde cada regra deveria morar?

## Critérios de aceitação

- [ ] As quatro cópias da regra do custo encontradas, com condição e mensagem
- [ ] As tabelas das partes 1 e 2 preenchidas e conferidas contra a API
- [ ] Pelo menos dois erros da regra do custo e dois da regra do nome identificados
- [ ] `divergencias.http` com uma requisição por erro, com o status atual e o esperado
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Os erros moram nos detalhes: um `<` que virou `<=`, um `&&` a mais, um `equals` no lugar de um `IgnoreCase`. Leia as condições em voz alta, uma ao lado da outra.

## Para pensar (traga para a aula)

Se você tivesse que corrigir tudo hoje, sem criar nenhuma classe nova, onde colocaria a regra do custo? E a do nome? Guarde a resposta: o exercício 03 pede exatamente isso, com uma camada nova à disposição.
