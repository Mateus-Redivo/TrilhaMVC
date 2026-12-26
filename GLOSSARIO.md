# Glossário de MVC e APIs com Java

Termos usados nos módulos, explicados em linguagem simples e com um exemplo mínimo. O código dos exemplos é em Java, com Spring Boot. Use este arquivo como consulta rápida sempre que um nome aparecer e você não lembrar o que significa.

## Índice

Os verbetes estão em ordem alfabética. A marca no fim de cada definição diz em que parte da trilha o termo é apresentado.

**0-9**: [405 Method Not Allowed](#405-method-not-allowed) · [409 Conflict](#409-conflict) · [415 Unsupported Media Type](#415-unsupported-media-type) · [500 Internal Server Error](#500-internal-server-error)

**A**: [Anotação](#anotação) · [API](#api) · [Arquitetura](#arquitetura) · [Atualização parcial](#atualização-parcial)

**B**: [Banco de dados](#banco-de-dados) · [Bean](#bean) · [Bean Validation](#bean-validation)

**C**: [Cabeçalho (header)](#cabeçalho-header) · [Camada de serviço (Service)](#camada-de-serviço-service) · [Chave estrangeira](#chave-estrangeira) · [Chave primária](#chave-primária) · [Classe empacotadora (wrapper)](#classe-empacotadora-wrapper) · [Cliente](#cliente) · [Código de status](#código-de-status) · [Content-Type](#content-type) · [Controller gordo](#controller-gordo) · [Corpo (body)](#corpo-body) · [CRUD](#crud)

**D**: [data.sql](#datasql) · [DDL](#ddl) · [ddl-auto](#ddl-auto) · [Dependência](#dependência) · [DispatcherServlet](#dispatcherservlet) · [DTO (Data Transfer Object)](#dto-data-transfer-object)

**E**: [Endpoint (ou rota)](#endpoint-ou-rota) · [Entidade](#entidade) · [enum](#enum) · [@Enumerated(EnumType.STRING)](#enumeratedenumtypestring) · [Exceção personalizada](#exceção-personalizada)

**H**: [H2](#h2) · [Hibernate](#hibernate) · [HTTP](#http)

**I**: [Idempotência](#idempotência) · [Injeção de dependência](#injeção-de-dependência)

**J**: [Jackson](#jackson) · [JPA](#jpa) · [JpaRepository](#jparepository) · [JSON](#json) · [JSON infinito](#json-infinito) · [@JsonFormat](#jsonformat) · [@JsonIgnore](#jsonignore)

**L**: [Lambda](#lambda) · [LocalDateTime](#localdatetime) · [Location](#location) · [Logger](#logger)

**M**: [@ManyToOne e @OneToMany](#manytoone-e-onetomany) · [Maven e pom.xml](#maven-e-pomxml) · [MVC (Model-View-Controller)](#mvc-model-view-controller)

**N**: [@NotNull, @NotEmpty e @NotBlank](#notnull-notempty-e-notblank)

**O**: [Optional](#optional) · [ORM](#orm)

**P**: [Parâmetro de consulta (query string)](#parâmetro-de-consulta-query-string) · [@PathVariable](#pathvariable)

**Q**: [Query method (consulta derivada)](#query-method-consulta-derivada)

**R**: [Recurso](#recurso) · [Referência de método](#referência-de-método) · [Regra das setas](#regra-das-setas) · [Regra de negócio](#regra-de-negócio) · [@RequestBody](#requestbody) · [@RequestMapping](#requestmapping) · [Requisição (request)](#requisição-request) · [Responsabilidade](#responsabilidade) · [ResponseEntity](#responseentity) · [Resposta (response)](#resposta-response) · [REST](#rest) · [@RestController](#restcontroller) · [@RestControllerAdvice e @ExceptionHandler](#restcontrolleradvice-e-exceptionhandler) · [Rota aninhada](#rota-aninhada) · [Roteamento](#roteamento)

**S**: [Serialização](#serialização) · [Servidor](#servidor) · [Spring Boot](#spring-boot) · [Spring Data JPA](#spring-data-jpa) · [Starter](#starter)

**T**: [Tipo genérico](#tipo-genérico) · [Tomcat](#tomcat)

**U**: [URL](#url)

**V**: [@Valid](#valid) · [Verbos HTTP](#verbos-http) · [View (numa API)](#view-numa-api)

**W**: [WRITE_ONLY e READ_ONLY](#write_only-e-read_only)

## 405 Method Not Allowed

Status devolvido pelo próprio Spring quando o caminho existe, mas nenhum método dele aceita o verbo usado. Exemplo: `DELETE /produtos` numa API que só tem `GET` e `POST` em `/produtos`. *(Módulo 05)*

## 409 Conflict

Status para um pedido bem formado que conflita com o estado atual dos dados: um nome que já está em uso, uma categoria que ainda tem produtos e não pode ser apagada. A diferença para o `400`: o mesmo pedido, com outros dados no banco, daria certo. *(Módulo 12)*

## 415 Unsupported Media Type

Status devolvido pelo próprio Spring quando o corpo da requisição está num formato que o método não sabe ler. O caso mais comum é esquecer a linha `Content-Type: application/json`. *(Módulo 06)*

## 500 Internal Server Error

Status para um erro que ninguém previu, do lado do servidor. Numa API bem feita, nenhum erro previsível vira `500`, e a resposta nunca mostra o detalhe técnico (nome de classe, SQL): ele vai para o log. *(Módulo 12)*

## Anotação

A marcação com `@` em cima de uma classe, método ou atributo. Ela não executa nada sozinha: é uma etiqueta que o Spring lê para saber o que fazer com aquela parte do código. *(Módulo 00)*

```java
@RestController   // "esta classe responde requisições"
public class ProdutoController { }
```

## API

Um programa feito para ser usado por outros programas, não por pessoas diretamente. Um aplicativo de celular, um site em React ou outro sistema mandam pedidos para a API e recebem dados de volta. *(Módulo 00)*

## Arquitetura

A forma como um sistema é dividido em partes e como essas partes conversam. Não é sobre qual linguagem usar, e sim sobre **quem é responsável pelo quê**. *(Módulo 01)*

## Atualização parcial

Alterar só alguns campos de um recurso, preservando os outros. É o papel do PATCH. Nesta trilha, um campo `null` no corpo do PATCH quer dizer "não enviado", por isso a entidade usa tipos objeto (`Double`, `Integer`, `Boolean`) e não primitivos (`double`, `int`, `boolean`). *(Módulo 09)*

```java
if (dados.getPreco() != null) {        // só copia o que veio
    existente.setPreco(dados.getPreco());
}
```

## Banco de dados

O lugar onde os dados ficam guardados de forma organizada, em tabelas. Cada tabela é parecida com uma planilha: as colunas são as informações (nome, preço) e cada linha é um registro (um produto). *(Introdução)*

## Bean

Um objeto criado e guardado pelo Spring na inicialização da API. Toda classe anotada com `@RestController` ou `@Repository` vira um bean, e o Spring cria **um só** de cada, entregando o mesmo objeto a quem pedir. *(Módulo 02)*

## Bean Validation

A especificação (Jakarta Validation) de anotações que descrevem as regras de entrada de um objeto: `@NotBlank`, `@Size`, `@PositiveOrZero` e outras. Quem executa as regras é o Hibernate Validator, que vem no `spring-boot-starter-validation`. É o porteiro do objeto: confere tudo o que entra antes de chegar ao Controller. *(Módulo 11)*

```java
@NotBlank(message = "o nome e obrigatorio")
@Size(max = 100, message = "o nome deve ter no maximo 100 caracteres")
private String nome;
```

## Cabeçalho (header)

Uma informação sobre a mensagem HTTP, e não os dados em si. Fica entre a linha inicial e o corpo, no formato `Nome: valor`. Os mais usados nesta trilha são `Content-Type` e `Location`. *(Módulo 06)*

## Camada de serviço (Service)

Uma camada entre o Controller e o Repository que guarda as regras de negócio, sem nada de HTTP. O Controller passa a só receber, chamar o Service e responder; qualquer outra parte do sistema (uma tarefa automática, por exemplo) chama o mesmo Service. É assunto da trilha de arquitetura em camadas; nesta trilha, aparece só como prévia no módulo 14. *(Módulo 14)*

## Chave estrangeira

A coluna de uma tabela que guarda o id de uma linha de **outra** tabela, ligando as duas. Em `produto.categoria_id`, cada produto aponta para a sua categoria. O banco não deixa apagar uma categoria enquanto algum produto aponta para ela. *(Módulo 13)*

## Chave primária

A coluna que identifica cada linha de uma tabela, sem repetição. Numa entidade, é o atributo marcado com `@Id`. Com `@GeneratedValue(strategy = GenerationType.IDENTITY)`, quem escolhe o número (1, 2, 3...) é o banco. *(Módulo 03)*

## Classe empacotadora (wrapper)

A versão "classe" de um tipo primitivo: `Double` para `double`, `Integer` para `int`, `Long` para `long`, `Boolean` para `boolean`. A diferença que importa: a empacotadora aceita `null`, e por isso consegue representar "não informado", o que um primitivo não consegue (ele vira zero). *(Módulo 03)*

```java
private double preco;   // JSON sem "preco" -> 0.0 (produto de graça, sem aviso)
private Double preco;   // JSON sem "preco" -> null (dá para recusar)
```

## Cliente

Quem faz o pedido a uma API: um aplicativo de celular, um site, o Postman ou o arquivo `requisicoes.http`. O cliente sempre começa a conversa; a API só responde. No restaurante da introdução, é você, sentado à mesa. *(Introdução)*

## Código de status

O número que resume como foi a requisição. Os que mais aparecem na trilha: *(Módulo 00)*

| Código | Significado |
| --- | --- |
| `200 OK` | Deu certo, e tem dados na resposta |
| `201 Created` | Criou um recurso novo |
| `204 No Content` | Deu certo, e não há nada para devolver |
| `400 Bad Request` | O cliente mandou algo errado |
| `404 Not Found` | O recurso pedido não existe |
| `500 Internal Server Error` | O erro foi da API, não do cliente |

## Content-Type

Cabeçalho que diz em que formato está o corpo. Na requisição, `Content-Type: application/json` avisa ao Spring que o corpo é JSON; sem ele, o Spring recusa com `415 Unsupported Media Type`. Na resposta, o Spring preenche sozinho. *(Módulo 06)*

## Controller gordo

Um Controller que, além de receber e responder, calcula, decide e repete regras do negócio. Funciona, mas fica difícil de ler, de testar e de mudar, e as regras copiadas entre rotas começam a divergir. *(Módulo 14)*

## Corpo (body)

A parte da requisição ou da resposta que carrega os dados, normalmente em JSON. Fica depois dos cabeçalhos, separado deles por uma linha em branco. `GET` e `DELETE` normalmente não têm corpo; respostas `204` e `404` do exemplo também não. *(Módulo 06)*

## CRUD

Sigla para as quatro operações básicas sobre dados: **C**reate (criar), **R**ead (ler), **U**pdate (atualizar) e **D**elete (remover). Numa API REST, cada uma corresponde a um verbo HTTP: POST, GET, PUT/PATCH e DELETE. *(Módulo 08)*

## data.sql

Arquivo em `src/main/resources` com comandos SQL que o Spring roda toda vez que a API sobe. Serve para ter dados de teste logo de cara. Com o Hibernate criando as tabelas, precisa de `spring.jpa.defer-datasource-initialization=true`, senão roda antes de a tabela existir. *(Módulo 04)*

```sql
INSERT INTO produto (nome, preco) VALUES ('Teclado', 150.0);
```

## DDL

Os comandos SQL que criam ou alteram a estrutura do banco, como `create table`. Com `spring.jpa.show-sql=true`, o DDL gerado pelo Hibernate aparece no log ao subir a API. *(Módulo 03)*

## ddl-auto

A propriedade `spring.jpa.hibernate.ddl-auto`, que diz o quanto o Hibernate pode mexer nas tabelas ao subir a API: `create-drop` (o padrão com H2: apaga e cria), `create`, `update`, `validate` ou `none`. Em produção, usa-se `validate` ou `none`. Detalhes em `material-apoio/persistencia-jpa-hibernate.md`. *(Módulo 03)*

## Dependência

Quando uma classe precisa de outra para funcionar (tem um atributo do tipo dela, chama um método dela, importa o pacote dela), ela **depende** dessa outra. Uma mudança na classe de que se depende pode quebrar quem depende dela. *(Módulo 02)*

```java
public class ProdutoController {
    private final ProdutoRepository repository;   // o Controller depende do Repository
}
```

## DispatcherServlet

O componente do Spring que recebe todas as requisições e as entrega ao método certo, consultando a tabela de rotas. O nome aparece no log na primeira requisição: `Initializing Servlet 'dispatcherServlet'`. *(Módulo 05)*

## DTO (Data Transfer Object)

Uma classe que existe só para carregar dados de uma resposta (ou requisição), com os campos que aquela tela precisa, separada da entidade. Resolve o problema de uma entidade só conseguir ter uma View. É assunto da trilha de arquitetura em camadas; nesta trilha, aparece no exercício 03 do módulo 07 e na prévia do módulo 14. *(Módulo 07)*

## Endpoint (ou rota)

A combinação de um verbo HTTP com um endereço. `GET /produtos` e `POST /produtos` são dois endpoints diferentes no mesmo endereço. *(Módulo 00)*

## Entidade

Uma classe do Model marcada com `@Entity`, cujos objetos podem ser guardados numa tabela. A classe vira a tabela, cada objeto vira uma linha e cada atributo vira uma coluna. *(Módulo 03)*

```java
@Entity
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
}
```

## enum

Um tipo cujos valores possíveis são listados, um por um, na própria declaração. Serve para atributos que só podem assumir poucos valores conhecidos, como status e prioridade. Compara-se com `==`, e um valor fora da lista não compila (no código) ou é recusado com `400` (no JSON e na URL). *(Módulo 15)*

```java
public enum Prioridade {
    BAIXA,
    MEDIA,
    ALTA
}
```

## @Enumerated(EnumType.STRING)

Anotação que faz o JPA gravar um `enum` no banco pelo **nome** (`'ALTA'`), e não pela posição (`0`, `1`, `2`). Sem ela, reordenar os valores do enum embaralharia os dados antigos. *(Módulo 15)*

## Exceção personalizada

Uma classe de exceção criada para um erro do domínio, com um nome que diz o que aconteceu: `RecursoNaoEncontradoException`, `RegraDeNegocioException`. Nesta trilha, elas estendem `RuntimeException`, e por isso quem lança não precisa declarar `throws` nem escrever `try/catch`. *(Módulo 12)*

```java
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " nao encontrado");
    }
}
```

## H2

Um banco de dados pequeno, escrito em Java, que roda dentro da própria API. Nesta trilha ele roda em memória (`jdbc:h2:mem:loja`): é SQL de verdade, sem instalar nada, mas os dados somem quando a API para. O console web fica em `/h2-console`. *(Módulo 03)*

## Hibernate

A biblioteca que segue as regras do JPA e faz o trabalho de verdade: cria as tabelas, escreve o SQL e converte linhas em objetos. As linhas `Hibernate: ...` no log são dele. Vem junto com o `spring-boot-starter-data-jpa`. *(Módulo 03)*

## HTTP

A língua em que clientes e servidores conversam na web. Cada pedido HTTP tem um verbo, um endereço (URL), cabeçalhos e, às vezes, um corpo; cada resposta tem um status, cabeçalhos e, às vezes, um corpo. *(Introdução)*

## Idempotência

Uma operação é idempotente quando repeti-la deixa o servidor no mesmo estado que fazê-la uma vez só. GET, PUT e DELETE são idempotentes; POST não é (cada chamada cria um recurso novo); PATCH depende do corpo. Idempotência fala do estado do servidor, não da resposta: um DELETE repetido responde `204` e depois `404`, e continua idempotente. *(Módulo 09)*

## Injeção de dependência

Em vez de a classe criar com `new` aquilo de que precisa, ela declara a necessidade no construtor, e o Spring entrega o bean pronto. Assim, dois Controllers que pedem um `ProdutoRepository` recebem o mesmo objeto, e enxergam os mesmos dados. *(Módulo 02)*

```java
public RelatorioController(ProdutoRepository repository) {   // "preciso de um ProdutoRepository"
    this.repository = repository;                            // o Spring entregou; é só guardar
}
```

## Jackson

A biblioteca de JSON que vem com o Spring. Ela faz a serialização (objeto → JSON, chamando os getters públicos) e a desserialização (JSON → objeto, pelo construtor vazio e pelos setters). No Spring Boot 4, os campos saem em ordem alfabética. *(Módulo 07)*

## JPA

As regras (uma especificação) de como um objeto Java vira uma linha de tabela num banco de dados. São as anotações do pacote `jakarta.persistence`, como `@Entity` e `@Id`. O JPA diz **o que** fazer; quem faz é o Hibernate. *(Módulo 03)*

## JpaRepository

A interface do Spring Data que traz os métodos prontos de um Repository: `findAll`, `findById`, `save`, `deleteById`, `existsById`, `count` e outros. Os dois tipos entre `< >` dizem qual entidade o Repository guarda e qual é o tipo do `@Id` dela. *(Módulo 04)*

```java
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
```

## JSON

O formato de texto usado para trocar dados entre cliente e API. *(Módulo 00)*

```json
{
  "id": 1,
  "nome": "Teclado",
  "preco": 150.0
}
```

## JSON infinito

O que acontece quando as duas pontas de um relacionamento aparecem no JSON: o produto mostra a categoria, a categoria mostra os produtos, cada produto mostra a categoria de novo, sem fim. Corta-se o ciclo escondendo um dos lados, normalmente a lista, com `@JsonIgnore`. *(Módulo 13)*

## @JsonFormat

Define o formato de um campo no JSON, principalmente de datas. Em `pattern`, `dd` é o dia, `MM` o mês, `yyyy` o ano, `HH` a hora e `mm` os minutos. *(Módulo 07)*

```java
@JsonFormat(pattern = "dd/MM/yyyy HH:mm")   // "22/09/2026 18:35"
private LocalDateTime dataCadastro;
```

## @JsonIgnore

Tira um campo do JSON nos dois sentidos: ele não sai na resposta e é ignorado se vier na requisição. Serve para valores internos, como um getter calculado que o cliente não deve ver. *(Módulo 07)*

```java
@JsonIgnore
public Double getMargem() { return preco - custo; }
```

## Lambda

Um método sem nome, escrito no lugar em que é usado. À esquerda da seta, o parâmetro; à direita, o resultado. Leia a seta como "vira". *(Módulo 08)*

```java
produto -> ResponseEntity.ok(produto)   // "dado um produto, ele vira ResponseEntity.ok(produto)"
```

## LocalDateTime

Classe do Java (pacote `java.time`) que guarda uma data com hora. `LocalDateTime.now()` devolve o momento atual; `LocalDateTime.of(2026, 11, 20, 19, 30)` cria uma data específica. *(Módulo 07)*

## Location

Cabeçalho que diz onde encontrar o recurso que acabou de ser criado. Acompanha o `201 Created`. *(Módulo 06)*

```text
HTTP/1.1 201 Created
Location: /produtos/4
```

## Logger

O jeito profissional de escrever mensagens no log da aplicação, no lugar do `System.out.println`. Cada mensagem tem um nível (`info`, `warn`, `error`) e sai com data, hora e a classe que escreveu. *(Módulo 12)*

```java
private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
log.error("Erro inesperado", e);
```

## @ManyToOne e @OneToMany

As anotações de um relacionamento um-para-muitos. `@ManyToOne` fica no lado "muitos" (cada produto tem uma categoria) e é o **lado dono**: é na tabela dele que fica a chave estrangeira. `@OneToMany(mappedBy = "categoria")` fica no lado "um" (a categoria tem vários produtos) e é só o espelho: não cria coluna nenhuma. *(Módulo 13)*

```java
@ManyToOne
@JoinColumn(name = "categoria_id")
private Categoria categoria;                 // em Produto

@OneToMany(mappedBy = "categoria")
@JsonIgnore
private List<Produto> produtos;              // em Categoria
```

## Maven e pom.xml

O Maven é a ferramenta que baixa as bibliotecas do projeto, compila e roda a API. O `pom.xml` é a lista de compras que ele lê: quais dependências o projeto usa e em que versão do Java. *(Módulo 00)*

## MVC (Model-View-Controller)

Arquitetura que divide o sistema em três papéis: *(Módulo 01)*

- **Model**: os dados e o acesso a eles.
- **View**: a forma como os dados são apresentados a quem pediu.
- **Controller**: recebe o pedido, aciona o Model e devolve a View.

## @NotNull, @NotEmpty e @NotBlank

As três anotações que recusam valor ausente. A diferença está no que cada uma considera vazio: `@NotNull` só recusa `null`; `@NotEmpty` recusa também `""`; `@NotBlank` recusa ainda um texto só de espaços, como `"   "`. Para textos digitados por pessoas, quase sempre a certa é `@NotBlank`. Todas as outras anotações de validação aceitam `null`. *(Módulo 11)*

## Optional

Uma "caixa que pode estar vazia". Métodos que talvez não encontrem o que procuram, como o `findById`, devolvem um `Optional` em vez de `null`, e o aviso "pode não ter nada aqui" fica no próprio tipo. *(Módulo 08)*

```java
Optional<Produto> resultado = repository.findById(99);
resultado.isPresent();                 // false se o produto 99 não existe
resultado.orElse(null);                // o produto, ou null se a caixa estiver vazia
```

## ORM

Sigla de *Object-Relational Mapping* (mapeamento objeto-relacional): a técnica de ligar objetos de uma linguagem a tabelas de um banco, para o programador trabalhar com objetos e não com SQL. O Hibernate é um ORM. *(Módulo 03)*

## Parâmetro de consulta (query string)

A parte da URL depois do `?`, com pares `nome=valor` separados por `&`. Serve para filtrar, ordenar ou paginar uma coleção, sem mudar o recurso pedido. No Controller, cada parâmetro é recebido com `@RequestParam`. *(Módulo 10)*

```text
GET /produtos/faixa-de-preco?minimo=50&maximo=200
```

## @PathVariable

Pega um pedaço variável do caminho (o que está entre chaves) e entrega ao parâmetro do método, já convertido para o tipo dele. O nome entre chaves precisa ser igual ao do parâmetro, ou ser informado na anotação. Se a conversão falhar (`/produtos/abc` para um `Long`), a resposta é `400`. *(Módulo 05)*

```java
@GetMapping("/{id}/parcelas/{quantidade}")
public String parcelas(@PathVariable Long id, @PathVariable("quantidade") int vezes) { ... }
```

## Query method (consulta derivada)

Método declarado na interface do Repository, sem corpo, cujo **nome** descreve a consulta. O Spring Data lê o nome na inicialização e gera o SQL. Um nome com atributo inexistente impede a API de subir. *(Módulo 10)*

```java
List<Produto> findByPrecoLessThanEqualOrderByPrecoAsc(Double maximo);
// where preco <= ? order by preco
```

## Recurso

A "coisa" que a API gerencia. Em `/produtos/3`, o recurso é o produto de id 3. *(Módulo 00)*

## Referência de método

Forma curta de uma lambda que só repassa o parâmetro para um método já existente. Os dois-pontos duplos querem dizer "use este método aqui". *(Módulo 08)*

```java
ResponseEntity::ok      // o mesmo que: produto -> ResponseEntity.ok(produto)
Filme::getTitulo        // o mesmo que: filme -> filme.getTitulo()
```

## Regra das setas

A regra de dependência do MVC nesta trilha: o Controller conhece o Repository e o Model; o Repository conhece o Model; o Model não conhece ninguém. Uma seta no sentido contrário (por exemplo, o Repository devolvendo `ResponseEntity`) é uma violação, mesmo que o código compile. *(Módulo 02)*

## Regra de negócio

Uma decisão que vem do negócio, e não da tecnologia: "a loja nunca vende abaixo do custo", "um chamado resolvido não volta a ser aberto". Não é HTTP (não depende de como o pedido chegou) nem acesso a dados. O módulo 14 mostra o que acontece quando elas se acumulam no Controller. *(Módulo 14)*

## @RequestBody

Anotação no parâmetro do método que transforma o JSON do corpo da requisição num objeto Java. O Jackson cria o objeto vazio e chama o setter de cada campo que veio no JSON; campos desconhecidos são ignorados. *(Módulo 06)*

```java
@PostMapping
public ResponseEntity<?> cadastrar(@RequestBody Produto produto) { ... }
```

## @RequestMapping

Colocada na classe, define o prefixo de todas as rotas dela. O caminho final de cada método é o prefixo mais o caminho da anotação do método. *(Módulo 05)*

```java
@RequestMapping("/produtos")    // prefixo
public class ProdutoController {
    @GetMapping("/{id}")        // GET /produtos/{id}
    public ResponseEntity<Produto> buscar(@PathVariable Long id) { ... }
}
```

## Requisição (request)

O pedido que o cliente manda para a API: verbo, endereço, cabeçalhos e, às vezes, um corpo em JSON. *(Módulo 00)*

## Responsabilidade

Aquilo que uma parte do sistema faz, e que só ela deveria fazer. Quando duas classes fazem a mesma coisa, ou uma classe faz tudo, as responsabilidades estão misturadas. *(Módulo 01)*

## ResponseEntity

A resposta completa montada pelo Controller: corpo, status e cabeçalhos. Usada sempre que o status não é o `200` padrão. Os atalhos mais comuns são `ok`, `created`, `noContent`, `badRequest` e `notFound`; os que não têm corpo terminam em `.build()`. *(Módulo 06)*

```java
return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);   // 201
return ResponseEntity.notFound().build();                                              // 404
```

## Resposta (response)

O que a API devolve: um código de status e, quase sempre, um corpo em JSON. *(Módulo 00)*

## REST

Um estilo de API que organiza tudo em torno de **recursos** (produtos, músicas, alunos), cada um com seu endereço, e usa os verbos do HTTP para dizer o que fazer com eles. *(Módulo 00)*

## @RestController

Anotação que marca a classe como Controller de uma API: o que cada método devolve vira o **corpo** da resposta (objeto vira JSON, `String` vira texto). O `@Controller`, sem o "Rest", é usado em sites que devolvem páginas HTML. *(Módulo 05)*

## @RestControllerAdvice e @ExceptionHandler

O par que centraliza o tratamento de erros. `@RestControllerAdvice` marca uma classe cujos métodos valem para todos os controllers; `@ExceptionHandler(X.class)` marca o método que responde quando qualquer controller lançar a exceção `X`. É o balcão de reclamações da API: todo erro passa por ele e sai no mesmo formato. *(Módulo 12)*

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException e) { ... }
}
```

## Rota aninhada

Uma rota que expressa "isto pertence àquilo" no próprio caminho: `GET /categorias/1/produtos` são os produtos **da** categoria 1. Deve responder `404` quando o "pai" não existe, e não uma lista vazia. *(Módulo 13)*

## Roteamento

O trabalho de decidir qual método do Controller atende uma requisição. Na inicialização, o Spring lê as anotações de todos os `@RestController` e monta uma tabela "verbo + caminho → método"; a cada requisição, ele consulta essa tabela. Se o caminho não existe, responde `404`; se o caminho existe mas não com aquele verbo, responde `405`. *(Módulo 05)*

## Serialização

Transformar um objeto Java em JSON (na resposta). O caminho contrário, JSON para objeto (na requisição), é a **desserialização**. O Spring faz as duas automaticamente. *(Módulo 07)*

## Servidor

O programa que recebe os pedidos e responde. Nesta trilha, o servidor é a API que você constrói com Spring Boot, rodando em `http://localhost:8080`. *(Introdução)*

## Spring Boot

Framework que monta uma aplicação Java já pronta para rodar como servidor web. Você escreve as classes com as anotações certas, e ele cuida de receber as requisições e chamar o método correto. *(Módulo 00)*

## Spring Data JPA

A parte do Spring que escreve os Repositories por você. Basta declarar uma interface que estende `JpaRepository`, e na inicialização ele gera uma classe que a implementa, com os métodos de busca, gravação, contagem e remoção prontos. *(Módulo 04)*

## Starter

Uma dependência do Spring Boot que traz, de uma vez, várias bibliotecas que funcionam juntas. O `spring-boot-starter-web` traz o Spring MVC, o Tomcat e o Jackson; o `spring-boot-starter-data-jpa` traz o Hibernate e o Spring Data. *(Módulo 00)*

## Tipo genérico

Um tipo que recebe outro tipo como "parâmetro", escrito entre `< >`. Em `List<Produto>`, a lista trabalha com produtos; em `JpaRepository<Produto, Long>`, o Repository guarda produtos cujo id é `Long`. Com isso, o compilador recusa, por exemplo, um `findById` com um id de tipo errado. *(Módulo 04)*

## Tomcat

O servidor web que vem embutido no Spring Boot. Ele escuta a porta 8080, recebe cada requisição e a entrega ao Spring. A linha `Tomcat started on port 8080` no log diz que a API está pronta. *(Módulo 00)*

## URL

O endereço de um recurso: `http://localhost:8080/produtos/3`. A parte depois do servidor (`/produtos/3`) é o caminho, que o Spring usa para escolher o método do Controller. *(Introdução)*

## @Valid

Anotação colocada antes do `@RequestBody` que manda o Spring conferir as regras de Bean Validation do objeto **antes** de o método rodar. Sem ela, as anotações da entidade não são conferidas na requisição. Se alguma regra falhar, a resposta é `400` e o método nem é chamado. *(Módulo 11)*

```java
public ResponseEntity<Produto> cadastrar(@Valid @RequestBody Produto produto) { ... }
```

## Verbos HTTP

| Verbo | Uso nesta trilha |
| --- | --- |
| `GET` | Buscar dados, sem alterar nada |
| `POST` | Criar um recurso novo |
| `PUT` | Substituir um recurso inteiro |
| `PATCH` | Alterar parte de um recurso |
| `DELETE` | Remover um recurso |

## View (numa API)

A forma como os dados chegam a quem pediu: numa API, o JSON da resposta. Não existe um arquivo de View; ela é decidida pelos getters do Model e pelas anotações do Jackson. O que sai por ela pode ser lido por qualquer um que faça a requisição. *(Módulo 07)*

## WRITE_ONLY e READ_ONLY

Opções do `@JsonProperty` que liberam um sentido só. `WRITE_ONLY`: o cliente envia, mas o campo nunca sai (senha, custo). `READ_ONLY`: o campo sai, mas o que o cliente enviar é ignorado (id, data de cadastro). *(Módulo 07)*

```java
@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
private String senha;

@JsonProperty(access = JsonProperty.Access.READ_ONLY)
private LocalDateTime dataCadastro = LocalDateTime.now();
```
