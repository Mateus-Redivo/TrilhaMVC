# Respostas — Exercício 01 do módulo 14

## Parte 1

| Linhas | Tipo | Comentário |
| --- | --- | --- |
| 01, 02 | H | Rota e assinatura |
| 03, 05, 07, 09 | R | Conferem se o valor é aceitável (formato da entrada) |
| 04, 06, 08, 10 | H | Montam a resposta `400` |
| 11, 12 | R | A regra do custo (lançar a exceção faz parte da decisão) |
| 13, 14 | D | Busca o produto |
| 15 a 20 | M | Copiam só os campos que vieram. O `if` decide o que copiar, mas o propósito é a montagem |
| 21 | D | Grava. Também devolve a resposta: linha mista, contada pelo propósito principal (gravar) |
| 22, 23 | H | Rota e assinatura |
| 24 | H | Tira o percentual do corpo da requisição |
| 25, 27 | R | Conferem o percentual |
| 26, 28 | H | Respostas `400` |
| 29, 30 | D | Busca o produto |
| 31, 32 | R | Calculam o preço novo e arredondam |
| 33, 34 | R | A regra do custo, mais uma vez |
| 35 | M | Aplica o preço novo no produto |
| 36 | D | Grava (linha mista, como a 21) |
| 37, 38 | H | Rota e assinatura |
| 39 | R | Confere o número de parcelas |
| 40 | H | Resposta `400` |
| 41, 42 | D | Busca o produto |
| 43 a 48 | R | O cálculo do parcelamento, com a regra dos juros |
| 49 a 54 | H | Montam e devolvem a resposta |

Somas:

| Método | Linhas | H | D | M | R |
| --- | --- | --- | --- | --- | --- |
| `alterar` | 21 | 6 | 3 | 6 | 6 |
| `reajustar` | 15 | 5 | 3 | 1 | 6 |
| `simularParcelamento` | 18 | 9 | 2 | 0 | 7 |

São os números do README. Diferenças de uma ou duas linhas são normais nas linhas mistas (21, 36, 15 a 20); o que importa é a justificativa.

## Parte 2

O aplicativo de caixa **reaproveitaria**: a conferência do percentual e das parcelas (25, 27, 39), a busca do produto (29, 30, 41, 42), os cálculos (31, 32, 43 a 48), a regra do custo (33, 34), a aplicação do preço e a gravação (35, 36).

Ele **descartaria**: as rotas e assinaturas (22, 23, 37, 38), a leitura do `Map` do corpo (24), as respostas `400` (26, 28, 40) e a montagem da resposta HTTP (49 a 54). No lugar das respostas `400`, ele precisaria de um erro que não fosse HTTP, como uma exceção.

Ou seja: a parte que interessa ao aplicativo de caixa está misturada, linha a linha, com a parte que não interessa. Para reaproveitá-la hoje, só copiando.

## Perguntas

**a)** Na entidade `Produto`, como anotações de validação (`@NotBlank`, `@Size`, `@PositiveOrZero`), desde o módulo 11. Foram repetidas porque o PATCH não usa `@Valid`: o corpo é parcial, e as anotações de obrigatório recusariam um pedido correto. É a duplicação que o módulo 11 apontou como cheiro de código.

**b)** Montar a resposta **é** trabalho do Controller (é a "View" da rota). O problema é outro: não existe nenhuma classe que represente "uma simulação de parcelamento", então o Controller monta um `Map` à mão, sem tipo e sem que o compilador confira os nomes dos campos. Uma classe feita só para essa resposta (um DTO, como diz o README) resolveria.

**c)** Em proporção, o `reajustar` (6 de 15, 40%) e o `simularParcelamento` (7 de 18, 39%) empatam praticamente; o `alterar` tem 6 de 21 (29%). Muita gente acha que o `alterar` é o "pior" por ser o mais comprido, mas boa parte dele é montagem. O `reajustar` é pequeno e quase metade é regra.

**d)** O `buscar` busca e devolve: é tudo HTTP e dados. O `simularParcelamento` busca e depois **calcula** algo que não existe no banco (juros, parcela, total). A primeira linha é igual; o trabalho é outro. O `buscar` é um Controller típico; o `simularParcelamento` é uma regra de negócio vestida de rota.
