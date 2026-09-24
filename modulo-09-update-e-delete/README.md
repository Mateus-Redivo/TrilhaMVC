# Módulo 09 — Update e Delete

Cadastrar e consultar resolve metade da vida de um sistema. A outra metade é mudar de ideia: o preço subiu, o nome estava errado, o produto saiu de linha. Com o PUT, o PATCH e o DELETE o CRUD fica completo, e com eles aparecem perguntas que o POST e o GET nunca fizeram: substituir tudo ou só uma parte? E se o recurso não existir? E se o cliente mandar a mesma requisição duas vezes?

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Implementar PUT (substituição) e PATCH (alteração parcial)
- [ ] Implementar DELETE com o status correto
- [ ] Explicar idempotência e por que ela importa
- [ ] Tratar o caso de atualizar ou remover um id inexistente

## Pré-requisitos

[Módulo 08](../modulo-08-create-e-read/) concluído: você escreve buscas com `findById`, `map` e `orElse`, e lê uma lambda.

## Conceito

### PUT × PATCH com o mesmo exemplo

Qual é a diferença entre preencher uma ficha nova e passar corretivo num campo da ficha antiga? É a diferença entre PUT e PATCH. O **PUT** manda o recurso inteiro e **substitui** o que havia. O **PATCH** manda só o que muda e **preserva** o resto.

Parta do Teclado do `data.sql` (nome `Teclado`, preço `150.0`, custo `90.0`) e mande o mesmo corpo pelos dois verbos:

```json
{ "preco": 200.0 }
```

| | `PUT /produtos/1` | `PATCH /produtos/1` |
| --- | --- | --- |
| O que o corpo significa | "o produto 1 agora é exatamente isto" | "no produto 1, mude só isto" |
| `nome` depois | recusado: `400`, o nome é obrigatório | `Teclado` (não veio, fica como estava) |
| `preco` depois | (não chegou a mudar) | `200.0` |
| `custo` depois | (não chegou a mudar) | `90.0` |
| Campo ausente no corpo | vira `null` | continua como estava |

No PUT, quem esquecer um campo apaga esse campo. Por isso o PUT do exemplo valida o corpo como o POST: nome e preço precisam vir. O `custo` é opcional, então um PUT sem ele passa, e o custo vira `null`. Não é defeito: é o que "substituir" significa.

| Verbo | Corpo | Serve para | Exemplo real |
| --- | --- | --- | --- |
| PUT | O recurso completo | Tela de edição que mostra e reenvia todos os campos | "Salvar alterações" no cadastro do produto |
| PATCH | Só os campos que mudam | Ações pontuais | Botão "alterar preço" |

### Buscar, alterar, salvar

Como se atualiza um produto com o Spring Data? Não existe um método `update`. O `save` que você usa no POST faz as duas coisas: se o objeto **não tem id**, ele insere; se **tem id** de uma linha que existe, ele atualiza. O jeito seguro de atualizar é sempre o mesmo, em três passos. O diagrama mostra o caminho do PUT:

```mermaid
flowchart LR
    A["PUT /produtos/1<br>+ corpo"] --> B["findById(1)"]
    B -->|caixa vazia| C["404"]
    B -->|achou| D["copia os campos<br>do corpo para<br>o existente"]
    D --> E["save(existente)"]
    E --> F["200 + produto<br>atualizado"]
```

O que notar: quem vai para o `save` é o produto **que veio do banco** (com o id e a `dataCadastro` verdadeiros), não o objeto que chegou no corpo. No terminal, o `show-sql` mostra os dois passos: um `select ... where p1_0.id=?` e depois um `update produto set custo=?,data_cadastro=?,nome=?,preco=? where id=?`.

No código, os três passos cabem numa lambda de várias linhas. Quando a lambda precisa de mais de uma instrução, ela ganha chaves e um `return`, exatamente como o corpo de um método:

```java
return repository.findById(id)
        .map(existente -> {
            existente.setNome(dados.getNome());
            existente.setPreco(dados.getPreco());
            existente.setCusto(dados.getCusto());
            return ResponseEntity.ok(repository.save(existente));
        })
        .orElse(ResponseEntity.notFound().build());
```

### PATCH: `null` quer dizer "não veio"

Como o PATCH sabe quais campos o cliente mandou? Quando o JSON não traz `"custo"`, o Jackson nem chama o `setCusto`, e o atributo fica `null`. Como `preco` e `custo` são `Double` (objeto) e não `double` (primitivo), `null` é um valor possível, e aqui ele quer dizer "não enviado". O PATCH copia só o que não é `null`:

```java
if (dados.getPreco() != null) {
    existente.setPreco(dados.getPreco());
}
```

Com `double`, isso seria impossível: um preço ausente chegaria como `0.0`, e o PATCH não teria como distinguir "não mandou o preço" de "o produto agora é de graça". Esta é a razão prática da troca de `double` por `Double` feita no módulo 03.

Essa convenção tem um preço: pelo PATCH, o cliente não consegue **apagar** um campo, porque mandar `"custo": null` é igual a não mandar nada. Para apagar o custo, use o PUT.

> **Cheiro de código.** As regras "nome obrigatório" e "preço não negativo" agora estão escritas três vezes: no POST, no PUT e, de um jeito um pouco diferente, no PATCH. Se a regra mudar, você precisa lembrar dos três lugares. O [módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/) resolve a maior parte, e o [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/) discute o que sobra.

### O id do corpo × o id da URL

Parece mais curto escrever o PUT assim:

```java
@PutMapping("/{id}")
public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
    return ResponseEntity.ok(repository.save(dados));   // ERRADO: ignora o id da URL
}
```

Esse código salva o objeto do corpo, e o `save` decide pelo id **do corpo**:

| O corpo trouxe | O que acontece |
| --- | --- |
| Nenhum id | O `save` **insere** um produto novo. O PUT virou um POST |
| `"id": 2` numa requisição para `/produtos/1` | O `save` atualiza o produto **2**. O cliente pediu uma coisa e alterou outra |
| `"id": 99`, que não existe | `ObjectOptimisticLockingFailureException` no terminal e `500` na resposta |

Além disso, a `dataCadastro` seria sobrescrita pela data de agora. No exemplo, o `id` é `READ_ONLY` desde o módulo 08, então o id do corpo nem chega ao Java, e o padrão "buscar, alterar, salvar" garante o resto.

**Regra de ouro: quem diz qual recurso muda é a URL. O corpo diz só como ele fica.**

### DELETE e o `204`

O DELETE confere se o produto existe (`existsById`), responde `404` se não existe e, se existe, remove (`deleteById`) e responde `204 No Content`. Por que `204` e não `200`? Porque não há nada para mostrar: o produto não existe mais. O status sozinho já diz "deu certo".

### Idempotência

O que acontece se o cliente mandar a mesma requisição duas vezes? Isso é comum: a internet oscilou, o usuário clicou duas vezes, o app tentou de novo. Uma operação é **idempotente** quando repeti-la deixa o servidor no mesmo estado que fazê-la uma vez só. Pense no botão do elevador: apertar dez vezes não chama dez elevadores. Já o "adicionar ao carrinho" apertado duas vezes põe dois itens.

| Verbo | Idempotente? | Por quê |
| --- | --- | --- |
| GET | Sim | Não altera nada |
| PUT | Sim | Substituir pelo mesmo conteúdo duas vezes dá o mesmo resultado |
| DELETE | Sim | Depois da primeira vez o produto não existe; a segunda não muda isso |
| POST | Não | Cada POST cria um produto novo, com um id novo |
| PATCH | Depende | `{"preco": 200.0}` é idempotente; `{"acrescimo": 10}` (some 10 ao preço) não é |

O DELETE repetido costuma confundir: a primeira resposta é `204` e a segunda é `404`. As respostas diferem, mas o **estado do servidor** é o mesmo depois de uma ou de duas chamadas: sem o produto. Idempotência fala do estado, não da resposta. Na prática, isso quer dizer que o cliente pode repetir com segurança um PUT ou um DELETE que falhou no meio do caminho; um POST, não.

## Exemplo guiado

- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): o CRUD completo, com `atualizar` (PUT), `alterar` (PATCH) e `remover` (DELETE).
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): a entidade do módulo 08, sem mudança. Repare nos tipos `Double`, que tornam o PATCH possível.
- [data.sql](exemplo/src/main/resources/data.sql): os três produtos iniciais.
- [requisicoes.http](exemplo/requisicoes.http): PUT repetido, PATCH campo a campo, id no corpo, DELETE repetido e POST repetido.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Compare o `atualizar` com o `cadastrar`: os três `if`s são os mesmos. Depois compare com os dois `if`s do `alterar` e diga o que mudou.
2. Leia a lambda do `atualizar` e aponte onde está cada passo: buscar, alterar, salvar.
3. No `alterar`, encontre os três `if (... != null)` e explique por que eles não existem no PUT.
4. Rode o `requisicoes.http` de cima para baixo com a API recém-iniciada, olhando também o terminal: repare no `select` seguido de `update` em cada PUT e PATCH.

Experimente: rode o mesmo PUT do Teclado duas vezes e confira que a resposta é igual; depois rode o mesmo POST da Webcam duas vezes e veja dois produtos. Em seguida, mande o PUT sem o `custo`, abra o console do H2 (`http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:loja`) e rode `SELECT * FROM PRODUTO`. Para onde foi o custo do Teclado? Faça o mesmo teste com um PATCH que só traz o preço e compare antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-put-ou-patch.md](exercicios/EXERCICIO-01-put-ou-patch.md) (fixação): classificar pedidos de alteração e prever o que acontece com cada campo.
2. [EXERCICIO-02-crud-completo.md](exercicios/EXERCICIO-02-crud-completo.md) (aplicação): completar o catálogo de filmes com PUT, PATCH e DELETE.
3. [EXERCICIO-03-patch-seguro.md](exercicios/EXERCICIO-03-patch-seguro.md) (desafio): consertar um PATCH que apaga campos e provar o conserto com requisições.

## Auto-avaliação

- [ ] Rodei o `requisicoes.http` inteiro e conferi o custo no console do H2 depois do PUT sem custo
- [ ] Sei explicar a diferença entre PUT e PATCH com o mesmo corpo de exemplo
- [ ] Sei escrever o padrão "buscar, alterar, salvar" com uma lambda de várias linhas
- [ ] Sei explicar por que o PATCH depende de `Double` e não funcionaria com `double`
- [ ] Sei dizer por que o id da URL vale mais que o id do corpo, e o que o `save(dados)` faria de errado
- [ ] Sei explicar por que o DELETE é idempotente mesmo respondendo `204` e depois `404`

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| Depois de um PUT, o custo (ou outro campo opcional) sumiu | O PUT substitui tudo: campo que não veio vira `null`. Para mudar só uma parte, use PATCH |
| Um PATCH com só `{"preco": 70.0}` apagou o nome | O PATCH está copiando todos os campos sem checar `!= null`, ou a entidade usa tipos primitivos (`double`, `int`) |
| O PUT criou um produto novo em vez de atualizar | O código fez `save(dados)` com o objeto do corpo, que não tem id. Busque o existente e copie os campos |
| `ObjectOptimisticLockingFailureException: Row was already updated or deleted ...` e `500` | Chegou ao `save` um objeto com um id que não existe no banco, em geral vindo do corpo |
| `local variables referenced from a lambda expression must be final or effectively final` | Dentro de uma lambda você tentou mudar uma variável local declarada fora dela. Faça a alteração no objeto (`existente.setX`) ou calcule o valor antes da lambda |

---

Anterior: [Módulo 08](../modulo-08-create-e-read/) | Próximo: [Módulo 10 — Consultas derivadas e filtros](../modulo-10-consultas-derivadas/)
