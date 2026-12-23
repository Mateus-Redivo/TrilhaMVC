# Módulo 14 — Limites do Controller

A API da loja está completa: CRUD, filtros, validação, erros padronizados, categorias. Passaram-se alguns meses, e o cliente fez pedidos: não vender abaixo do custo, reajustar preços por percentual, simular o parcelamento no cartão. Cada pedido virou mais um trecho do `ProdutoController`, e tudo funciona. Este módulo não ensina uma anotação nova. Ele relê esse Controller com calma e mostra o ponto em que só três partes (Model, View e Controller) já não bastam.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Reconhecer regra de negócio escondida no Controller
- [ ] Explicar por que o Controller não é o lugar de cálculos e decisões do negócio
- [ ] Identificar os sintomas que pedem uma camada nova: Controller gordo, regra duplicada e divergente, entidade decidindo a própria View
- [ ] Descrever, sem implementar, o que seria uma camada de serviço

## Pré-requisitos

[Módulo 13](../modulo-13-relacionamentos/) concluído: a loja tem produtos ligados a categorias, rotas aninhadas e o `GlobalExceptionHandler` do módulo 12.

## Conceito

### O Controller contado linha a linha

Qual é o trabalho do Controller? Desde o módulo 02, a resposta é uma frase: **receber a requisição, acionar o Model e devolver a resposta**. Vamos conferir quanto do `ProdutoController` do exemplo ainda cabe nessa frase.

Cada linha de código dos métodos foi classificada pelo que ela faz:

| Tipo | O que é | Exemplo |
| --- | --- | --- |
| **HTTP** | Rota, parâmetros, corpo, status, resposta | `@PostMapping`, `return ResponseEntity.ok(...)` |
| **Dados** | Buscar ou gravar pelo Repository | `repository.findById(id)`, `repository.save(produto)` |
| **Montagem** | Copiar valores de um objeto para outro | `produto.setNome(dados.getNome())` |
| **Regra** | Decidir ou calcular algo do negócio | `if (preco < custo)`, `preco * (1 + percentual / 100)` |

Um exemplo, o `buscar`, é todo trabalho de Controller:

```java
@GetMapping("/{id}")                                                        // HTTP
public Produto buscar(@PathVariable Long id) {                              // HTTP
    return repository.findById(id)                                          // Dados
            .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));   // Dados
}
```

Feita a mesma conta no arquivo inteiro, o resultado é este:

| Método | Linhas | HTTP | Dados | Montagem | Regra |
| --- | --- | --- | --- | --- | --- |
| `listar`, `listarPorFaixaDePreco`, `listarBaratos`, `buscar`, `remover` | 24 | 14 | 9 | 0 | 1 |
| `cadastrar` (POST) | 14 | 4 | 3 | 2 | 5 |
| `atualizar` (PUT) | 19 | 3 | 5 | 5 | 6 |
| `alterar` (PATCH) | 21 | 6 | 3 | 6 | 6 |
| `reajustar` | 15 | 5 | 3 | 1 | 6 |
| `simularParcelamento` | 18 | 9 | 2 | 0 | 7 |
| **Total** | **111** | **41** | **25** | **14** | **31** |

Os métodos do módulo 13 (a primeira linha da tabela) são quase só HTTP e dados. Os que cresceram com os pedidos do cliente são outra história: no `reajustar` e no `simularParcelamento`, a maior parte das linhas é regra. Menos de 40% do Controller faz o trabalho que o nome promete.

### A `duracao-total` do módulo 01, de volta

No exercício 03 do módulo 01, a rota `GET /musicas/duracao-total` não coube direito em lugar nenhum. Não era da `Musica`, porque não fala de **uma** música. Não era do `MusicaRepository`, porque não é guardar nem buscar. Sobrou o Controller, que deveria só receber e responder. O gabarito deixou a pergunta em aberto num comentário.

O `reajustar` e o `simularParcelamento` são a mesma pergunta, maiores. Calcular um preço novo, arredondar, conferir o custo: nada disso é HTTP, nada disso é guardar dados, e a entidade sozinha não resolve, porque a operação envolve buscar no banco, decidir e gravar. Falta um lugar para **o que o sistema faz**, separado de **como o pedido chega** (Controller) e de **onde os dados ficam** (Repository).

### Os sintomas

Pense numa cozinha de restaurante em que o garçom, para ganhar tempo, começa a temperar os pratos no caminho até a mesa. No começo é só uma pitada de sal. Meses depois, cada garçom tempera de um jeito, e o mesmo prato chega diferente em cada mesa. O Controller é o garçom: o sintoma não é ele trabalhar muito, é ele fazer o trabalho da cozinha.

**Controller gordo.** A tabela acima. Um método de Controller com 15 linhas de regra é difícil de ler, de testar e de mudar sem quebrar o HTTP junto.

**Regra duplicada e divergente.** A regra "o preço não pode ficar abaixo do custo" aparece em quatro métodos, escrita quatro vezes. Repare só nas mensagens:

```text
POST       "o preco nao pode ser menor que o custo"
PUT        "preco abaixo do custo"
PATCH      "o preco nao pode ser menor que o custo"
reajuste   "o reajuste deixaria o preco abaixo do custo"
```

Se as mensagens divergem, as condições também podem divergir. E divergem: o exercício 02 pede para você achar onde. Com a regra "nome não pode repetir" acontece o mesmo: o POST confere de um jeito, o PUT de outro e o PATCH não confere.

> **Cheiro de código.** Os módulos anteriores já tinham apontado esses cheiros. O [módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/) deixou as regras do PATCH escritas duas vezes; o [módulo 12 — Tratamento de erros](../modulo-12-tratamento-de-erros/) deixou o PUT sem a regra do nome repetido. Aqui eles se acumularam.

**Regra presa no HTTP.** Imagine o próximo pedido: "reajustar todos os preços em 5% toda madrugada, automaticamente". Não existe requisição de madrugada. A regra do reajuste está dentro de um método que recebe `@PathVariable` e devolve `ResponseEntity`, então não dá para usá-la fora de uma rota sem copiar o código de novo.

**Entidade decidindo a própria View.** No módulo 07, a entidade `Produto` ganhou `@JsonIgnore` e `WRITE_ONLY` para escolher o que sai no JSON. Funciona enquanto existe **uma** forma de mostrar um produto. A simulação de parcelamento não é um produto e precisou de um `Map` montado à mão no Controller, sem nenhuma classe dizendo que campos ela tem.

### O que o MVC resolve, e o que ele não resolve

| Pergunta | Quem responde no MVC desta trilha |
| --- | --- |
| O que é um produto? | Model: a entidade `Produto` |
| Onde os produtos ficam guardados? | Model: o `ProdutoRepository` |
| Como o pedido chega e como a resposta sai? | Controller |
| Que formato tem a resposta? | View: o JSON, decidido por anotações na entidade |
| Onde mora uma regra que busca, decide e grava? | **Ninguém.** Acaba no Controller |
| Onde mora uma regra usada por várias rotas? | **Ninguém.** Acaba copiada em cada rota |
| Que classe representa uma resposta que não é uma entidade? | **Ninguém.** Acaba num `Map` |

As quatro primeiras linhas são o que você aprendeu na trilha, e o MVC resolve bem. As três últimas são o limite dele.

**Regra de ouro: o Controller traduz HTTP. Ele recebe, chama quem sabe fazer e responde. Decidir o negócio não é trabalho dele.**

### Prévia da próxima trilha: Service e DTO

A solução mais comum para esse limite é uma camada a mais entre o Controller e o Repository, a **camada de serviço**. O diagrama mostra a ideia:

```mermaid
flowchart LR
    C["Controller<br>recebe e responde"] --> S["Service<br>regras do negócio"]
    S --> R["Repository<br>guarda e busca"]
    R --> M["Model<br>o que é cada coisa"]
    J["Tarefa da madrugada"] --> S
```

Repare na seta de baixo: com a regra no Service, a tarefa da madrugada chama o mesmo código que a rota chama. Só como ilustração (isto **não** existe no exemplo), o reajuste ficaria assim:

```java
// Controller: só HTTP
@PostMapping("/{id}/reajuste")
public Produto reajustar(@PathVariable Long id, @RequestBody PedidoDeReajuste pedido) {
    return produtoService.reajustar(id, pedido.getPercentual());
}

// Service: só a regra, sem nenhuma anotação de HTTP
public Produto reajustar(Long id, double percentual) {
    Produto produto = buscarOuFalhar(id);
    double novoPreco = arredondar(produto.getPreco() * (1 + percentual / 100));
    garantirPrecoNaoAbaixoDoCusto(novoPreco, produto.getCusto());
    produto.setPreco(novoPreco);
    return repository.save(produto);
}
```

O `garantirPrecoNaoAbaixoDoCusto` seria escrito **uma** vez e chamado pelo POST, pelo PUT, pelo PATCH e pelo reajuste. O `PedidoDeReajuste` do exemplo acima é um **DTO** (*Data Transfer Object*): uma classe feita só para o formato de entrada ou de saída de uma rota. É a resposta ao conflito do módulo 07 e ao `Map` do parcelamento. Service e DTO são o assunto da trilha de arquitetura em Camadas.

## Exemplo guiado

- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): o Controller do módulo 13 com os pedidos do cliente (comentados com o mês de cada pedido).
- [requisicoes.http](exemplo/requisicoes.http): prova que tudo funciona, rota por rota, incluindo casos que respondem diferente do que você talvez espere.
- O resto do projeto ([Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java), [CategoriaController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/CategoriaController.java), o pacote `exception`, o [data.sql](exemplo/src/main/resources/data.sql)) é igual ao do módulo 13.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Leia os métodos `listar`, `buscar` e `remover`. Diga em voz alta o que cada linha faz: quase tudo é HTTP ou dados.
2. Leia o `reajustar` e o `simularParcelamento`. Marque, com o dedo na tela, cada linha que continuaria igual se o pedido chegasse por outro caminho que não uma requisição HTTP.
3. Procure a palavra `custo` no arquivo inteiro e conte em quantos métodos ela aparece.
4. Rode o `requisicoes.http` de cima para baixo. Anote as respostas da seção "Substituição (PUT)" e da seção "Alteração parcial (PATCH)". Alguma delas contradiz outra?

Experimente: o cliente mudou de ideia e agora aceita vender **até 5% abaixo do custo** em promoções. Faça essa mudança no exemplo. Quantos lugares você precisou alterar? Tem certeza de que achou todos? Depois disso, mande `PATCH /produtos/1` com `{ "preco": 50.0 }` e compare com a sua regra nova. Antes de ler "Erros comuns", explique por que esse PATCH passa.

## Exercícios

1. [EXERCICIO-01-controller-gordo.md](exercicios/EXERCICIO-01-controller-gordo.md) (fixação): classificar, linha a linha, o que não é responsabilidade do Controller.
2. [EXERCICIO-02-regra-duplicada.md](exercicios/EXERCICIO-02-regra-duplicada.md) (aplicação): achar as cópias de uma mesma regra e as diferenças entre elas.
3. [EXERCICIO-03-proposta-de-camada.md](exercicios/EXERCICIO-03-proposta-de-camada.md) (desafio): propor, no papel, para onde cada trecho iria.

## Auto-avaliação

- [ ] Sei dizer, em uma frase, qual é o trabalho do Controller
- [ ] Sei classificar uma linha como HTTP, dados, montagem ou regra
- [ ] Sei explicar por que a `duracao-total` do módulo 01 não cabia em nenhuma das três partes
- [ ] Achei no exemplo pelo menos uma regra escrita de formas diferentes em dois métodos
- [ ] Sei explicar por que uma regra dentro de um método de Controller não pode ser reaproveitada fora do HTTP
- [ ] Sei descrever o papel de um Service e de um DTO sem escrever código

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| "O Controller funciona, então está certo" | Funcionar é o mínimo. O exemplo inteiro funciona, e mesmo assim a regra do custo responde diferente conforme a rota |
| "É só criar um método `private` no Controller com a regra" | Resolve a cópia dentro da classe, mas a regra continua presa numa classe de HTTP. O `CategoriaController` ou uma tarefa sem requisição ainda não conseguem usá-la |
| "É só colocar a regra na entidade" | Serve para regras sobre **um** objeto (o preço contra o custo do próprio produto). Não serve para regras que precisam do banco, como "o nome não pode repetir": a entidade não conhece o Repository |
| O PATCH com só o preço passa por baixo do custo | A condição do PATCH só confere quando o preço **e** o custo vêm no corpo. Cópias de uma regra divergem justamente nesses detalhes |
| "Então tudo vira Service, inclusive a validação" | Regras de formato da entrada (campo obrigatório, tamanho, número positivo) continuam na Bean Validation do módulo 11. O Service fica com as regras do negócio |

Este módulo fecha o bloco Robustez e relações (11 a 14). Antes de seguir, vale fazer a [revisão do bloco](../revisoes/README.md), que mistura o que ele ensinou.

---

Anterior: [Módulo 13](../modulo-13-relacionamentos/) | Próximo: [Módulo 15 — Estudo de caso](../modulo-15-estudo-de-caso/)
