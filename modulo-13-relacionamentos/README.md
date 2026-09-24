# Módulo 13 — Relacionamentos entre entidades

Uma loja de verdade não tem só produtos soltos: tem categorias, e cada produto pertence a uma delas. Uma playlist tem músicas, um pedido tem itens, uma turma tem alunos. Até aqui cada entidade vivia sozinha na sua tabela. Agora o Model aprende a dizer "este produto é da categoria 2", e você vai ver que essa ligação mexe no banco, no JSON e nas rotas ao mesmo tempo.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Mapear um relacionamento um-para-muitos com `@ManyToOne` e `@OneToMany(mappedBy)`
- [ ] Explicar o que é a chave estrangeira e por que o lado `@ManyToOne` é o dono do relacionamento
- [ ] Cortar o JSON infinito escolhendo entre `@JsonIgnore`, `@JsonIgnoreProperties` e o par `@JsonManagedReference`/`@JsonBackReference`
- [ ] Criar rotas aninhadas como `/categorias/{id}/produtos`
- [ ] Decidir o que acontece quando alguém tenta apagar um "pai" que ainda tem "filhos"

## Pré-requisitos

[Módulo 12](../modulo-12-tratamento-de-erros/) concluído: a loja tem CRUD completo, validação com Bean Validation e um `GlobalExceptionHandler` que devolve todo erro no mesmo formato (`mensagem`, `momento`, `status` e, às vezes, `campos`).

## Conceito

### Relacionamento no banco: a chave estrangeira

Como um produto "sabe" a sua categoria? O primeiro impulso é um atributo de texto: `String categoria = "Teclados e mouses"`. Funciona no primeiro dia. No segundo, alguém cadastra `"teclados e mouse"`, e agora existem duas categorias que deveriam ser uma. No terceiro, a loja renomeia a categoria, e você precisa alterar centenas de produtos.

A solução dos bancos relacionais é guardar a categoria **uma vez só**, na sua própria tabela, e fazer cada produto apontar para ela pelo **id**. Pense na ficha de um aluno na secretaria: ela não copia os dados da turma inteira, só anota "turma 3". Quem quiser saber o resto vai até o armário da turma 3. Essa coluna que guarda o id de uma linha de outra tabela é a **chave estrangeira** (em inglês, *foreign key*).

O diagrama mostra as duas tabelas do exemplo e a ligação entre elas:

```mermaid
erDiagram
    CATEGORIA ||--o{ PRODUTO : "agrupa"
    CATEGORIA {
        bigint id PK
        varchar nome
    }
    PRODUTO {
        bigint id PK
        varchar nome
        float preco
        float custo
        timestamp data_cadastro
        bigint categoria_id FK
    }
```

Leia a linha entre elas assim: uma categoria agrupa zero ou muitos produtos; cada produto tem exatamente uma categoria. Repare que a coluna `categoria_id` está em `produto`, e não o contrário. Uma categoria com 50 produtos precisaria de 50 colunas para guardar os ids deles; já cada produto precisa guardar um id só.

**Regra de ouro: a chave estrangeira mora sempre do lado "muitos".**

Com `show-sql` ligado, o terminal mostra o que o Hibernate criou ao subir a API:

```text
Hibernate: create table produto (custo float(53), preco float(53) not null, categoria_id bigint not null, ...)
Hibernate: alter table if exists produto add constraint FKopu9jggwnamfv0c8k2ri3kx0a foreign key (categoria_id) references categoria
```

A segunda linha é a **restrição** de chave estrangeira: o próprio banco passa a recusar um produto com `categoria_id = 99` se a categoria 99 não existir. Ela tem outra consequência, que aparece no fim deste Conceito, na hora de apagar uma categoria.

### `@ManyToOne` primeiro, `@OneToMany` depois

No Java, ninguém escreve `Long categoriaId`. O produto guarda o **objeto** categoria, e o JPA cuida de traduzir isso para a coluna:

```java
// Em Produto: muitos produtos para uma categoria
@NotNull(message = "a categoria e obrigatoria")
@ManyToOne
@JoinColumn(name = "categoria_id")
private Categoria categoria;
```

`@ManyToOne` se lê a partir da classe onde ele está: "**muitos** produtos para **uma** categoria". `@JoinColumn` dá o nome da coluna de chave estrangeira. Como a coluna fica na tabela `produto`, este é o **lado dono** do relacionamento: é olhando para este atributo que o JPA decide o que gravar.

O caminho contrário é opcional. Se você quiser, a partir de uma categoria, navegar até os produtos dela, declare a lista:

```java
// Em Categoria: o espelho
@OneToMany(mappedBy = "categoria")
@JsonIgnore
private List<Produto> produtos = new ArrayList<>();
```

O `mappedBy = "categoria"` diz ao JPA: "esta lista não é uma ligação nova; ela é o reflexo do atributo `categoria` da classe `Produto`". Sem o `mappedBy`, o JPA acharia que são dois relacionamentos diferentes e criaria uma tabela extra, `categoria_produtos`, só para ligar os dois lados. A lista só é buscada no banco quando alguém chama `getProdutos()`; guarde esse detalhe para a próxima seção.

| | `@ManyToOne` (em `Produto`) | `@OneToMany(mappedBy)` (em `Categoria`) |
| --- | --- | --- |
| Lê-se como | Muitos produtos para uma categoria | Uma categoria para muitos produtos |
| Cria coluna? | Sim, `categoria_id` | Não |
| É o lado dono? | Sim: mudar este atributo muda o banco | Não: só reflete o que o outro lado gravou |
| É obrigatório? | Sim, sem ele não há relacionamento | Não, só serve para navegar no Java |

O exemplo mantém a lista em `Categoria` por dois motivos didáticos: você vê o `mappedBy` funcionando e vê, logo abaixo, o problema que ela causa no JSON. As rotas, porém, não usam a lista: preferem consultas no Repository, porque o SQL delas fica explícito. O nome de um query method pode atravessar o relacionamento: `findByCategoriaId` se lê "produtos cuja categoria tem este id" e vira `where categoria_id = ?`.

E como o cliente diz a categoria de um produto novo? Mandando um objeto só com o id:

```json
{
  "nome": "Livro de Java",
  "preco": 120.0,
  "categoria": { "id": 5 }
}
```

O Jackson monta um `Produto` com uma `Categoria` que tem id 5 e **nome nulo**. Esse objeto é só um esboço. Por isso o `cadastrar` do `ProdutoController` busca a categoria de verdade no `CategoriaRepository` e troca o esboço por ela: se não existir, responde `404`; se existir, a resposta sai com o nome preenchido. É também por isso que o `id` da `Categoria`, ao contrário do `id` do `Produto`, **não** é `READ_ONLY`: o corpo do produto precisa mandá-lo. Em troca, o `CategoriaController` descarta à mão um `id` que venha no cadastro de uma categoria.

> **Cheiro de código.** A busca da categoria (pegar o id, checar se veio, buscar, lançar `404`, associar) aparece igualzinha no `cadastrar` e no `atualizar`. É regra de negócio, não HTTP, e está copiada. O [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/) conta quantas cópias assim o Controller já acumulou.

### O JSON infinito e as formas de cortá-lo

O que acontece quando o Jackson transforma um `Produto` em JSON? Ele chama cada getter. `getCategoria()` devolve a categoria; para escrevê-la, chama `getProdutos()`; cada produto da lista tem `getCategoria()`, que tem `getProdutos()`... É como dois espelhos virados um para o outro: a imagem se repete até perder de vista.

O diagrama mostra o caminho que o Jackson percorre quando nada interrompe o ciclo:

```mermaid
flowchart LR
    P["Produto 1"] -->|getCategoria| C["Categoria 1"]
    C -->|getProdutos| L["lista: Produto 1, Produto 2..."]
    L -->|getCategoria| C
```

A seta de volta fecha um círculo: não existe um ponto em que o Jackson "termina". O Jackson 3 desiste quando o JSON passa de 500 níveis de profundidade. Nesse ponto ele já enviou parte da resposta, então o cliente recebe um JSON enorme, repetitivo e cortado no meio (às vezes até com status `200`), e o terminal registra:

```text
HttpMessageNotWritableException: Could not write JSON: Document nesting depth (501) exceeds the maximum allowed (500, from `StreamWriteConstraints.getMaxNestingDepth()`)
```

Para cortar o círculo, basta que um dos lados não seja escrito. Há três jeitos comuns:

| Forma | Onde fica | Efeito no JSON |
| --- | --- | --- |
| `@JsonIgnore` na lista | `Categoria.produtos` | A categoria nunca mostra os produtos; o produto mostra a categoria (`id` e `nome`) |
| `@JsonIgnoreProperties("produtos")` no atributo | `Produto.categoria` | O produto mostra a categoria sem a lista; a categoria, quando é o assunto principal, mostra a lista |
| `@JsonManagedReference` / `@JsonBackReference` | Um em cada lado | O lado "managed" é escrito e o lado "back" é omitido: mesmo efeito do `@JsonIgnore`, com duas anotações |

O exemplo usa a primeira forma, por um motivo prático: a lista de produtos de uma categoria já tem rota própria (`GET /categorias/{id}/produtos`). Mostrá-la também dentro de `GET /categorias` faria cada categoria carregar todos os seus produtos, mesmo quando o cliente só queria os nomes. O exercício 02 pede a segunda forma, para você sentir a diferença.

> **Cheiro de código.** De novo é a entidade decidindo como ela aparece na resposta, como no [módulo 07 — A View numa API](../modulo-07-a-view-numa-api/). Se duas telas precisarem de visões diferentes da mesma categoria, uma anotação fixa na entidade não atende as duas. O módulo 14 retoma esse conflito.

### Rotas aninhadas: `/categorias/{id}/produtos`

Como pedir "os produtos da categoria 1"? Poderia ser um filtro, `GET /produtos?categoriaId=1`. Mas quando um recurso é consultado dentro de outro, a URL pode mostrar essa hierarquia, como um caminho de pastas:

```java
// Em CategoriaController, que já tem @RequestMapping("/categorias")
@GetMapping("/{id}/produtos")
public List<Produto> listarProdutos(@PathVariable Long id) {
    if (!repository.existsById(id)) {
        throw new RecursoNaoEncontradoException("categoria", id);
    }
    return produtoRepository.findByCategoriaId(id);
}
```

A rota mora no `CategoriaController` porque começa com `/categorias`, e por isso ele recebe dois repositories no construtor. O `existsById` não está ali por enfeite: sem ele, `/categorias/99/produtos` responderia `200 []`, e o cliente concluiria que a categoria 99 existe e está vazia. Lista vazia continua não sendo erro, mas **categoria inexistente** é: `404`.

### Apagar o pai: o que acontece com os filhos

E se alguém mandar `DELETE /categorias/1`, e a categoria 1 tiver quatro produtos? A restrição de chave estrangeira não deixa: os produtos ficariam apontando para uma categoria que não existe. O banco recusa, o Spring lança uma `DataIntegrityViolationException`, e o handler genérico do módulo 12 responde `500`. O terminal mostra o motivo:

```text
Referential integrity constraint violation: "FKOPU9JGGWNAMFV0C8K2RI3KX0A: PUBLIC.PRODUTO FOREIGN KEY(CATEGORIA_ID) REFERENCES PUBLIC.CATEGORIA(ID) (CAST(1 AS BIGINT))"
```

Só que `500` quer dizer "erro nosso", e a API não tem defeito nenhum: o pedido é que não pode ser atendido. Existem três decisões possíveis, e escolher uma é regra de negócio:

| Decisão | Como | Quando faz sentido |
| --- | --- | --- |
| Recusar | Checar `existsByCategoriaId` antes e responder `409` | Quase sempre: ninguém perde dados sem querer |
| Apagar os filhos junto | Apagar os produtos antes (ou configurar cascata no JPA) | Filhos que não existem sem o pai, como os itens de um pedido |
| Desligar os filhos | Deixar `categoria_id` nulo nos produtos | Quando "sem categoria" é um estado válido (não é o caso aqui: a categoria é obrigatória) |

O exemplo recusa: `DELETE /categorias/1` responde `409` com `"categoria possui produtos e nao pode ser removida"`. A categoria só pode sair depois que seus produtos forem removidos ou mudarem de categoria.

## Exemplo guiado

- [Categoria.java](exemplo/src/main/java/com/trilhamvc/loja/model/Categoria.java): a entidade nova, com a lista `@OneToMany(mappedBy)` e o `@JsonIgnore` que corta o ciclo.
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): a entidade do módulo 12 com o atributo `categoria` (`@ManyToOne`, `@JoinColumn`, `@NotNull`).
- [CategoriaRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/CategoriaRepository.java) e [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): o Repository novo e os query methods `findByCategoriaId` e `existsByCategoriaId`.
- [CategoriaController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/CategoriaController.java): CRUD básico de categorias, a rota aninhada e o `DELETE` que recusa apagar uma categoria com produtos.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): o CRUD do módulo 12, agora buscando a categoria no `POST` e no `PUT`.
- [GlobalExceptionHandler.java](exemplo/src/main/java/com/trilhamvc/loja/exception/GlobalExceptionHandler.java): o mesmo do módulo 12, sem mudanças.
- [data.sql](exemplo/src/main/resources/data.sql): quatro categorias (a 4 sem produtos) e oito produtos ligados a elas.
- [requisicoes.http](exemplo/requisicoes.http): as rotas de categorias, a rota aninhada, o cadastro com categoria e os casos de erro.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. No terminal, logo depois de subir, ache o `create table produto` e o `alter table ... foreign key`: é a chave estrangeira nascendo.
2. Abra o `data.sql` e responda: por que as categorias são inseridas antes dos produtos?
3. Em `Produto` e `Categoria`, localize os dois lados do relacionamento e diga qual é o dono.
4. No `ProdutoController`, siga o `cadastrar` linha a linha, do esboço `{"id": 5}` até a categoria de verdade.
5. Rode o `requisicoes.http` de cima para baixo. Compare `GET /produtos/1` (traz a categoria) com `GET /categorias/1` (não traz os produtos).
6. Abra o console do H2 (`http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:loja`) e rode `SELECT * FROM PRODUTO`: a categoria aparece só como um número na coluna `CATEGORIA_ID`.

Resposta esperada de `GET /produtos/1` (a data muda):

```text
200 OK

{"categoria":{"id":1,"nome":"Teclados e mouses"},"dataCadastro":"22/09/2026 20:40","id":1,"nome":"Teclado","preco":150.0,"precoPix":135.0}
```

Experimente: em `Categoria`, comente o `@JsonIgnore` da lista, reinicie e faça `GET /produtos/1`. O que chega na resposta, e o que o terminal registra? Desfaça. Depois, no `CategoriaController`, comente o `if` do `existsByCategoriaId` e mande `DELETE /categorias/1`: qual status volta, e qual é a causa real no terminal? Por fim, no `cadastrar` do `ProdutoController`, comente a linha `produto.setCategoria(categoria);` e cadastre um produto: olhe o `nome` da categoria na resposta. Descubra os motivos antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-desenhando-relacoes.md](exercicios/EXERCICIO-01-desenhando-relacoes.md) (fixação): identificar relacionamentos, cardinalidade e lado dono em quatro domínios.
2. [EXERCICIO-02-categorias-e-produtos.md](exercicios/EXERCICIO-02-categorias-e-produtos.md) (aplicação): ligar produtos a categorias numa loja mais simples, cortando o ciclo com `@JsonIgnoreProperties`.
3. [EXERCICIO-03-playlist-com-musicas.md](exercicios/EXERCICIO-03-playlist-com-musicas.md) (desafio): playlist com músicas, rotas aninhadas e `409` ao apagar uma playlist com músicas.

## Auto-avaliação

- [ ] Sei explicar o que é uma chave estrangeira e em qual tabela ela fica
- [ ] Sei dizer qual lado é o dono do relacionamento e o que o `mappedBy` significa
- [ ] Provoquei o JSON infinito de propósito e sei três formas de cortá-lo
- [ ] Sei explicar por que o Controller busca a categoria em vez de salvar o `{"id": 5}` que veio no corpo
- [ ] Sei por que `/categorias/99/produtos` responde `404` e `/categorias/4/produtos` responde `200 []`
- [ ] Sei as três decisões possíveis ao apagar um pai com filhos, e qual o exemplo tomou

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| Resposta gigante e cortada, e no terminal `Document nesting depth (501) exceeds the maximum allowed (500...)` | JSON infinito: os dois lados do relacionamento estão sendo escritos. Corte um deles (`@JsonIgnore`, `@JsonIgnoreProperties` ou o par managed/back) |
| `DELETE` de uma categoria responde `500` e o terminal mostra `Referential integrity constraint violation` | A categoria ainda tem produtos e o banco protegeu a chave estrangeira. Cheque antes (`existsByCategoriaId`) e responda `409` |
| O produto é cadastrado, mas a resposta mostra `"categoria": {"id": 1, "nome": null}` | O Controller salvou o esboço que veio no corpo. Busque a categoria no Repository e associe a de verdade antes de salvar |
| O banco ganhou uma tabela `categoria_produtos` que ninguém pediu | Faltou o `mappedBy` no `@OneToMany`: o JPA entendeu que eram dois relacionamentos independentes |
| `/categorias/99/produtos` responde `200 []` | Faltou verificar se a categoria existe. Lista vazia é `200`; pai inexistente é `404` |

---

Anterior: [Módulo 12](../modulo-12-tratamento-de-erros/) | Próximo: [Módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/)
