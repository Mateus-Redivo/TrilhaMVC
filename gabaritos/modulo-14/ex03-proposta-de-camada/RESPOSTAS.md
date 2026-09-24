# Respostas — Exercício 03 do módulo 14

Não existe uma única proposta certa. Esta é uma proposta coerente; outras são válidas se as justificativas se sustentarem. O que não é aceitável: HTTP dentro do Service, ou regra de negócio que continua no Controller.

## Parte 1

| # | Destino | Por quê |
| --- | --- | --- |
| 1 | Controller | Rota e assinatura são HTTP puro |
| 2 | DTO + Validação | Uma classe `PedidoDeReajuste` com `@NotNull Double percentual` substitui o `Map` e o `if`: o `@Valid` recusa o corpo sem percentual antes do método rodar |
| 3 | Validação (no DTO) | `@Min(-50)` e `@Max(100)` no `percentual`. Também é aceitável deixar no Service, se o limite for considerado regra do negócio e não formato da entrada |
| 4 | Service | Buscar e falhar com `RecursoNaoEncontradoException` se não existir. O Service usa o Repository; a exceção continua virando `404` pelo handler |
| 5 | Service (ou Entidade) | É o coração do reajuste. Também é defensável um método `reajustar(double percentual)` na própria entidade, porque o cálculo só usa o preço do produto |
| 6 | Entidade + Service | A condição vira um método da entidade (`boolean precoAbaixoDoCusto()`), porque só depende do próprio produto. Quem chama e lança a exceção é o Service, num método único usado por todas as operações |
| 7 | Service | Gravar faz parte da operação "reajustar" |
| 8 | Controller | Escolher o status e devolver a resposta é HTTP |
| 9 | Repository + Service | A consulta vira `existsByNomeIgnoreCaseAndIdNot(String nome, Long id)` no Repository (uma consulta, sem carregar a tabela). A decisão de recusar fica no Service, num método único usado pelo POST, pelo PUT e pelo PATCH |
| 10 | Service | Um método privado `buscarCategoria(Long id)`, chamado pelo cadastro e pela atualização |
| 11 | Service | Cálculo do negócio, sem nada de HTTP. Poderia ir para uma classe própria (`SimuladorDeParcelamento`) se crescer |
| 12 | DTO | Uma classe `SimulacaoDeParcelamento` com `comJuros`, `parcelas`, `total` e `valorParcela`. O Service devolve essa classe, o Controller a entrega, e o Jackson a transforma em JSON |
| 13 | Validação + Service | O formato continua nas anotações da entidade. Para o PATCH, o Service aplica as mudanças e então confere o produto **final** (com as mesmas anotações ou com os mesmos métodos de regra), em vez de repetir as regras em `if`s |
| 14 | Service | `PlaylistService.duracaoTotal()`: soma as durações que busca no Repository. Não é de uma música, não é guardar dados e não é HTTP: é exatamente o que faltava no módulo 01 |

## Parte 2

```java
public class ProdutoService {

    public List<Produto> listar(String nome);                          // com ou sem filtro por nome
    public Produto buscar(Long id);                                    // ou RecursoNaoEncontradoException
    public Produto cadastrar(Produto produto);                         // nome único, custo, categoria
    public Produto atualizar(Long id, Produto dados);                  // PUT: substitui tudo
    public Produto alterar(Long id, Produto dados);                    // PATCH: aplica e confere o resultado
    public Produto reajustar(Long id, double percentual);              // calcula, confere o custo, grava
    public SimulacaoDeParcelamento simularParcelamento(Long id, int parcelas);
    public void remover(Long id);

    // As cópias do exercício 02 viram um método cada:
    private void garantirNomeUnico(String nome, Long idAtual);         // idAtual = null no cadastro
    private void garantirPrecoNaoAbaixoDoCusto(Produto produto);       // usa produto.precoAbaixoDoCusto()
    private Categoria buscarCategoria(Long categoriaId);
    private double arredondar(double valor);
}

// Consulta nova no ProdutoRepository:
boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
```

Repare que o `garantirPrecoNaoAbaixoDoCusto` recebe o **produto**, e não o preço e o custo soltos. Assim o PATCH confere o produto depois de aplicar as mudanças, e o erro do cenário C do exercício 02 desaparece.

## Parte 3

```java
@PostMapping("/{id}/reajuste")
public Produto reajustar(@PathVariable Long id, @Valid @RequestBody PedidoDeReajuste pedido) {
    return produtoService.reajustar(id, pedido.getPercentual());
}

@GetMapping("/{id}/parcelamento")
public SimulacaoDeParcelamento simularParcelamento(@PathVariable Long id, @RequestParam int parcelas) {
    return produtoService.simularParcelamento(id, parcelas);
}
```

Uma linha de código em cada método. Os `ResponseEntity.badRequest()` sumiram porque os erros viraram exceções (do `@Valid` ou do Service), tratadas pelo `GlobalExceptionHandler`.

## Perguntas

**a)** Lançar a exceção. O Service não sabe que existe HTTP: quem chama pode ser uma rota, a tarefa da madrugada ou um teste. `ResponseEntity` só faz sentido para uma rota. O `GlobalExceptionHandler` continua funcionando igual, porque ele pega a exceção **de onde ela vier**, desde que suba até o Controller. O caminho só ficou um degrau mais longo: Service lança, Controller não trata, handler responde.

**b)** A regra do custo pode ir para a entidade (como um método que responde "meu preço está abaixo do meu custo?"), porque só depende do próprio produto. O Service decide **quando** conferir e lança a exceção. A regra do nome precisa consultar o banco, e a entidade não conhece o Repository: ela fica no Service, com a consulta no Repository. A diferença é o que cada regra precisa saber.

**c)** O mesmo `produtoService.reajustar(id, 5)` que a rota chama, para cada produto. Nenhuma regra copiada: o cálculo, o arredondamento e a conferência do custo são os mesmos da rota. É o teste que o exercício 01 fez com o aplicativo de caixa, agora aprovado.

**d)** Não. Todo acesso a dados passa pelo Service, então o Controller recebe só o `ProdutoService`. Se ele continuasse recebendo os repositories, seria um convite para alguém voltar a colocar regra e consulta direto no Controller.

## Para pensar

Não há resposta fechada, mas um bom argumento: numa API só com CRUD simples, como a do módulo 09, o Service seria uma casca que repassa chamadas ao Repository, e a camada a mais custa mais do que rende. A camada passou a valer quando apareceram regras usadas por mais de uma rota (o custo, o nome) e regras que precisam existir fora do HTTP (a tarefa da madrugada). Muitas equipes criam o Service desde o começo por padronização; o importante é saber **por que** ele existe.
