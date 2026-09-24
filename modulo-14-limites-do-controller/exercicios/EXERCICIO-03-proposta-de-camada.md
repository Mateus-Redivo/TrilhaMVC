# Exercício 03 — Proposta de camada (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | responsabilidades de cada parte, camada de serviço, DTO, regra na entidade × regra no Service |

## Objetivo

Até aqui você só diagnosticou. Agora você propõe o tratamento: para onde iria cada trecho do `ProdutoController` do exemplo se existisse uma camada de serviço. Tudo no papel (ou num arquivo `PROPOSTA.md`), **sem escrever o código**. O objetivo é decidir e justificar, não implementar: a implementação é o assunto da trilha de Camadas.

## Os destinos possíveis

| Destino | O que mora lá |
| --- | --- |
| **Controller** | Rota, leitura da requisição, escolha do status, resposta |
| **Service** | Regras do negócio: buscar, decidir, calcular, gravar. Nenhuma anotação de HTTP, nenhum `ResponseEntity` |
| **Repository** | Consultas ao banco |
| **Entidade** (Model) | O que é um produto e as regras que dependem **só** dele mesmo |
| **Validação** | Anotações de Bean Validation (módulo 11) numa entidade ou num DTO |
| **DTO** | Uma classe feita só para o formato de entrada ou de saída de uma rota |

## Parte 1: para onde vai cada trecho

Todos os trechos são do [ProdutoController do exemplo](../exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java). Para cada um, escolha um destino (ou dois, se o trecho se dividir) e justifique em uma frase.

| # | Trecho | Destino | Por quê |
| --- | --- | --- | --- |
| 1 | `@PostMapping("/{id}/reajuste")` e a assinatura do `reajustar` | | |
| 2 | `Double percentual = corpo.get("percentual");` e o `if (percentual == null)` | | |
| 3 | `if (percentual < -50 \|\| percentual > 100)` | | |
| 4 | `repository.findById(id).orElseThrow(...)` dentro do `reajustar` | | |
| 5 | O cálculo do `novoPreco` e o arredondamento | | |
| 6 | `if (produto.getCusto() != null && novoPreco < produto.getCusto())` | | |
| 7 | `repository.save(produto)` no fim do `reajustar` | | |
| 8 | `return ResponseEntity.ok(...)` no fim do `reajustar` | | |
| 9 | O `for` sobre `repository.findAll()` que confere o nome no PUT | | |
| 10 | A busca da categoria (`categoriaId`, `findById`, `orElseThrow`), que aparece no POST e no PUT | | |
| 11 | O cálculo do parcelamento com juros | | |
| 12 | O `Map<String, Object> simulacao` montado à mão | | |
| 13 | Os quatro `if`s de formato do começo do PATCH (nome em branco, nome longo, preço e custo negativos) | | |
| 14 | A `duracao-total` do exercício 03 do módulo 01 | | |

## Parte 2: o esboço do `ProdutoService`

Escreva só as **assinaturas** dos métodos públicos do `ProdutoService` (nome, parâmetros e tipo de retorno), uma por linha, com um comentário do que cada uma faz. Depois, liste os métodos privados que evitariam as cópias que você achou no exercício 02. Se precisar de uma consulta nova no `ProdutoRepository`, escreva a assinatura dela também.

## Parte 3: o Controller depois

Reescreva, no papel, os métodos `reajustar` e `simularParcelamento` do Controller como ficariam chamando o Service. Nenhum deles deve passar de quatro linhas de código.

## Perguntas

**a)** O Service deve devolver `ResponseEntity` ou lançar `RegraDeNegocioException`? E o `GlobalExceptionHandler` do módulo 12, continua funcionando?

**b)** A regra "o preço não pode ficar abaixo do custo" iria para a entidade ou para o Service? E a regra "o nome não pode repetir"? Se as respostas forem diferentes, explique a diferença.

**c)** O cliente pediu um reajuste automático de 5% toda madrugada. Com a sua proposta, quem a tarefa da madrugada chamaria? Quanta regra ela precisaria copiar?

**d)** Depois da mudança, o `ProdutoController` ainda precisa receber o `ProdutoRepository` e o `CategoriaRepository` pelo construtor? Por quê?

## Critérios de aceitação

- [ ] Os 14 trechos com destino e justificativa
- [ ] Nenhum destino "Service" recebe ou devolve algo de HTTP (`ResponseEntity`, `HttpStatus`, anotações de rota)
- [ ] O esboço do `ProdutoService` elimina cada cópia encontrada no exercício 02
- [ ] Os dois métodos da Parte 3 com no máximo quatro linhas
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Use o teste do exercício 01: "se o pedido não viesse por HTTP, este trecho ainda existiria?". Os trechos que não existiriam ficam no Controller. Para os que ficam, pergunte ainda: "isto precisa do banco?". Se não precisa e fala de um produto só, a entidade é candidata.

## Para pensar (traga para a aula)

Uma camada a mais significa mais arquivos e mais código para ler. Para uma API com um único recurso e um CRUD simples, como a do módulo 09, valeria a pena? Em que momento da vida desta loja a camada de serviço passou a valer o custo?
