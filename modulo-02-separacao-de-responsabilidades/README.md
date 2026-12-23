# Módulo 02 — Separação de responsabilidades

O módulo 01 mostrou o problema: uma classe que faz tudo funciona, mas cobra caro quando o sistema muda. Separar em três papéis só resolve isso se cada papel souber exatamente com quem pode falar. Aqui você vai dar nome a cada peça, aprender a regra que liga as peças e fixar a convenção de pacotes usada até o fim da trilha.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Descrever o papel de Model, View e Controller numa API REST
- [ ] Explicar o fluxo de uma requisição passando pelas três partes
- [ ] Organizar um projeto em `model`, `repository` e `controller`
- [ ] Explicar o que é injeção de dependência pelo construtor e por que não se usa `new` no Repository

## Pré-requisitos

[Módulo 01](../modulo-01-por-que-arquitetura/) concluído: você já rodou a versão MVC da loja e sabe dizer em qual classe mora cada papel.

## Conceito

### O caminho de uma requisição

O que acontece entre você clicar em **Send Request** e o JSON aparecer na tela? Uma sequência fixa, sempre a mesma, parecida com um restaurante: o **garçom** (Controller) anota o pedido, vai até a **despensa** (Repository) buscar o que precisa, pega o **ingrediente** (Model) e entrega o prato **montado do jeito da casa** (a View). O garçom não sabe como a despensa está organizada, e a despensa nunca vai até a mesa.

O diagrama abaixo mostra esse caminho para `GET /produtos/1`, com os nomes reais das classes do exemplo:

```mermaid
sequenceDiagram
    participant C as Cliente
    participant S as Spring
    participant PC as ProdutoController
    participant R as ProdutoRepository
    participant P as Produto
    C->>S: GET /produtos/1
    S->>PC: buscar(1)
    PC->>R: buscarPorId(1)
    R-->>PC: o objeto Produto (ou null)
    PC-->>S: ResponseEntity.ok(produto)
    S->>P: getId(), getNome(), getPreco(), getPrecoPix()
    S-->>C: 200 OK + JSON
```

Repare em quem aparece em cada seta:

1. O **Spring** recebe a requisição e descobre qual método do Controller atende aquele verbo e aquele endereço.
2. O **Controller** não sabe onde os produtos estão. Ele **pede** ao Repository.
3. O **Repository** procura na lista e devolve um objeto `Produto` (o **Model**).
4. O Controller decide a resposta: achou, `200`; não achou, `404`.
5. O Spring chama os getters do `Produto` e monta o JSON. Esse JSON é a **View** da API.

```json
{"id":1,"nome":"Teclado","preco":150.0,"precoPix":135.0}
```

Os campos saem em ordem alfabética: é assim que o Jackson (a biblioteca que o Spring usa para montar o JSON) escreve. O [módulo 07 — A "View" numa API](../modulo-07-a-view-numa-api/) volta a esse assunto.

### Quem pode conversar com quem: a regra das setas

Se o Controller pode chamar o Repository, o Repository pode chamar o Controller? Não. "Conversar" aqui quer dizer **conhecer**: ter um atributo do tipo da outra classe, chamar um método dela, importar o pacote dela. E conhecer só vale num sentido.

O diagrama mostra as únicas setas permitidas:

```mermaid
flowchart LR
    Cliente -->|"requisição HTTP"| Controller
    Controller -->|"pede dados"| Repository
    Controller -->|"usa"| Model["Model (Produto)"]
    Repository -->|"guarda e devolve"| Model
```

Nenhuma seta chega no Controller vindo de dentro do sistema, e nenhuma seta sai do Model.

**Regra de ouro: as setas vão do Controller para o Repository e do Repository para o Model. Nenhuma volta.**

| Quem | Pode conhecer | Não pode conhecer |
| --- | --- | --- |
| Controller | Repository e Model | a lista (ou o banco) que o Repository usa por dentro |
| Repository | Model | Controller, HTTP, `ResponseEntity`, status |
| Model | ninguém | Controller, Repository, HTTP |

Por que tanto rigor? Porque cada seta é uma **dependência**: se A conhece B, uma mudança em B pode quebrar A. Com as setas num sentido só, você troca a ponta de cima sem tocar na de baixo. Crie mais um Controller, e o Repository nem fica sabendo. Troque a lista por um banco (módulo 04), e o Controller nem fica sabendo. Se o `Produto` conhecesse o Controller, renomear uma rota poderia quebrar a classe que diz o que é um produto.

### Os pacotes como mapa da arquitetura

```text
src/main/java/com/trilhamvc/loja/
├── LojaApplication.java         <- o main; o Spring procura classes a partir DAQUI
├── model/
│   └── Produto.java             <- o que é um produto
├── repository/
│   └── ProdutoRepository.java   <- onde os produtos ficam
└── controller/
    ├── ProdutoController.java   <- rotas /produtos
    └── RelatorioController.java <- rotas /relatorios
```

Os pacotes não são enfeite: eles tornam a regra das setas **visível**. Olhe os `import` de cada arquivo do exemplo:

| Arquivo | Importa de `com.trilhamvc.loja` |
| --- | --- |
| `Produto` | nada |
| `ProdutoRepository` | `model` |
| `ProdutoController` | `model` e `repository` |
| `RelatorioController` | `repository` |

Se um dia aparecer `import com.trilhamvc.loja.controller...` dentro de `model` ou de `repository`, há uma seta ao contrário. Você acha a violação sem ler uma linha de lógica.

Um detalhe que pega muita gente: o Spring só enxerga as classes que estão **no pacote da `LojaApplication` ou abaixo dele**. Uma classe em `com.trilhamvc.repository` (sem o `loja`) fica invisível para ele.

### Injeção de dependência: o Spring cria, você recebe pelo construtor

O `RelatorioController` precisa saber quantos produtos existem. O jeito "óbvio" seria criar um Repository para ele:

```java
private final ProdutoRepository repository = new ProdutoRepository();   // NÃO
```

Compila e roda. Mas cada `new` cria um objeto novo, com **uma lista nova e vazia**. O `ProdutoController` guarda os produtos numa lista, e o relatório conta outra, que nunca recebe nada. Resultado: "Total de produtos: 0" para sempre. De volta ao restaurante: seria como cada garçom montar a própria despensa. O que um guardou, o outro nunca encontra.

A solução é ninguém dar `new` no Repository. Quem monta a despensa é o dono do restaurante, antes de abrir as portas. Aqui, o dono é o Spring:

1. Na inicialização, o Spring procura as classes anotadas com `@RestController`, `@Repository` e parecidas.
2. Ele cria **um objeto de cada**. Esses objetos criados e guardados pelo Spring se chamam **beans**.
3. Quando um construtor pede um `ProdutoRepository`, o Spring entrega o bean que já existe.

O resultado, depois da inicialização, é este: três beans, e os dois Controllers apontando para o mesmo Repository.

```mermaid
flowchart TD
    subgraph Spring["Spring (depois da inicialização)"]
        R["ProdutoRepository<br>(um objeto só, uma lista só)"]
        PC["ProdutoController"]
        RC["RelatorioController"]
    end
    PC -->|"recebeu no construtor"| R
    RC -->|"recebeu no construtor"| R
```

Isso é **injeção de dependência**: a classe declara do que precisa (no construtor) e alguém de fora entrega pronto.

```java
private final ProdutoRepository repository;

public RelatorioController(ProdutoRepository repository) {   // "eu preciso de um ProdutoRepository"
    this.repository = repository;                            // o Spring entregou; é só guardar
}
```

Por que pelo construtor, e com `final`?

- **Não dá para esquecer.** Um atributo `final` precisa ser preenchido no construtor, senão nem compila.
- **As dependências ficam à vista.** Lendo a assinatura do construtor você sabe do que a classe precisa.
- **Não precisa de anotação extra.** Com um construtor só, o Spring já sabe que é por ali. Em códigos antigos você vai ver `@Autowired` em cima de atributos: funciona, mas esconde as dependências e não permite `final`.

### MVC em site × MVC em API

Se você pesquisar "MVC", vai achar muito material sobre sites que devolvem páginas HTML. A ideia é a mesma; a View é que muda de forma:

| | Site tradicional | API REST (esta trilha) |
| --- | --- | --- |
| Quem pede | Uma pessoa, pelo navegador | Outro programa (app, site em React, Postman) |
| A View é | Um arquivo de página HTML com espaços para os dados | O JSON montado a partir do Model |
| O Controller devolve | O nome da página a mostrar | O próprio objeto (ou uma `ResponseEntity`) |
| Anotação | `@Controller` | `@RestController` |

Por isso não existe pasta `view` no projeto: a View da API é o formato da resposta, e quem desenha a tela é o programa que consome a API.

## Exemplo guiado

O [exemplo/](exemplo/) é a versão MVC da loja do módulo 01, com duas novidades para provar a injeção de dependência:

- [LojaApplication.java](exemplo/src/main/java/com/trilhamvc/loja/LojaApplication.java): o `main`, igual ao do módulo 01.
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): o Model, igual ao do módulo 01.
- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): ganhou `contar()` e um construtor que imprime uma linha no terminal.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): as mesmas rotas do módulo 01.
- [RelatorioController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/RelatorioController.java): **novo**. Um segundo Controller que recebe o mesmo Repository.
- [requisicoes.http](exemplo/requisicoes.http): as requisições para testar.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra o `Produto` e confira: nenhum `import`. O Model não conhece ninguém.
2. Abra o `ProdutoRepository`. Ele importa só o `Produto`. Veja o construtor com o `System.out.println` e o método novo `contar()`.
3. Abra o `ProdutoController` e o `RelatorioController`. Os dois pedem um `ProdutoRepository` no construtor, e nenhum dos dois dá `new`.
4. Suba a API. Antes da linha `Started LojaApplication`, procure `ProdutoRepository criado pelo Spring`. Conte quantas vezes ela aparece.
5. Rode o `requisicoes.http` de cima para baixo. O relatório começa em `Total de produtos: 0` e, depois dos dois cadastros válidos, responde `Total de produtos: 2`. O `RelatorioController` nunca cadastrou nada, mas enxerga o que o `ProdutoController` guardou.

> **Cheiro de código.** A validação de nome e preço ainda mora dentro do método `cadastrar` do Controller. Ela funciona, mas qualquer outra rota que grave produtos vai precisar repetir os mesmos `if`. O [módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/) dá a ela um lugar próprio.

Experimente: no construtor do `RelatorioController`, troque `this.repository = repository;` por `this.repository = new ProdutoRepository();` (a linha já está comentada no arquivo). Suba a API de novo, cadastre dois produtos e peça o relatório. Conte também quantas vezes a linha "criado" aparece no terminal. Descubra o motivo antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-rastreando-a-requisicao.md](exercicios/EXERCICIO-01-rastreando-a-requisicao.md) (fixação): desenhar o caminho de três requisições pelo exemplo do módulo.
2. [EXERCICIO-02-quem-pode-chamar-quem.md](exercicios/EXERCICIO-02-quem-pode-chamar-quem.md) (aplicação): apontar violações da regra das setas em trechos de código.
3. [EXERCICIO-03-biblioteca-em-pacotes.md](exercicios/EXERCICIO-03-biblioteca-em-pacotes.md) (desafio): montar do zero uma API de livros em memória com dois Controllers dividindo o mesmo Repository.

## Auto-avaliação

- [ ] Sei narrar o caminho de `GET /produtos/1`, do cliente até o JSON, citando classe e método
- [ ] Sei desenhar a regra das setas e dizer por que o Model não conhece ninguém
- [ ] Sei achar uma seta ao contrário só olhando os `import` de um arquivo
- [ ] Vi no terminal que o `ProdutoRepository` é criado uma vez só
- [ ] Sei explicar por que `new ProdutoRepository()` no Controller faz os dados "sumirem"
- [ ] Sei dizer qual é a View numa API e por que não existe pasta `view`

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| O relatório responde `Total de produtos: 0` e a linha "criado" aparece duas vezes | Alguém deu `new ProdutoRepository()`. São dois objetos, com duas listas: uma recebe os cadastros, a outra é contada |
| `Parameter 0 of constructor in com.trilhamvc.loja.controller.ProdutoController required a bean of type 'com.trilhamvc.loja.repository.ProdutoRepository' that could not be found.` | O Spring não criou o Repository, então não tem o que entregar. Quase sempre falta o `@Repository` na classe. (A mensagem pode citar o `RelatorioController`: é o primeiro que o Spring tentou montar) |
| O mesmo erro, com o `@Repository` no lugar | A classe está fora do pacote da `LojaApplication` (por exemplo, `com.trilhamvc.repository` sem o `loja`). O Spring só procura dali para baixo |
| `variable repository might not have been initialized` | O construtor recebeu o parâmetro mas esqueceu `this.repository = repository;`. É o `final` protegendo você |
| `Cannot invoke "...ProdutoRepository.listarTodos()" because "this.repository" is null` e resposta `500` | O atributo perdeu o `final` e a classe ganhou um construtor vazio. O Spring usou o vazio e ninguém entregou o Repository |
| `import com.trilhamvc.loja.controller...` dentro de `model` ou `repository` | Compila, mas é uma seta ao contrário. O Repository e o Model não podem saber que o HTTP existe |

Este módulo fecha o bloco Fundamentos (00 a 02). Antes de seguir, vale fazer a [revisão do bloco](../revisoes/README.md), que mistura o que ele ensinou.

---

Anterior: [Módulo 01](../modulo-01-por-que-arquitetura/) | Próximo: [Módulo 03 — Model: a entidade](../modulo-03-model-entidade/)
