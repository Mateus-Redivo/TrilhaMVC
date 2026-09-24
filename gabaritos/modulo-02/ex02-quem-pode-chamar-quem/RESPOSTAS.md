# Respostas — Exercício 02 do módulo 02

## Parte 1

| # | Viola? | Seta que o trecho cria | Por que é (ou não é) um problema |
| --- | --- | --- | --- |
| 1 | sim | `Model → Repository` | O Model passa a saber onde é guardado. E ainda dá `new`: cada chamada cria um Repository novo, com uma lista nova, e o produto "salvo" se perde logo em seguida |
| 2 | sim | `Repository → HTTP` | Status é decisão do Controller. Com isso, o Repository só serve para quem responde HTTP: um relatório que quisesse só o produto teria que desembrulhar uma `ResponseEntity` |
| 3 | não | `Controller → Repository` | É o caminho normal: o Controller pede, o Repository entrega |
| 4 | sim | `Controller → lista interna do Repository` | O Controller pulou o `salvar()`: o produto entra **sem id** e sem validação. Qualquer `GET /produtos/{id}` que precise passar por ele na lista quebra com `500`, porque `buscarPorId` compara `p.getId() == id` e o `getId()` é `null` |
| 5 | sim (veja a pergunta b) | `Controller → Controller` | Um Controller usando outro como fonte de dados. O dado mora no Repository: é lá que ele deve ser pedido |
| 6 | não | nenhuma | Uma regra que pertence ao próprio produto, sem conhecer ninguém. É Model puro |
| 7 | sim | `Model → HTTP` | O Model decidindo status e texto de resposta. Qualquer mudança no formato de erro da API obrigaria a mexer na classe `Produto` |
| 8 | não (mas veja a pergunta a) | `Controller → Repository` | A seta é permitida; o defeito é o `new` |

## Parte 2

Trecho 2 corrigido. O Repository devolve o objeto (ou `null`), e o Controller decide o status:

```java
// repository/ProdutoRepository.java
public Produto buscarPorId(long id) {
    for (Produto p : produtos) {
        if (p.getId() == id) {
            return p;
        }
    }
    return null;
}

// controller/ProdutoController.java
@GetMapping("/{id}")
public ResponseEntity<Produto> buscar(@PathVariable long id) {
    Produto produto = repository.buscarPorId(id);
    if (produto == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(produto);
}
```

Trecho 4 corrigido. O Controller usa o método que o Repository oferece, e quem gera o id continua sendo o Repository:

```java
// repository/ProdutoRepository.java (sem mudança: salvar já existe)
public Produto salvar(Produto produto) {
    produto.setId(proximoId++);
    produtos.add(produto);
    return produto;
}

// controller/ProdutoController.java
@PostMapping("/rapido")
public Produto cadastrarRapido(@RequestBody Produto produto) {
    return repository.salvar(produto);
}
```

(Uma rota "rápida" que pula a validação continua sendo uma má ideia, mas isso já é outra discussão: o que se pediu foi respeitar as setas.)

## Perguntas

**a)** O `new ProdutoRepository()` cria um segundo Repository, com uma segunda lista, só para este Controller. O `RelatorioController`, que recebeu o bean do Spring, conta a outra lista e responde "Total de produtos: 0" para sempre. É o mesmo defeito do "Experimente:" do README, só que no outro Controller. No terminal, a linha "ProdutoRepository criado pelo Spring" aparece duas vezes (a segunda é mentira: quem criou foi o `new`).

**b)** O `listar()` foi escrito para responder a `GET /produtos`, não para servir de fonte de dados. Se alguém mudar essa rota para devolver só os 10 primeiros, o relatório passa a dizer "10" com 500 produtos cadastrados, e quem mudou a rota nem imagina que quebrou o relatório. Pedindo ao Repository (`repository.contar()`), cada Controller depende só do dado, não da rota do outro.

**c)** Pelos `import`: trechos 1 (`model` importando `repository`), 2 (`repository` importando `org.springframework.http`) e 7 (`model` importando `org.springframework.http`). Não dá para ver pelos imports: trecho 4 (o `import` do Repository é permitido; o problema está no uso da lista), trecho 5 (os dois Controllers estão no mesmo pacote, então nem existe `import`) e trecho 8 (o `import` é permitido; o problema é o `new`).
