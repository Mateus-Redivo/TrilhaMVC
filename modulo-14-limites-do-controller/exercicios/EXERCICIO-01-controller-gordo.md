# Exercício 01 — Controller gordo (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | papel do Controller, regra de negócio, classificação de responsabilidades |

## Objetivo

Treinar o olho para separar o que é trabalho de Controller (receber e responder) do que é outra coisa. Você vai classificar, linha a linha, três métodos do `ProdutoController` do exemplo, do mesmo jeito que o README fez com o `buscar`.

## O código

Estes são os métodos `alterar`, `reajustar` e `simularParcelamento` do [ProdutoController do exemplo](../exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java). As linhas de código estão numeradas; chaves e comentários não contam.

```java
01  @PatchMapping("/{id}")
02  public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Produto dados) {
03      if (dados.getNome() != null && dados.getNome().isBlank()) {
04          return ResponseEntity.badRequest().body(new ErroResposta(400, "o nome e obrigatorio"));
        }
05      if (dados.getNome() != null && dados.getNome().length() > 100) {
06          return ResponseEntity.badRequest().body(new ErroResposta(400, "o nome deve ter no maximo 100 caracteres"));
        }
07      if (dados.getPreco() != null && dados.getPreco() < 0) {
08          return ResponseEntity.badRequest().body(new ErroResposta(400, "o preco deve ser maior ou igual a zero"));
        }
09      if (dados.getCusto() != null && dados.getCusto() < 0) {
10          return ResponseEntity.badRequest().body(new ErroResposta(400, "o custo deve ser maior ou igual a zero"));
        }

        // Pedido do cliente (março), trazido do POST
11      if (dados.getPreco() != null && dados.getCusto() != null && dados.getPreco() < dados.getCusto()) {
12          throw new RegraDeNegocioException("o preco nao pode ser menor que o custo");
        }

13      Produto produto = repository.findById(id)
14              .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
15      if (dados.getNome() != null) {
16          produto.setNome(dados.getNome());
        }
17      if (dados.getPreco() != null) {
18          produto.setPreco(dados.getPreco());
        }
19      if (dados.getCusto() != null) {
20          produto.setCusto(dados.getCusto());
        }
21      return ResponseEntity.ok(repository.save(produto));
    }

22  @PostMapping("/{id}/reajuste")
23  public ResponseEntity<?> reajustar(@PathVariable Long id, @RequestBody Map<String, Double> corpo) {
24      Double percentual = corpo.get("percentual");
25      if (percentual == null) {
26          return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o percentual"));
        }
27      if (percentual < -50 || percentual > 100) {
28          return ResponseEntity.badRequest().body(new ErroResposta(400, "o percentual deve estar entre -50 e 100"));
        }

29      Produto produto = repository.findById(id)
30              .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));

31      double novoPreco = produto.getPreco() * (1 + percentual / 100);
32      novoPreco = Math.round(novoPreco * 100) / 100.0;

33      if (produto.getCusto() != null && novoPreco < produto.getCusto()) {
34          throw new RegraDeNegocioException("o reajuste deixaria o preco abaixo do custo");
        }

35      produto.setPreco(novoPreco);
36      return ResponseEntity.ok(repository.save(produto));
    }

37  @GetMapping("/{id}/parcelamento")
38  public ResponseEntity<?> simularParcelamento(@PathVariable Long id, @RequestParam int parcelas) {
39      if (parcelas < 1 || parcelas > 12) {
40          return ResponseEntity.badRequest().body(new ErroResposta(400, "o numero de parcelas deve ser de 1 a 12"));
        }

41      Produto produto = repository.findById(id)
42              .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));

43      double total = produto.getPreco();
44      boolean comJuros = parcelas > 3;
45      if (comJuros) {
46          total = produto.getPreco() * Math.pow(1.02, parcelas);
        }
47      double valorParcela = Math.round(total / parcelas * 100) / 100.0;
48      total = Math.round(total * 100) / 100.0;

49      Map<String, Object> simulacao = new LinkedHashMap<>();
50      simulacao.put("comJuros", comJuros);
51      simulacao.put("parcelas", parcelas);
52      simulacao.put("total", total);
53      simulacao.put("valorParcela", valorParcela);
54      return ResponseEntity.ok(simulacao);
    }
```

## Parte 1: classifique cada linha

Use as mesmas quatro categorias do README:

| Letra | Tipo | O que é |
| --- | --- | --- |
| **H** | HTTP | Rota, parâmetros, corpo, status, resposta |
| **D** | Dados | Buscar ou gravar pelo Repository |
| **M** | Montagem | Copiar valores de um objeto para outro |
| **R** | Regra | Decidir ou calcular algo do negócio (inclui conferir se um valor é aceitável) |

Quando uma linha fizer duas coisas, escolha pelo **propósito principal** e anote a dúvida.

| Linhas | 01 | 02 | 03 | 04 | 05 | 06 | 07 | 08 | 09 | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Tipo | | | | | | | | | | | | | | | | | | |

| Linhas | 19 | 20 | 21 | 22 | 23 | 24 | 25 | 26 | 27 | 28 | 29 | 30 | 31 | 32 | 33 | 34 | 35 | 36 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Tipo | | | | | | | | | | | | | | | | | | |

| Linhas | 37 | 38 | 39 | 40 | 41 | 42 | 43 | 44 | 45 | 46 | 47 | 48 | 49 | 50 | 51 | 52 | 53 | 54 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Tipo | | | | | | | | | | | | | | | | | | |

Depois, some por método e confira com a tabela do README.

## Parte 2: o teste do outro caminho

Imagine que o reajuste e a simulação passem a ser pedidos também por um aplicativo de caixa, que não usa HTTP: ele chama o código Java diretamente, passando o id e o percentual (ou o número de parcelas). Liste as linhas de `reajustar` e `simularParcelamento` que o aplicativo de caixa precisaria **reaproveitar** e as que ele **não** precisaria.

## Perguntas

**a)** As linhas 03 a 10 conferem o formato do corpo. Em que outro lugar do projeto essas mesmas regras já estão escritas? Por que elas foram repetidas aqui?

**b)** As linhas 49 a 54 montam a resposta da simulação com um `Map`. Isso é trabalho de Controller ou não? E por que o Controller precisou de um `Map` em vez de uma classe?

**c)** Qual dos três métodos tem a maior proporção de linhas de regra? Isso bate com a sua intuição ao ler o código?

**d)** Um colega diz: "o `buscar` e o `simularParcelamento` são iguais, os dois começam com `findById`". Em que eles são diferentes, do ponto de vista do que cada um faz?

## Critérios de aceitação

- [ ] As 54 linhas classificadas
- [ ] As somas por método conferidas com a tabela do README (e as diferenças, se houver, justificadas)
- [ ] A Parte 2 separa o que o aplicativo de caixa reaproveitaria do que ele descartaria
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Para cada linha, pergunte: "se o pedido não viesse por HTTP, esta linha ainda existiria?". Se não existiria, ela é H. Se existiria e mexe no banco, é D. Se existiria e decide ou calcula, é R.
