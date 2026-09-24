# Exercício 02 — Quem pode chamar quem? (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 40 min | regra das setas, dependência, pacotes, injeção de dependência |

## Objetivo

Reconhecer, em código, quando uma classe conhece quem não devia. Todos os trechos abaixo **compilam e funcionam**. O problema de cada um não aparece na resposta da API: aparece no dia em que alguém precisa mudar alguma coisa.

## Os trechos

Todos são variações da loja do exemplo (`com.trilhamvc.loja`). O comentário na primeira linha diz em qual arquivo o trecho está.

**Trecho 1**

```java
// model/Produto.java
import com.trilhamvc.loja.repository.ProdutoRepository;

public Produto salvarNaLoja() {
    return new ProdutoRepository().salvar(this);
}
```

**Trecho 2**

```java
// repository/ProdutoRepository.java
public ResponseEntity<Produto> buscarPorId(long id) {
    for (Produto p : produtos) {
        if (p.getId() == id) {
            return ResponseEntity.ok(p);
        }
    }
    return ResponseEntity.notFound().build();
}
```

**Trecho 3**

```java
// controller/ProdutoController.java
@GetMapping
public List<Produto> listar() {
    return repository.listarTodos();
}
```

**Trecho 4**

```java
// controller/ProdutoController.java
@PostMapping("/rapido")
public Produto cadastrarRapido(@RequestBody Produto produto) {
    repository.listarTodos().add(produto);
    return produto;
}
```

**Trecho 5**

```java
// controller/RelatorioController.java
private final ProdutoController produtoController;

public RelatorioController(ProdutoController produtoController) {
    this.produtoController = produtoController;
}

@GetMapping("/total-de-produtos")
public String totalDeProdutos() {
    return "Total de produtos: " + produtoController.listar().size();
}
```

**Trecho 6**

```java
// model/Produto.java
public double getPrecoPix() {
    return preco * 0.9;
}
```

**Trecho 7**

```java
// model/Produto.java
import org.springframework.http.ResponseEntity;

public ResponseEntity<String> validar() {
    if (preco < 0) {
        return ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero");
    }
    return null;
}
```

**Trecho 8**

```java
// controller/ProdutoController.java
private final ProdutoRepository repository;

public ProdutoController() {
    this.repository = new ProdutoRepository();
}
```

## Parte 1: classifique

Para cada trecho, preencha a tabela. Na coluna "Seta", escreva a dependência que o trecho cria (por exemplo, `Model → Repository`). Use a tabela "Quem pode conhecer" do [README](../README.md).

| # | Viola a regra das setas? (sim / não) | Seta que o trecho cria | Por que é (ou não é) um problema |
| --- | --- | --- | --- |
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |
| 6 | | | |
| 7 | | | |
| 8 | | | |

## Parte 2: corrija

Reescreva os trechos **2** e **4** do jeito certo. Para cada um, mostre como fica o Repository e como fica o método do Controller que o usa.

## Perguntas

**a)** O trecho 8 cria uma seta no sentido permitido. Mesmo assim, ele causa um defeito. Qual? Ligue sua resposta ao "Experimente:" do README.

**b)** No trecho 5, a seta `Controller → Controller` não aparece na tabela do README. Por que ela é uma má ideia, mesmo assim? Pense no que acontece se alguém mudar o `listar()` para devolver só os 10 primeiros produtos.

**c)** Quais trechos você conseguiria detectar **só olhando os `import`** do arquivo, sem ler a lógica? E quais não?

## Critérios de aceitação

- [ ] As 8 linhas da tabela preenchidas
- [ ] Trechos 2 e 4 reescritos, com o Repository e o Controller
- [ ] Perguntas (a), (b) e (c) respondidas com suas palavras

## Dica

Para cada trecho, pergunte: "em qual pacote este código está, e o que ele precisa conhecer para compilar?". Depois compare com a tabela do README. Um trecho pode estar com a seta no sentido certo e ainda assim ter outro defeito.
