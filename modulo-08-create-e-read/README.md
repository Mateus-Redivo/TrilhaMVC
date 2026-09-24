# Módulo 08 — Create e Read

Nos módulos 03 a 07 você estudou cada peça separada: a entidade, o Repository, as rotas, a requisição e a resposta, o JSON. Agora as peças trabalham juntas num fluxo completo: cadastrar um produto e consultá-lo, do início ao fim. De quebra, você conhece o `Optional`, a "caixa" que o `findById` devolve desde o módulo 04 e que até agora você abria com `orElse(null)`.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Implementar POST, GET de lista e GET por id sobre o Spring Data
- [ ] Usar `Optional` no lugar de `null`
- [ ] Aplicar `map` e `orElse` para montar a resposta
- [ ] Testar todos os caminhos pelo `requisicoes.http`

## Pré-requisitos

[Módulo 07](../modulo-07-a-view-numa-api/) concluído: você sabe controlar o que entra e o que sai no JSON com `@JsonIgnore` e `@JsonProperty(access = ...)`.

## Conceito

### O fluxo completo de um cadastro

CRUD é a sigla para as quatro operações básicas sobre dados: **C**reate (criar), **R**ead (ler), **U**pdate (atualizar) e **D**elete (remover). Este módulo cuida do C e do R; o [módulo 09 — Update e Delete](../modulo-09-update-e-delete/) cuida do U e do D.

Quando um cadastro termina de verdade? Não no `save`. O cliente precisa saber que deu certo, qual id o produto recebeu e onde encontrá-lo depois. O diagrama mostra a viagem completa, do POST até a consulta que usa o endereço devolvido:

```mermaid
sequenceDiagram
    participant C as Cliente
    participant PC as ProdutoController
    participant R as ProdutoRepository
    participant B as Banco (H2)
    C->>PC: POST /produtos {"nome":"Webcam","preco":190.0}
    PC->>PC: valida nome e preço (ifs)
    PC->>R: save(produto)
    R->>B: insert into produto ...
    B-->>R: id gerado: 4
    R-->>PC: produto com id 4
    PC-->>C: 201 Created + Location: /produtos/4
    C->>PC: GET /produtos/4
    PC->>R: findById(4)
    R-->>PC: Optional com o produto
    PC-->>C: 200 OK + JSON do produto
```

Repare que o cliente nunca inventa o endereço `/produtos/4`: ele recebe pronto no cabeçalho `Location` e só segue.

E quem escolhe o id? **O banco.** Mas e se o cliente mandar `"id": 1` no corpo do POST? Sem proteção, o objeto chega ao `save` com id 1 e o Spring Data entende "atualize o produto 1": um cadastro que sobrescreve outro produto. Por isso, desde o [módulo 07 — A "View" numa API](../modulo-07-a-view-numa-api/), o `id` do `Produto` tem `@JsonProperty(access = JsonProperty.Access.READ_ONLY)`: ele sai na resposta, mas nunca entra pela requisição.

> **Cheiro de código.** Os três `if`s de validação do `cadastrar` estão no Controller desde o módulo 01. Cada rota nova que recebe um produto (o PUT e o PATCH do módulo 09, por exemplo) vai precisar deles de novo. O [módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/) tira essa regra daqui.

### `findById` devolve `Optional`: por que não `null`

Por que o Spring Data não devolve simplesmente `null` quando o id não existe? Porque `null` é o jeito mais fácil de derrubar um programa Java. Lembra do Repository em memória do módulo 01? O `buscarPorId` devolvia `null` quando não encontrava, com um comentário prometendo que o módulo 08 trocaria isso por algo mais seguro. O problema do `null` é que ele é invisível:

```java
Produto produto = repository.buscarPorId(99);   // a assinatura não avisa que pode vir null
System.out.println(produto.getNome());           // NullPointerException, e a API responde 500
```

Nada no tipo `Produto` diz "cuidado, pode não ter nada aqui". Você só descobre quando o programa quebra.

O `Optional<Produto>` resolve isso colocando o aviso **no tipo**. Pense nele como **uma caixa que pode estar vazia**. O `findById` nunca devolve o produto solto: devolve a caixa. Para usar o produto, você precisa abrir a caixa, e para abrir precisa decidir o que fazer se ela estiver vazia. O compilador não deixa você pular essa etapa:

```java
Produto produto = repository.findById(id);   // não compila: Optional<Produto> não é Produto
```

### `Optional` passo a passo

Estes são os quatro métodos da caixa que você vai usar na trilha:

| Método | O que faz | Caixa com produto | Caixa vazia |
| --- | --- | --- | --- |
| `isPresent()` | Pergunta se tem algo dentro | `true` | `false` |
| `get()` | Tira o conteúdo da caixa | o produto | **lança `NoSuchElementException`** |
| `orElse(x)` | Tira o conteúdo, ou usa `x` se estiver vazia | o produto | `x` |
| `map(funcao)` | Transforma o conteúdo, sem abrir a caixa | nova caixa com o resultado | continua vazia |

O `get()` é a armadilha: chamado numa caixa vazia, ele quebra do mesmo jeito que o `null` quebrava. Só use depois de conferir com `isPresent()`. E o `orElse(null)` que você usou desde o módulo 04 é só um jeito de abrir a caixa e voltar para o mundo do `null`.

**Regra de ouro: nunca abra a caixa sem dizer o que fazer se ela estiver vazia.**

### Lambda: uma função sem nome

Como o `map` sabe o que fazer com o produto? Você diz a ele, entregando um pedaço de código. Pense num bilhete deixado para o porteiro: "se chegar encomenda, suba com ela". O porteiro só executa o bilhete se a encomenda chegar. Em Java, esse bilhete é uma **lambda**:

```java
produto -> ResponseEntity.ok(produto)
```

Leia a seta como "vira": "dado um produto, ele vira `ResponseEntity.ok(produto)`". À esquerda da seta fica o parâmetro (o nome é você quem escolhe); à direita, o resultado. É um método sem nome, escrito no próprio lugar em que é usado. Compare com o método que ela substitui:

```java
ResponseEntity<Produto> embrulhar(Produto produto) {
    return ResponseEntity.ok(produto);
}
```

Quando a lambda só repassa o parâmetro para um método, existe uma forma ainda mais curta, a **referência de método**: `ResponseEntity::ok` quer dizer exatamente `produto -> ResponseEntity.ok(produto)`. Os dois-pontos duplos significam "use este método aqui". Se a lambda precisar de mais de uma linha, ela ganha chaves e `return`; você vai ver isso no [módulo 09 — Update e Delete](../modulo-09-update-e-delete/).

### A mesma rota em três versões

As três versões abaixo fazem a mesma coisa: `GET /produtos/{id}` responde 200 com o produto ou 404.

**Versão 1**: `orElse(null)` + `if` (a do módulo 04)

```java
Produto produto = repository.findById(id).orElse(null);
if (produto == null) {
    return ResponseEntity.notFound().build();
}
return ResponseEntity.ok(produto);
```

**Versão 2**: `isPresent()` + `get()`

```java
Optional<Produto> resultado = repository.findById(id);
if (resultado.isPresent()) {
    return ResponseEntity.ok(resultado.get());
}
return ResponseEntity.notFound().build();
```

**Versão 3**: `map` + `orElse` (a do exemplo)

```java
return repository.findById(id)
        .map(produto -> ResponseEntity.ok(produto))   // ou .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
```

Na versão 3, o `map` troca o produto por uma resposta 200 **ainda dentro da caixa**. Depois o `orElse` abre a caixa: se havia produto, sai o 200; se estava vazia, o `map` nem executou e sai o 404. O fluxograma mostra os dois caminhos:

```mermaid
flowchart LR
    A["findById(id)"] --> B{"a caixa tem<br>um produto?"}
    B -->|sim| C["map: o produto vira<br>ResponseEntity.ok(produto)"]
    C --> D["orElse abre a caixa:<br>sai o 200"]
    B -->|não| E["map não faz nada:<br>a caixa continua vazia"]
    E --> F["orElse usa a alternativa:<br>sai o 404"]
```

O que notar: nos dois caminhos o código é o mesmo. Quem escolhe o caminho é o conteúdo da caixa, não um `if` escrito por você.

| | Versão 1 | Versão 2 | Versão 3 |
| --- | --- | --- | --- |
| Usa `null`? | Sim | Não | Não |
| Usa `if`? | Sim | Sim | Não |
| Se esquecer o caso vazio | `NullPointerException` | `NoSuchElementException` | Difícil esquecer: sem o `orElse` você não tem a resposta para devolver |

Nenhuma versão está errada. A versão 3 é a mais curta e não deixa esquecer o caso da caixa vazia. É por isso que ela vira o padrão daqui em diante.

### Lista vazia não é erro

O que responder quando alguém pede a lista e não há nada nela? `GET /produtos` numa loja sem produtos deve responder **`200` com `[]`**, nunca `404`. A pergunta "quais produtos existem?" tem uma resposta válida: nenhum. O `404` significa "o recurso que você pediu não existe", e a coleção `/produtos` existe, só está vazia. Um app que recebe `[]` mostra "nenhum produto cadastrado"; um app que recebe `404` conclui que errou o endereço. Por isso o `listar` devolve o `findAll()` direto, sem `if`.

## Exemplo guiado

- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): a entidade do módulo 07, sem mudança (`id` e `dataCadastro` `READ_ONLY`, custo `WRITE_ONLY`, `getPrecoPix`, `getMargem` com `@JsonIgnore`).
- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): a interface de uma linha do módulo 04, sem mudança.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): POST com 201, GET de lista e GET por id com `map`/`orElse`.
- [data.sql](exemplo/src/main/resources/data.sql): os três produtos iniciais, com custo e data de cadastro.
- [requisicoes.http](exemplo/requisicoes.http): todos os caminhos, os de sucesso e os de erro.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra o `Produto` e localize as anotações do Jackson. Para cada campo, responda: ele entra pela requisição? Sai na resposta?
2. No `ProdutoController`, leia o `cadastrar` de cima para baixo: três saídas de erro (`400`) e uma de sucesso (`201`).
3. Leia o `buscar` e diga em voz alta o que acontece com a caixa quando o id existe e quando não existe.
4. Rode o `requisicoes.http` de cima para baixo, com a API recém-iniciada, conferindo cada resposta com o comentário do bloco.

O `GET /produtos/1` deve responder assim (a data é a do momento em que a API subiu):

```json
{
  "dataCadastro": "22/09/2026 18:40",
  "id": 1,
  "nome": "Teclado",
  "preco": 150.0,
  "precoPix": 135.0
}
```

No POST da Webcam, confira o cabeçalho `Location: /produtos/4` e siga-o na requisição seguinte. No fim do arquivo, os cinco `DELETE` esvaziam a loja e o último `GET /produtos` responde `200` com `[]`.

Experimente: troque a versão 3 do `buscar` pela versão 2, mas **sem o `if`**: `return ResponseEntity.ok(repository.findById(id).get());`. Reinicie, busque o produto 1 e depois o 99. O primeiro funciona; o segundo responde `500`. Leia o terminal da API e descubra o motivo antes de ir para "Erros comuns". Depois volte para o `map`/`orElse` e repita a busca do 99.

## Exercícios

1. [EXERCICIO-01-optional-no-papel.md](exercicios/EXERCICIO-01-optional-no-papel.md) (fixação): prever resultados e reescrever trechos com `null` usando `Optional`.
2. [EXERCICIO-02-catalogo-de-filmes.md](exercicios/EXERCICIO-02-catalogo-de-filmes.md) (aplicação): Create e Read completos para um catálogo de filmes.
3. [EXERCICIO-03-get-com-map.md](exercicios/EXERCICIO-03-get-com-map.md) (desafio): reescrever as buscas do catálogo com `map`/`orElse` e criar uma rota que encadeia `map`.

## Auto-avaliação

- [ ] Rodei o `requisicoes.http` inteiro e cada resposta bateu com o comentário do bloco
- [ ] Sei explicar por que o cadastro responde `201` com `Location`, e quem escolhe o id
- [ ] Sei explicar o `Optional` como "uma caixa que pode estar vazia" e por que ele é mais seguro que `null`
- [ ] Sei ler a lambda `produto -> ResponseEntity.ok(produto)` em voz alta e escrever a forma curta `ResponseEntity::ok`
- [ ] Sei escrever a mesma busca nas três versões e dizer o que o `map` faz com a caixa vazia
- [ ] Sei justificar por que uma lista vazia responde `200 []` e não `404`

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| `NoSuchElementException: No value present` no terminal e `500` na resposta | `get()` chamado numa caixa vazia. Confira com `isPresent()` antes, ou use `map`/`orElse` |
| `incompatible types: java.util.Optional<...Produto> cannot be converted to ...Produto` | Você guardou o resultado do `findById` numa variável `Produto`. Ele devolve a caixa, não o produto |
| `incompatible types: ...HeadersBuilder<capture#1 of ?> cannot be converted to ...ResponseEntity<...Produto>` | Faltou o `.build()` em `ResponseEntity.notFound()`. Sem ele você tem um "montador" de resposta, não uma resposta |
| `GET /produtos` responde `404` quando não há produtos | Alguém colocou um `if (lista.isEmpty())`. Lista vazia é resposta válida: `200 []` |
| O POST com `"id": 1` sobrescreveu o produto 1 | Falta o `READ_ONLY` no `id`. Sem ele, o id do corpo chega ao `save`, que entende "atualizar" |

---

Anterior: [Módulo 07](../modulo-07-a-view-numa-api/) | Próximo: [Módulo 09 — Update e Delete](../modulo-09-update-e-delete/)
