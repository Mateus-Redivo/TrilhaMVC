# Respostas — Exercício 01 do módulo 02

## Parte 1

### Requisição B: `GET /produtos/1`

| Passo | Quem age | Método chamado | O que devolve |
| --- | --- | --- | --- |
| 1 | Spring | escolhe `ProdutoController.buscar` (verbo `GET`, caminho `/produtos/{id}`) e converte `"1"` em `1` | chama o método com `id = 1` |
| 2 | `ProdutoController` | `repository.buscarPorId(1)` | |
| 3 | `ProdutoRepository` | percorre a lista em `buscarPorId` | o objeto `Produto` do Teclado |
| 4 | `ProdutoController` | `ResponseEntity.ok(produto)` | a resposta com status `200` e o produto dentro |
| 5 | Spring (Jackson) | `getId()`, `getNome()`, `getPreco()`, `getPrecoPix()` do `Produto` | o JSON |
| 6 | Spring | envia a resposta | `200 OK` com `{"id":1,"nome":"Teclado","preco":150.0,"precoPix":135.0}` |

### Requisição C: `POST /produtos` com preço negativo

| Passo | Quem age | Método chamado | O que devolve |
| --- | --- | --- | --- |
| 1 | Spring | escolhe `ProdutoController.cadastrar` (verbo `POST`, caminho `/produtos`) | |
| 2 | Spring (Jackson) | cria um `Produto` com o construtor vazio e chama `setNome("Monitor")` e `setPreco(-10)` | o objeto que chega no parâmetro `produto` |
| 3 | `ProdutoController` | `getNome()`: passa na primeira validação | |
| 4 | `ProdutoController` | `getPreco()`: é menor que zero | `ResponseEntity.badRequest().body("Erro: o preco deve ser maior ou igual a zero")` |
| 5 | Spring | envia a resposta | `400 Bad Request` com o texto `Erro: o preco deve ser maior ou igual a zero` |

### Requisição D: `GET /relatorios/total-de-produtos`

| Passo | Quem age | Método chamado | O que devolve |
| --- | --- | --- | --- |
| 1 | Spring | escolhe `RelatorioController.totalDeProdutos` | |
| 2 | `RelatorioController` | `repository.contar()` | |
| 3 | `ProdutoRepository` | `produtos.size()` | `1` |
| 4 | `RelatorioController` | junta o texto | `"Total de produtos: 1"` |
| 5 | Spring | envia a resposta | `200 OK` com o texto `Total de produtos: 1` |

## Parte 2

Exemplo para a requisição C:

```mermaid
sequenceDiagram
    participant C as Cliente
    participant S as Spring
    participant PC as ProdutoController
    C->>S: POST /produtos {"nome":"Monitor","preco":-10}
    S->>PC: cadastrar(produto)
    PC-->>S: ResponseEntity.badRequest().body("Erro: ...")
    S-->>C: 400 Bad Request + texto
```

Repare que o `ProdutoRepository` nem aparece: ele não foi chamado.

## Perguntas

**a)** Não. O `return ResponseEntity.badRequest()...` dentro do `if (produto.getPreco() < 0)` encerra o método antes da linha `repository.salvar(produto)`. Nada foi guardado, e por isso o relatório da requisição D diz 1, não 2.

**b)** Quem chama é o Spring, mais exatamente o Jackson, na hora de montar o JSON. Não existe nenhuma chamada a `getPrecoPix()` no código do projeto. É por isso que um getter é suficiente para um campo aparecer na resposta.

**c)** Não participa: o `contar()` só pergunta o tamanho da lista, sem olhar nenhum produto. E a resposta não é JSON, é um texto simples montado pelo próprio Controller. Nem toda resposta passa por um Model.

**d)** Na inicialização, o Spring criou um único bean `ProdutoRepository` e entregou esse mesmo objeto aos construtores dos dois Controllers. O cadastro da requisição A foi para a lista desse bean, e o `contar()` da requisição D conta a mesma lista.

**e)** Só o passo 3, o que acontece **dentro** do `ProdutoRepository`. Os passos do Spring e do Controller continuam idênticos, porque o Controller só conhece o método `buscarPorId`, não o que ele faz por dentro. É exatamente o que acontece no módulo 04.
