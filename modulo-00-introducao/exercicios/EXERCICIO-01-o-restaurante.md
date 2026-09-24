# Exercício 01 — O restaurante (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 20 min | cliente, servidor, API, requisição, resposta, status, Model, View, Controller |

## Objetivo

Fixar a analogia do restaurante, ligando cada personagem e cada situação à peça do sistema que ela representa. Sem código: só papel e caneta (ou um arquivo de texto).

## Parte 1: ligue as colunas

Para cada item da esquerda, escreva a letra do conceito da direita. Uma letra pode ser usada mais de uma vez, e uma pode sobrar.

| # | No restaurante | | Letra | Conceito |
| --- | --- | --- | --- | --- |
| 1 | A pessoa sentada à mesa | | A | API |
| 2 | O cardápio | | B | Requisição |
| 3 | O pedido anotado no bloquinho | | C | Resposta |
| 4 | O garçom | | D | Cliente |
| 5 | A ficha técnica de um prato | | E | Controller |
| 6 | O estoquista | | F | Entidade (Model) |
| 7 | A despensa | | G | Repository (Model) |
| 8 | O prato arrumado na bandeja | | H | Banco de dados |
| 9 | "Esse prato não existe no cardápio" | | I | View (o JSON) |
| 10 | O porteiro que barra quem entra sem calçado | | J | Status `404` |
| 11 | O balcão de reclamações | | K | Validação |
| 12 | O restaurante inteiro, já montado | | L | Tratamento de erros centralizado |
| | | | M | Spring Boot |
| | | | N | Status `201` |

## Parte 2: Model, View ou Controller?

Um restaurante virou sistema. Para cada tarefa, diga se ela é do **Model**, da **View** ou do **Controller**.

| # | Tarefa | Parte |
| --- | --- | --- |
| 1 | Guardar o preço de cada prato | |
| 2 | Receber o pedido da mesa 4 | |
| 3 | Decidir que o preço sai com duas casas decimais na resposta | |
| 4 | Buscar na despensa os ingredientes do prato 12 | |
| 5 | Dizer "não temos esse prato" quando o número não existe | |
| 6 | Saber que um prato tem nome, preço e categoria | |
| 7 | Esconder da resposta o custo de cada prato para o restaurante | |
| 8 | Escolher qual resposta devolver: o prato ou o aviso de que acabou | |

## Perguntas

**a)** Por que o cliente do restaurante não entra na despensa para pegar o que quer? Que problema isso evitaria num sistema?

**b)** Na analogia, a View é a "arrumação do prato na bandeja". Por que numa API ela não é uma tela?

**c)** Dê um exemplo, fora do restaurante, de uma resposta que seria `201` e de uma que seria `404`.

## Critérios de aceitação

- [ ] Os 12 itens da Parte 1 ligados
- [ ] As 8 tarefas da Parte 2 classificadas
- [ ] (a) a (c) respondidas com suas palavras

## Dica

Na Parte 2, pergunte: "isto é sobre **o que** os dados são, sobre **como** eles aparecem ou sobre **atender** o pedido?". Cada pergunta leva a uma das três partes.
