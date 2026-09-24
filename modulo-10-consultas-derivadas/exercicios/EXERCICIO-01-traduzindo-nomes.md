# Exercício 01 — Traduzindo nomes (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | query methods, palavras-chave, parâmetros, ordenação |

## Objetivo

Ler e escrever nomes de query methods com fluência: do nome para uma frase em português e para o SQL, e da frase para o nome. Sem código rodando, só a gramática.

## A entidade

Todos os métodos são de um `LivroRepository extends JpaRepository<Livro, Long>`, para esta entidade:

```java
@Entity
public class Livro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String autor;
    private Integer anoPublicacao;
    private Integer paginas;
    private Double preco;
    // getters e setters
}
```

## Parte 1: do nome para a frase e o SQL

Para cada método, escreva uma frase em português e o `where`/`order by` aproximado.

| # | Método | Frase | SQL aproximado |
| --- | --- | --- | --- |
| 1 | `List<Livro> findByAutor(String autor)` | | |
| 2 | `List<Livro> findByTituloContainingIgnoreCase(String trecho)` | | |
| 3 | `List<Livro> findByAnoPublicacaoBetween(Integer inicio, Integer fim)` | | |
| 4 | `List<Livro> findByPaginasLessThanOrderByPaginasAsc(Integer maximo)` | | |
| 5 | `List<Livro> findByAutorAndAnoPublicacaoGreaterThanEqual(String autor, Integer ano)` | | |
| 6 | `long countByPrecoGreaterThan(Double valor)` | | |
| 7 | `boolean existsByTituloIgnoreCase(String titulo)` | | |
| 8 | `List<Livro> findAllByOrderByPrecoDesc()` | | |

## Parte 2: da frase para o nome

Escreva a assinatura completa (tipo de retorno, nome e parâmetros).

| # | Frase |
| --- | --- |
| A | Livros cujo título começa com um texto dado |
| B | Livros com preço até um valor, do mais barato ao mais caro |
| C | Livros de um autor **ou** publicados num ano dado |
| D | Quantos livros um autor tem |
| E | Todos os livros em ordem alfabética de título |

## Parte 3: o que está errado?

Cada método abaixo impede a API de subir ou não faz o que o nome promete. Diga o problema e corrija.

| # | Método |
| --- | --- |
| 1 | `List<Livro> findByEditora(String editora)` |
| 2 | `List<Livro> findByPrecoBetween(Double maximo)` |
| 3 | `List<Livro> findByPrecoMenorQue(Double valor)` |
| 4 | `List<Livro> findByTituloContaining(String trecho)`, chamado com `"java"` para achar "Aprendendo Java" |

## Perguntas

**a)** Em que momento o erro do item 1 da Parte 3 aparece: ao compilar, ao subir a API ou ao fazer a requisição? Por quê?

**b)** O método 5 da Parte 1 recebe `(String autor, Integer ano)`. O que aconteceria se os parâmetros fossem declarados na ordem `(Integer ano, String autor)`?

## Critérios de aceitação

- [ ] As 8 linhas da Parte 1 com frase e SQL
- [ ] As 5 assinaturas da Parte 2
- [ ] Os 4 itens da Parte 3 com problema e correção
- [ ] (a) e (b) respondidas com suas palavras

## Dica

Leia o nome em voz alta trocando cada pedaço: `find` = "busque", `By` = "onde", `And` = "e", `OrderBy` = "ordenando por". Se a frase soar estranha, o nome provavelmente está errado.
