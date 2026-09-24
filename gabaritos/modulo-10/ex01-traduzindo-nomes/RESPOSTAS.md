# Respostas — Exercício 01 do módulo 10

## Parte 1

| # | Método | Frase | SQL aproximado |
| --- | --- | --- | --- |
| 1 | `findByAutor` | Livros de um autor (nome exato) | `where autor = ?` |
| 2 | `findByTituloContainingIgnoreCase` | Livros cujo título contém um trecho, sem diferenciar maiúsculas | `where upper(titulo) like upper('%trecho%')` |
| 3 | `findByAnoPublicacaoBetween` | Livros publicados entre dois anos, incluindo os dois | `where ano_publicacao between ? and ?` |
| 4 | `findByPaginasLessThanOrderByPaginasAsc` | Livros com menos páginas que um máximo, do mais curto ao mais longo | `where paginas < ? order by paginas` |
| 5 | `findByAutorAndAnoPublicacaoGreaterThanEqual` | Livros de um autor publicados a partir de um ano | `where autor = ? and ano_publicacao >= ?` |
| 6 | `countByPrecoGreaterThan` | Quantos livros custam mais que um valor | `select count(*) ... where preco > ?` |
| 7 | `existsByTituloIgnoreCase` | Existe algum livro com esse título, sem diferenciar maiúsculas? | "existe linha com `upper(titulo) = upper(?)`?" |
| 8 | `findAllByOrderByPrecoDesc` | Todos os livros, do mais caro ao mais barato | `order by preco desc` |

No item 4, repare que `LessThan` é "menor que" (estrito): um livro com exatamente o máximo de páginas fica de fora. Para incluir, `LessThanEqual`.

## Parte 2

| # | Assinatura |
| --- | --- |
| A | `List<Livro> findByTituloStartingWith(String inicio)` |
| B | `List<Livro> findByPrecoLessThanEqualOrderByPrecoAsc(Double maximo)` |
| C | `List<Livro> findByAutorOrAnoPublicacao(String autor, Integer ano)` |
| D | `long countByAutor(String autor)` |
| E | `List<Livro> findAllByOrderByTituloAsc()` |

## Parte 3

| # | Problema | Correção |
| --- | --- | --- |
| 1 | `Livro` não tem o atributo `editora`. A API não sobe: `No property 'editora' found for type 'Livro'` | Usar um atributo que existe, ou acrescentar `editora` à entidade |
| 2 | `Between` consome dois valores e o método recebe um. A API não sobe: `Method expects at least 2 arguments but only found 1` | `findByPrecoBetween(Double minimo, Double maximo)` |
| 3 | `MenorQue` não é palavra-chave; o Spring procura um atributo chamado `menorQue` e a API não sobe | `findByPrecoLessThan(Double valor)` |
| 4 | Sem `IgnoreCase`, a comparação diferencia maiúsculas: `"java"` não acha "Java". Não dá erro, só não encontra | `findByTituloContainingIgnoreCase(String trecho)` |

## Perguntas

**a)** Ao subir a API. O código compila, porque para o compilador o método é só uma declaração numa interface. Quem lê o nome e confere os atributos é o Spring Data, na inicialização, quando gera a implementação do Repository. Por isso nenhum nome errado passa despercebido até a primeira requisição: a API nem chega a ficar no ar.

**b)** Os valores entram nos `?` **pela posição**, não pelo nome do parâmetro: o primeiro vai para `autor` e o segundo para `ano_publicacao`. Com `(Integer ano, String autor)`, o ano iria para a comparação com o autor. Como os tipos não batem, a API sobe, mas a chamada falha (`InvalidDataAccessApiUsageException: Argument to query parameter has an incompatible type`) e o cliente recebe `500`. Pior ainda seria se os dois parâmetros fossem do mesmo tipo: a consulta rodaria com os valores trocados, sem erro nenhum, devolvendo o resultado errado.
