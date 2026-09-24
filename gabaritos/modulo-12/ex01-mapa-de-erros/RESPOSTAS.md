# Respostas — Exercício 01 do módulo 12

## Parte 1

| # | Situação | Tipo | Status | Exceção |
| --- | --- | --- | --- | --- |
| 1 | `GET /filmes/99` | negócio | `404` | `RecursoNaoEncontradoException` |
| 2 | `GET /filmes/abc` | entrada | `400` | `MethodArgumentTypeMismatchException` |
| 3 | POST sem `diretor` | entrada | `400` | `MethodArgumentNotValidException` |
| 4 | `"anoLancamento": "dois mil"` | entrada | `400` | `HttpMessageNotReadableException` |
| 5 | JSON sem a última `}` | entrada | `400` | `HttpMessageNotReadableException` |
| 6 | POST sem `Content-Type` | entrada | `415` | `HttpMediaTypeNotSupportedException` |
| 7 | `lancados-entre` sem `fim` | entrada | `400` | `MissingServletRequestParameterException` |
| 8 | `lancados-entre` com início depois do fim | entrada | `400` | `CampoInvalidoException` |
| 9 | `DELETE /filmes` | rota | `405` | `HttpRequestMethodNotSupportedException` |
| 10 | `GET /series` | rota | `404` | `NoResourceFoundException` |
| 11 | "Cidade de Deus", 2002, de novo | negócio | `409` | `RegraDeNegocioException` |
| 12 | PATCH com duração negativa | entrada | `400` | `CampoInvalidoException` |
| 13 | `PUT /filmes/99` sem `titulo` | entrada | `400` | `MethodArgumentNotValidException` |
| 14 | banco fora do ar | inesperado | `500` | uma exceção de acesso a dados, pega pelo handler de `Exception` |

Detalhes que costumam escapar:

- Linhas 4 e 5: o erro acontece quando o Jackson tenta transformar o texto em `Filme`, antes do `@Valid`. Por isso é `HttpMessageNotReadableException` e não `MethodArgumentNotValidException`.
- Linha 1: há quem classifique como "entrada", já que o id veio do cliente. Também é defensável. O que importa é o status: `404`, com uma mensagem que diga o que não foi encontrado.
- Linha 10: `404` também, mas por outro motivo. Na linha 1 a rota existe e o filme não; aqui nem a rota existe. As mensagens são diferentes (`filme 99 nao encontrado` × `rota nao encontrada`).

## Parte 2

- **(A)** Não consegue mostrar ao usuário **o que** não foi encontrado, nem diferenciar "este filme não existe" de "esta rota não existe", já que as duas respostas são `404` e o corpo está vazio.
- **(B)** Não consegue saber **qual campo** falhou nem qual é a regra. Para mostrar "o diretor é obrigatório" ao lado do campo certo, precisaria adivinhar.
- **(C)** Não consegue tratar a resposta como JSON: é texto solto. E o formato é diferente do de (B), para o mesmo tipo de erro. O cliente precisa de dois tratamentos.
- **(D)** Mesmo problema do (C), e ainda não diz qual parâmetro está errado de um jeito que um programa consiga ler.

## Perguntas

**a)** `400`. O `@Valid` confere o corpo **antes** de o método do Controller rodar. O corpo é reprovado e o método nem começa, então ninguém chega a procurar o filme 99.

**b)** No `400`, a requisição está errada em si: falta um dado e, corrigindo o corpo, dá certo. No `409`, a requisição está correta, mas conflita com algo que já existe no banco. O mesmo corpo, com o banco vazio, daria `201`. O `409` diz "o problema não é o que você mandou, é o estado atual dos dados".

**c)** Porque ela entrega detalhes internos (tecnologia usada, endereço do servidor) a qualquer pessoa, inclusive a quem procura uma brecha, e não ajuda o cliente em nada: ele não tem como consertar o banco. A mensagem vai para o **log**, onde quem mantém a API pode ler. O cliente recebe só `erro interno, tente novamente mais tarde`.

**d)** Primeiro, o status fica errado para vários casos: o filme inexistente (linha 1) viraria `400` em vez de `404`, o repetido (linha 11) viraria `400` em vez de `409`, e o banco fora do ar (linha 14) viraria `400`, culpando o cliente por um problema do servidor. Segundo, a mensagem da exceção vai para o cliente: na linha 14 ela vaza detalhes internos, e nas linhas do Spring (2, 4, 5) vem uma mensagem técnica em inglês que o usuário não entende. Também não haveria `campos` no erro de validação da linha 3.

**e)** Perde o jeito padrão de saber se deu certo. Todo cliente HTTP, biblioteca e ferramenta (inclusive o navegador, os logs e os monitores) olha o status primeiro. Com `200` em tudo, o cliente precisa abrir o corpo de toda resposta e procurar um campo `erro`. E perde a informação que o status carrega de graça: `404` e `409` pedem reações diferentes na tela, e com `200` as duas ficam iguais.
