# Módulo 10 — Consultas derivadas e filtros

Buscar por id resolve pouco. Quem usa uma loja quer digitar "teclado" e ver só os teclados, ou pedir tudo entre 50 e 200 reais. Trazer a tabela inteira e filtrar no Java funciona com 8 produtos e desaba com 80 mil. O Spring Data resolve isso de um jeito surpreendente: você escreve só o **nome** de um método, e ele gera a consulta ao banco.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Escrever query methods (`findByNomeContainingIgnoreCase` e afins)
- [ ] Receber filtros com `@RequestParam`, obrigatórios, opcionais e com valor padrão
- [ ] Ordenar resultados pelo nome do método
- [ ] Reconhecer quando o nome do método ficou grande demais

## Pré-requisitos

[Módulo 09](../modulo-09-update-e-delete/) concluído: o CRUD completo da loja funciona e você lê o SQL que o `show-sql` mostra no terminal.

## Conceito

### Query methods: o nome é a consulta

Como listar só os produtos cujo nome contém "tec"? O primeiro impulso é buscar tudo e filtrar com um `for`:

```java
List<Produto> resultado = new ArrayList<>();
for (Produto p : repository.findAll()) {           // traz a tabela INTEIRA do banco
    if (p.getNome().toLowerCase().contains("tec")) {
        resultado.add(p);
    }
}
```

Funciona, mas o banco manda todas as linhas para o Java só para a maioria ir para o lixo. Quem sabe filtrar rápido é o banco. O certo é pedir a ele só o que interessa, e o Spring Data deixa você fazer isso sem escrever SQL: basta **declarar** um método na interface do Repository, seguindo uma gramática de nomes.

```java
List<Produto> findByNomeContainingIgnoreCase(String nome);
```

Pense num pedido no balcão da lanchonete: "um X-salada, sem cebola, com bacon extra". Você não explica como fazer o lanche, só descreve o que quer numa língua que a cozinha entende. O nome do método é esse pedido. Na inicialização, o Spring lê cada nome, confere se os atributos existem na entidade e monta o SQL. Um método assim é chamado de **query method** (ou consulta derivada, porque a consulta é derivada do nome).

### Anatomia de um nome

Cada pedaço do nome tem um papel. A tabela desmonta o método mais longo do exemplo, `findByPrecoLessThanEqualOrderByPrecoAsc`:

| Pedaço | Papel | No SQL |
| --- | --- | --- |
| `find` | Buscar (devolve uma lista) | `select ... from produto` |
| `By` | Daqui em diante vêm as condições | `where` |
| `Preco` | O atributo da entidade (com letra maiúscula) | `preco` |
| `LessThanEqual` | A comparação | `<= ?` |
| `OrderBy` + `Preco` + `Asc` | A ordenação | `order by preco` (crescente) |

Os parâmetros do método entram no lugar dos `?`, na ordem em que aparecem. Por isso `findByPrecoBetween(Double minimo, Double maximo)` precisa de **dois** parâmetros: o `Between` consome dois valores.

### Palavras-chave mais usadas

Estas são as palavras que você vai usar com mais frequência:

| Palavra-chave | Exemplo | SQL aproximado |
| --- | --- | --- |
| `findBy` | `findByNome(String n)` | `where nome = ?` |
| `And` / `Or` | `findByNomeAndPreco(String n, Double p)` | `where nome = ? and preco = ?` |
| `Between` | `findByPrecoBetween(Double a, Double b)` | `where preco between ? and ?` |
| `LessThan` / `LessThanEqual` | `findByPrecoLessThan(Double p)` | `where preco < ?` / `<= ?` |
| `GreaterThan` / `GreaterThanEqual` | `findByPrecoGreaterThan(Double p)` | `where preco > ?` / `>= ?` |
| `Containing` | `findByNomeContaining(String t)` | `where nome like '%t%'` |
| `StartingWith` | `findByNomeStartingWith(String t)` | `where nome like 't%'` |
| `IgnoreCase` | `findByNomeIgnoreCase(String n)` | `where upper(nome) = upper(?)` |
| `OrderBy...Asc` / `Desc` | `findAllByOrderByNomeAsc()` | `order by nome` / `order by nome desc` |
| `countBy` | `countByPrecoLessThan(Double p)` | `select count(*) ... where preco < ?` (devolve `long`) |
| `existsBy` | `existsByNomeIgnoreCase(String n)` | "existe alguma linha?" (devolve `boolean`) |

Repare no `findAllByOrderByNomeAsc()`: não há condição entre o `By` e o `OrderBy`, então ele traz todos, só que ordenados.

### O SQL que aparece no log

Como saber se o Spring entendeu o seu pedido? Leia o terminal. Com `spring.jpa.show-sql=true`, cada chamada mostra o SQL de verdade:

```text
Hibernate: select p1_0.id,p1_0.custo,p1_0.data_cadastro,p1_0.nome,p1_0.preco from produto p1_0 where upper(p1_0.nome) like upper(?) escape '\'
Hibernate: select p1_0.id,p1_0.custo,p1_0.data_cadastro,p1_0.nome,p1_0.preco from produto p1_0 where p1_0.preco between ? and ?
Hibernate: select p1_0.id,p1_0.custo,p1_0.data_cadastro,p1_0.nome,p1_0.preco from produto p1_0 where p1_0.preco<=? order by p1_0.preco
```

O `p1_0` é só um apelido que o Hibernate dá à tabela. O que importa é o `where` e o `order by`: se eles dizem o que você queria, o nome do método está certo.

### `@RequestParam`: obrigatório, opcional e com valor padrão

O Repository sabe filtrar. Mas como o cliente diz **o que** quer filtrar? Pelos parâmetros de consulta, a parte da URL depois do `?`: `/produtos?nome=tec`. É o mesmo mecanismo dos filtros de uma loja online, em que cada caixinha marcada vira um pedaço do endereço. No Controller, cada parâmetro vira um argumento do método com `@RequestParam`:

```java
@GetMapping("/faixa-de-preco")
public ResponseEntity<?> listarPorFaixaDePreco(@RequestParam Double minimo, @RequestParam Double maximo) { ... }
```

`@PathVariable` e `@RequestParam` são fáceis de confundir:

| | `@PathVariable` | `@RequestParam` |
| --- | --- | --- |
| Onde fica na URL | Dentro do caminho: `/produtos/3` | Depois do `?`: `/produtos?nome=tec` |
| Para que serve | Identificar **um** recurso | Filtrar, ordenar, paginar uma coleção |
| Pode faltar? | Não: sem ele é outra rota | Pode, se você permitir |

E há três jeitos de declarar um `@RequestParam`:

| Declaração | Se o parâmetro não vier | Uso no exemplo |
| --- | --- | --- |
| `@RequestParam Double maximo` | `400` automático | `faixa-de-preco`: sem as duas pontas, não há faixa |
| `@RequestParam(required = false) String nome` | chega `null` | `GET /produtos`: sem nome, lista tudo |
| `@RequestParam(defaultValue = "100") Double maximo` | usa o valor padrão | `baratos`: sem limite, "barato" é até 100 |

A conversão de tipo funciona como no `@PathVariable`: `?minimo=abc` num parâmetro `Double` responde `400` antes de o seu método rodar.

### Filtro opcional: quando o parâmetro não vem

Com `required = false`, o mesmo endereço atende dois pedidos: `GET /produtos` (tudo) e `GET /produtos?nome=tec` (filtrado). Quem decide qual consulta usar é o Controller:

```java
@GetMapping
public List<Produto> listar(@RequestParam(required = false) String nome) {
    if (nome == null || nome.isBlank()) {
        return repository.findAllByOrderByNomeAsc();
    }
    return repository.findByNomeContainingIgnoreCase(nome);
}
```

O `isBlank()` cobre o caso `?nome=` (parâmetro presente, mas vazio): ele é tratado como "sem filtro". E, como no módulo 08, um filtro que não encontra nada responde `200 []`, nunca `404`.

### O limite: métodos com nome de três linhas

A gramática de nomes é ótima até certo ponto. Imagine buscar produtos por parte do nome, numa faixa de preço, com custo máximo, ordenados por preço e depois por nome:

```java
List<Produto> findByNomeContainingIgnoreCaseAndPrecoBetweenAndCustoLessThanEqualOrderByPrecoAscNomeAsc(
        String nome, Double minimo, Double maximo, Double custoMaximo);
```

Funciona, mas ninguém consegue ler. E se cada filtro for opcional, você precisa de um método para cada combinação: com três filtros opcionais, são oito métodos. Para esses casos o Spring Data oferece outras ferramentas, como a anotação `@Query`, em que você escreve a consulta por extenso. Ela existe, mas fica fora desta trilha: aqui, o objetivo é reconhecer o ponto em que o nome deixou de ajudar.

**Regra de ouro: se o nome do método não cabe numa frase que você falaria em voz alta, ele ficou grande demais.**

> **Cheiro de código.** O `listar` agora tem um `if` que escolhe qual consulta chamar, e o `listarPorFaixaDePreco` tem uma regra ("o mínimo não pode passar do máximo"). Com mais filtros, essas decisões se multiplicam dentro do Controller. O [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/) volta a esse crescimento.

## Exemplo guiado

- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): quatro query methods, cada um com o SQL aproximado num comentário.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): `GET /produtos?nome=`, `GET /produtos/faixa-de-preco` e `GET /produtos/baratos`, mais o CRUD do módulo 09.
- [data.sql](exemplo/src/main/resources/data.sql): oito produtos com nomes e preços variados, para os filtros terem o que filtrar.
- [requisicoes.http](exemplo/requisicoes.http): cada filtro, com e sem parâmetros, e os casos de `400`.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. No `ProdutoRepository`, leia cada nome de método em voz alta, como uma frase em português, e compare com o comentário.
2. No terminal, logo depois de subir, confira que não houve erro: se algum nome estivesse errado, a API nem subiria.
3. No `ProdutoController`, para cada rota nova, identifique qual dos três jeitos de `@RequestParam` foi usado e por quê.
4. Rode o `requisicoes.http` de cima para baixo e, a cada filtro, olhe o `where` que aparece no terminal.

Experimente: no `ProdutoRepository`, troque `findByNomeContainingIgnoreCase` por `findByNomeeContainingIgnoreCase` (dois "e") e ajuste a chamada no Controller. O código compila, mas a API não sobe. Leia a mensagem no terminal e descubra o motivo. Desfaça e, com a API no ar, chame `/produtos/faixa-de-preco?minimo=50` sem o `maximo`: qual status volta, e o que o terminal registra? Confira suas respostas em "Erros comuns".

## Exercícios

1. [EXERCICIO-01-traduzindo-nomes.md](exercicios/EXERCICIO-01-traduzindo-nomes.md) (fixação): traduzir nomes de métodos para português e SQL, e o contrário.
2. [EXERCICIO-02-filtros-do-catalogo.md](exercicios/EXERCICIO-02-filtros-do-catalogo.md) (aplicação): filtro por gênero e por período de lançamento no catálogo de filmes.
3. [EXERCICIO-03-filtros-combinados.md](exercicios/EXERCICIO-03-filtros-combinados.md) (desafio): três filtros opcionais combinados na mesma rota, e a explosão de combinações.

## Auto-avaliação

- [ ] Rodei o `requisicoes.http` e conferi no terminal o `where` de cada filtro
- [ ] Sei desmontar um nome como `findByPrecoLessThanEqualOrderByPrecoAsc` em pedaços e dizer o SQL de cada um
- [ ] Sei escolher entre `@RequestParam` obrigatório, `required = false` e `defaultValue`
- [ ] Sei explicar a diferença entre `@PathVariable` e `@RequestParam`
- [ ] Sei explicar por que filtrar no banco é melhor que `findAll` + `for`
- [ ] Sei dizer quando um nome de método ficou grande demais

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| A API não sobe: `No property 'nomee' found for type 'Produto'; Did you mean 'nome'` | O nome do método cita um atributo que não existe na entidade. O Spring confere todos os nomes na inicialização |
| `400` e, no terminal, `Required request parameter 'maximo' for method parameter type Double is not present` | Faltou um parâmetro obrigatório. Mande o parâmetro, ou use `required = false` / `defaultValue` se ele puder faltar |
| O filtro por nome não acha "Teclado" quando você manda `tec` | Faltou o `IgnoreCase`: sem ele, a comparação diferencia maiúsculas de minúsculas |
| O filtro responde `404` quando não encontra nada | Alguém colocou um `if (lista.isEmpty())`. Filtro sem resultado é `200 []` |
| `findByPrecoBetween` declarado com um parâmetro só impede a API de subir | Cada palavra-chave consome um número certo de parâmetros: `Between` consome dois, `LessThan` consome um |

Este módulo fecha o bloco CRUD e consultas (08 a 10). Antes de seguir, vale fazer a [revisão do bloco](../revisoes/README.md), que mistura o que ele ensinou.

---

Anterior: [Módulo 09](../modulo-09-update-e-delete/) | Próximo: [Módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/)
