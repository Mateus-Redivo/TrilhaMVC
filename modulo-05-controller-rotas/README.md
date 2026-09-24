# Módulo 05 — Controller: rotas e verbos HTTP

Desde o módulo 00 você escreve `@RestController` e `@GetMapping` sem saber direito o que eles fazem. O Model ficou pronto nos módulos 03 e 04: o produto virou tabela e o `ProdutoRepository` conversa com o banco. Falta entender a outra ponta, a que recebe o pedido: como uma URL que chega pela rede vira a chamada de um método Java, com os valores certos nos parâmetros.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Explicar como o Spring escolhe o método que atende uma requisição
- [ ] Mapear os cinco verbos HTTP com as anotações certas, usando `@RequestMapping` como prefixo
- [ ] Ler valores da URL com `@PathVariable`, inclusive dois na mesma rota
- [ ] Desenhar as rotas de um recurso seguindo as convenções REST

## Pré-requisitos

[Módulo 04](../modulo-04-model-repository/) concluído: você sabe usar os métodos prontos do `JpaRepository` e carregar dados com o `data.sql`.

## Conceito

### Do endereço ao método: como o Spring escolhe

Quando o cliente faz uma requisição, o que chega na API é basicamente um texto: `GET /produtos/2`. No seu código existem vários métodos. Quem decide que é o `buscar` que deve rodar, e que o parâmetro `id` vale `2`?

Pense na portaria de um prédio comercial. O porteiro tem uma lista: "sala 201, contabilidade; sala 202, dentista". Quem chega diz aonde vai, e ele consulta a lista e indica o caminho. Se a sala não está na lista, ele avisa que ela não existe. O Spring funciona igual, em dois momentos:

1. **Na inicialização**, ele procura todas as classes com `@RestController`, lê as anotações de cada método e monta a lista: "verbo + caminho → método".
2. **A cada requisição**, um componente chamado `DispatcherServlet` (o porteiro; o nome aparece no terminal na primeira requisição: `Initializing Servlet 'dispatcherServlet'`) consulta a lista e chama o método encontrado.

O diagrama mostra os três desfechos possíveis dessa consulta:

```mermaid
flowchart LR
    R["GET /produtos/2"] --> D["DispatcherServlet"]
    D -->|"consulta a lista"| T{"verbo + caminho<br>existe?"}
    T -->|"sim"| M["ProdutoController.buscar(2)"]
    T -->|"caminho existe,<br>verbo não"| E1["405 Method Not Allowed"]
    T -->|"nenhum dos dois"| E2["404 Not Found"]
    M --> J["o retorno do método<br>vira o corpo da resposta"]
```

Repare que o 404 e o 405 acontecem **antes** de qualquer código seu rodar. Quem responde é o próprio Spring.

E o `@RestController`? Ele marca a classe como Controller e diz: "o que cada método devolve é o **corpo** da resposta". Um objeto vira JSON, um `String` vira texto puro. Existe também o `@Controller`, sem o "Rest", usado em sites que devolvem páginas HTML: lá, o retorno do método é o nome de uma página. Numa API, use sempre `@RestController`.

### Verbo + caminho = endpoint

O mesmo caminho pode levar a métodos diferentes, dependendo do verbo. É como o balcão de uma loja: o endereço é o mesmo, mas "quero comprar" e "quero devolver" são atendimentos diferentes. Este é o mapa completo do recurso "produtos" no exemplo:

| Verbo | Caminho | Método chamado | O que faz neste módulo |
| --- | --- | --- | --- |
| `GET` | `/produtos` | `listar()` | Lista todos |
| `GET` | `/produtos/quantidade` | `contar()` | Devolve quantos existem |
| `GET` | `/produtos/{id}` | `buscar(id)` | Busca um (404 se não existe) |
| `GET` | `/produtos/{id}/parcelas/{quantidade}` | `calcularParcelas(id, quantidade)` | Simula o parcelamento |
| `POST` | `/produtos` | `cadastrar(produto)` | Cadastra |
| `PUT` | `/produtos/{id}` | `atualizar(id)` | Só responde qual método foi escolhido |
| `PATCH` | `/produtos/{id}` | `alterar(id)` | Só responde qual método foi escolhido |
| `DELETE` | `/produtos/{id}` | `remover(id)` | Só responde qual método foi escolhido |

`/produtos/{id}` aparece quatro vezes, e cada linha é um **endpoint** diferente.

**Regra de ouro: o caminho diz com o quê; o verbo diz o que fazer.**

Os três últimos endpoints são provisórios de propósito. Eles devolvem um texto como `PUT recebido para o produto 3 (implementado no modulo 09)`, porque o assunto aqui é só **como o Spring escolhe o método**. Ler o corpo da requisição é assunto do [módulo 06 — Controller: request e response](../modulo-06-controller-request-response/), onde o `DELETE` também passa a funcionar. O `PUT` e o `PATCH` de verdade chegam no [módulo 09 — Update e Delete](../modulo-09-update-e-delete/).

### As cinco anotações e o prefixo da classe

Cada verbo tem a sua anotação:

| Anotação | Verbo | Uso nesta trilha |
| --- | --- | --- |
| `@GetMapping` | `GET` | Buscar, sem alterar nada |
| `@PostMapping` | `POST` | Criar |
| `@PutMapping` | `PUT` | Substituir um recurso inteiro |
| `@PatchMapping` | `PATCH` | Alterar parte de um recurso |
| `@DeleteMapping` | `DELETE` | Remover |

O `@RequestMapping` em cima da **classe** define um prefixo que vale para todos os métodos dela. O caminho final é o prefixo mais o caminho do método:

```java
@RestController
@RequestMapping("/produtos")          // prefixo de todas as rotas da classe
public class ProdutoController {

    @GetMapping                       // GET /produtos (sem caminho: só o prefixo)
    public List<Produto> listar() { ... }

    @GetMapping("/{id}")              // GET /produtos/{id}
    public ResponseEntity<Produto> buscar(@PathVariable Long id) { ... }
}
```

Se amanhã o recurso mudar de nome, você troca uma linha. Por isso: o prefixo do recurso fica na classe, nunca repetido em cada método.

### `@PathVariable`: pedaços da URL viram parâmetros

Um caminho com chaves é como um formulário com lacunas: `/produtos/___/parcelas/___`. O `@PathVariable` pega o que foi escrito em cada lacuna e entrega ao parâmetro Java **de mesmo nome**, já convertido para o tipo dele:

```java
// GET /produtos/1/parcelas/3  ->  id = 1 (Long), quantidade = 3 (int)
@GetMapping("/{id}/parcelas/{quantidade}")
public ResponseEntity<String> calcularParcelas(@PathVariable Long id, @PathVariable int quantidade) {
```

Três consequências que você precisa conhecer:

- **A conversão pode falhar.** Em `/produtos/abc`, o texto `abc` não vira `Long`. O Spring nem chama o seu método e responde `400 Bad Request`: o erro é de quem pediu.
- **O nome precisa bater.** Se o caminho diz `{id}` e o parâmetro se chama `codigo`, o Spring não sabe ligar um ao outro. Quando quiser um nome diferente, diga qual lacuna usar: `@PathVariable("id") Long codigo`.
- **Caminho fixo ganha de caminho com variável.** `GET /produtos/quantidade` também caberia em `/produtos/{id}` (com `id = "quantidade"`), mas o Spring sempre prefere a rota mais específica. Por isso `contar()` funciona, em qualquer ordem que os métodos estejam na classe.

> **Cheiro de código.** O `calcularParcelas` divide o preço, formata o valor e decide o que é uma quantidade válida. Isso é regra de negócio, não é "receber e responder". Por enquanto fica no Controller; o [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/) discute para onde ela deveria ir.

### Convenções REST: como desenhar os caminhos

O Spring aceita qualquer caminho, até `/ApagaProduto_Agora`. Então por que seguir regras? Porque rota é como placa de rua: se toda cidade usasse um padrão diferente, ninguém chegaria a lugar nenhum. Com as convenções, qualquer pessoa adivinha as rotas da sua API sem ler o código:

| Ruim | Bom | Regra |
| --- | --- | --- |
| `GET /listarProdutos` | `GET /produtos` | Sem verbo no caminho: quem diz a ação é o verbo HTTP |
| `GET /produto/3` | `GET /produtos/3` | Recurso no plural, sempre: a coleção é "produtos", e o 3 é um deles |
| `GET /produtos/apagar/3` | `DELETE /produtos/3` | `GET` nunca altera nada. Navegadores e robôs de busca fazem `GET` à vontade |
| `GET /Produtos/PrecoPix` | `GET /produtos/preco-pix` | Minúsculas, palavras separadas por hífen |
| `GET /promoções` | `GET /promocoes` | Sem acento: nem todo cliente lida bem com acento em URL |
| `GET /parcelas/1/3` | `GET /produtos/1/parcelas/3` | Hierarquia: o que pertence a algo fica "dentro" dele |

## Exemplo guiado

- [pom.xml](exemplo/pom.xml): as mesmas dependências do módulo 04 (web, data-jpa, h2console, h2).
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): a entidade, sem mudanças.
- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): a interface do Spring Data, sem mudanças.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): o mapa completo de rotas do recurso, comentado no topo da classe.
- [data.sql](exemplo/src/main/resources/data.sql): os três produtos de sempre (Teclado, Mouse, Monitor).
- [requisicoes.http](exemplo/requisicoes.http): uma requisição para cada rota, e os erros de roteamento.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra o `ProdutoController` e leia só o comentário do topo: é a tabela "verbo + caminho → método" que o Spring monta sozinho na inicialização.
2. Confira que cada linha desse comentário corresponde a uma anotação na classe. Some o prefixo `/produtos` ao caminho de cada anotação.
3. Rode o `requisicoes.http` de cima para baixo. Antes de cada **Send Request**, diga qual método vai ser chamado. `GET /produtos/2` devolve `{"id": 2, "nome": "Mouse", "preco": 80.0, "precoPix": 72.0}`.
4. Leia o `calcularParcelas` e rode `GET /produtos/1/parcelas/3`: dois valores tirados da URL, cada um com seu tipo, resultam em `3x de R$ 50,00`.
5. Rode `PUT`, `PATCH` e `DELETE` em `/produtos/3`: o mesmo caminho cai em três métodos diferentes. Depois deles, `GET /produtos/3` mostra que o Monitor continua lá.
6. Rode as últimas requisições do arquivo, as de erro, e compare os status: 400, 405 e 404.

> **Cheiro de código.** O `POST` ainda devolve `200 OK`, o mesmo status de uma busca. Quem chamou não tem como saber, pelo status, que algo novo foi criado. O [módulo 06 — Controller: request e response](../modulo-06-controller-request-response/) corrige isso.

Experimente: três coisas, uma de cada vez. (1) Faça `GET /produtos/abc` e leia o status e o terminal. (2) Copie o método `buscar`, cole logo abaixo com o nome `buscarDeNovo` e mantenha o mesmo `@GetMapping("/{id}")`; tente subir a API. (3) Mande `DELETE /produtos`, sem id. Para cada caso, descubra o motivo antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-tabela-de-rotas.md](exercicios/EXERCICIO-01-tabela-de-rotas.md) (fixação): desenhar no papel as rotas de três recursos.
2. [EXERCICIO-02-rotas-com-path-variable.md](exercicios/EXERCICIO-02-rotas-com-path-variable.md) (aplicação): implementar rotas com um e com dois parâmetros de caminho.
3. [EXERCICIO-03-corrigindo-rotas-ruins.md](exercicios/EXERCICIO-03-corrigindo-rotas-ruins.md) (desafio): refatorar uma API com rotas fora da convenção e documentar o "de → para".

## Auto-avaliação

- [ ] Sei explicar como o Spring descobre qual método chamar para `GET /produtos/2`
- [ ] Sei dizer quando a resposta é 404 e quando é 405, sem nenhum código meu rodar
- [ ] Uso `@RequestMapping` na classe como prefixo, sem repetir o caminho nos métodos
- [ ] Escrevi uma rota com dois `@PathVariable` e sei o que acontece quando a conversão de tipo falha
- [ ] Sei explicar por que `/produtos/quantidade` não é confundido com `/produtos/{id}`
- [ ] Sei corrigir uma rota com verbo no caminho, no singular ou com acento

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| A API nem sobe: `Ambiguous mapping. Cannot map 'produtoController' method ... There is already 'produtoController' bean method ... mapped.` | Dois métodos com o mesmo verbo e o mesmo caminho. O Spring não tem como escolher, então recusa já na inicialização. Apague ou mude um deles |
| `400` e no terminal: `Method parameter 'id': Failed to convert value of type 'java.lang.String' to required type 'java.lang.Long'` | O pedaço da URL não pôde ser convertido para o tipo do parâmetro (`/produtos/abc`). O seu método nem chegou a ser chamado |
| `405` e no terminal: `Request method 'DELETE' is not supported` | O caminho existe, mas nenhum método dele aceita esse verbo. Confira a anotação e o caminho dela |
| `500` e no terminal: `Required URI template variable 'codigo' for method parameter type Long is not present` | O nome entre chaves (`{id}`) é diferente do nome do parâmetro (`codigo`). Iguale os nomes ou use `@PathVariable("id")` |
| `404` em `/produtos/1/`, `/Produtos/1` ou `/produto/1` | O caminho precisa bater exatamente: barra no final, letra maiúscula e singular fazem outro caminho |
| `404` numa rota que "está lá" no código | Prefixo repetido: com `@RequestMapping("/produtos")` na classe, `@GetMapping("/produtos/{id}")` vira `/produtos/produtos/{id}` |

---

Anterior: [Módulo 04](../modulo-04-model-repository/) | Próximo: [Módulo 06 — Controller: request e response](../modulo-06-controller-request-response/)
