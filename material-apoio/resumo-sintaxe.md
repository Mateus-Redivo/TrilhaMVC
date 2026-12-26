# Resumo de sintaxe — cola rápida de MVC com Java e Spring Boot

Consulta rápida para ter aberta ao lado do código. A primeira parte é um mapa dos conceitos que aparecem em todo módulo (MVC, requisição, verbos, status). A segunda é a sintaxe, na ordem em que aparece nos módulos. Para as definições completas, veja o [GLOSSARIO](../GLOSSARIO.md). Para o que acontece por baixo do Spring e do banco, veja [pecas-do-spring-boot.md](pecas-do-spring-boot.md) e [persistencia-jpa-hibernate.md](persistencia-jpa-hibernate.md).

## Parte 1 — Mapa rápido

### O MVC numa API

| Parte | Papel, em uma frase | Onde fica | O que nunca faz |
| --- | --- | --- | --- |
| **Model** | Os dados do sistema e o acesso a eles: a entidade diz **o que é** um produto; o Repository diz **onde ele fica** | `model/` e `repository/` | Conhecer HTTP, rotas ou status |
| **View** | A forma como os dados chegam a quem pediu. Numa API, é o JSON da resposta, montado pelo Jackson a partir dos getters | as anotações `@Json...` na entidade (módulo 07) | Buscar dados ou decidir regras |
| **Controller** | Recebe a requisição, aciona o Model e devolve a resposta com o status certo | `controller/` | Guardar dados numa lista própria ou montar SQL |

O caminho de uma requisição:

```text
Cliente --HTTP--> Controller --> Repository --> banco
Cliente <--JSON-- Controller <-- Repository <-- banco
                  (View: o objeto vira JSON na saída)
```

A regra das setas: o Controller conhece o Repository e o Model; o Repository conhece o Model; o Model não conhece ninguém. A seta nunca aponta para cima.

Quando cada parte aparece: Model nos módulos 03, 04, 10 e 13; View no 07; Controller nos 05, 06, 08 e 09. Validação (11) e erros (12) atravessam as três.

### Anatomia de uma requisição e de uma resposta

Uma requisição HTTP é texto, em três partes: a linha inicial, os cabeçalhos e, depois de uma linha em branco, o corpo.

```http
POST /produtos HTTP/1.1                 <- linha inicial: verbo, caminho, versão
Host: localhost:8080                    <- cabeçalhos: "nome: valor", um por linha
Content-Type: application/json          <- o formato do corpo que está indo
                                        <- linha em branco: acabaram os cabeçalhos
{ "nome": "Teclado", "preco": 150.0 }   <- corpo (body): os dados enviados
```

A resposta tem a mesma forma, com o status na linha inicial:

```http
HTTP/1.1 201 Created                    <- linha inicial: versão, status, frase
Location: /produtos/9                   <- onde o recurso criado pode ser encontrado
Content-Type: application/json          <- o formato do corpo que está voltando

{"id":9,"nome":"Teclado","preco":150.0}
```

O **corpo** (*body*) é o conteúdo da mensagem: na requisição, os dados que o cliente manda (no POST, PUT e PATCH); na resposta, o que a API devolve. GET e DELETE normalmente não têm corpo na requisição, e o `204` não tem corpo na resposta.

Um dado pode viajar em três lugares diferentes:

| Onde | Exemplo | No Spring | Quando usar |
| --- | --- | --- | --- |
| No caminho | `/produtos/3` | `@PathVariable Long id` | Identificar **qual** recurso (módulo 05) |
| Na query string | `/produtos?nome=tec&maximo=100` | `@RequestParam String nome` | Filtrar, ordenar, paginar (módulo 10) |
| No corpo | `{ "nome": "Teclado" }` | `@RequestBody Produto produto` | Mandar os dados de um recurso (módulo 06) |

Cabeçalhos que aparecem na trilha:

| Cabeçalho | Vai em | Para que serve |
| --- | --- | --- |
| `Content-Type: application/json` | requisição e resposta | Diz o formato do corpo. Sem ele num POST, a API responde `415` |
| `Location: /produtos/9` | resposta `201` | Diz o endereço do recurso que acabou de ser criado |
| `Accept: application/json` | requisição | Diz o formato que o cliente quer receber (opcional aqui: a API só fala JSON) |

### Verbos HTTP

| Verbo | Para quê | Corpo na requisição? | Idempotente? | Sucesso típico | Módulo |
| --- | --- | --- | --- | --- | --- |
| `GET` | Buscar (lista ou um) | Não | Sim | `200` | 05, 08 |
| `POST` | Criar | Sim, o recurso novo | Não: dois POSTs criam dois | `201` + `Location` | 06, 08 |
| `PUT` | Substituir o recurso inteiro | Sim, o recurso completo | Sim | `200` | 09 |
| `PATCH` | Alterar parte do recurso | Sim, só os campos que mudam | Depende da operação | `200` | 09 |
| `DELETE` | Remover | Não | Sim: o estado final é o mesmo | `204` | 06, 09 |

**Idempotente** quer dizer que repetir a mesma requisição deixa o servidor no mesmo estado que fazer uma vez só.

### Códigos de status

O primeiro dígito diz de quem é a vez: `2xx` deu certo, `4xx` o cliente precisa mudar algo, `5xx` a falha é da API.

| Status | Nome | Quando usar | No Spring |
| --- | --- | --- | --- |
| `200` | OK | Deu certo e há algo para devolver | `ResponseEntity.ok(x)` ou devolver o objeto direto |
| `201` | Created | Um recurso foi criado (POST) | `ResponseEntity.created(uri).body(x)` |
| `204` | No Content | Deu certo e não há nada para devolver (DELETE) | `ResponseEntity.noContent().build()` |
| `400` | Bad Request | A requisição está errada: campo inválido, JSON quebrado, tipo errado | `@Valid` e o `GlobalExceptionHandler` |
| `404` | Not Found | O recurso (ou a rota) não existe | `RecursoNaoEncontradoException` |
| `405` | Method Not Allowed | A rota existe, mas não aceita esse verbo (`DELETE /produtos`) | o Spring responde sozinho |
| `409` | Conflict | A requisição é válida, mas conflita com o estado atual (nome repetido, categoria com produtos) | `RegraDeNegocioException` |
| `415` | Unsupported Media Type | O corpo não veio como JSON (faltou o `Content-Type`) | o Spring responde sozinho |
| `500` | Internal Server Error | Algo que ninguém previu. Nenhum erro previsível deve chegar aqui | o handler de `Exception` |

Lista vazia não é erro: `GET /produtos` sem produtos responde `200` com `[]`.

## Parte 2 — Sintaxe, módulo a módulo

### Controller mínimo (módulo 01)

```java
package com.trilhamvc.produtos.controller;

@RestController                      // esta classe responde requisições HTTP
@RequestMapping("/produtos")         // prefixo de todas as rotas da classe
public class ProdutoController {

    @GetMapping                      // GET /produtos
    public List<Produto> listar() {
        return repository.listarTodos();
    }

    @PostMapping                     // POST /produtos
    public Produto cadastrar(@RequestBody Produto produto) {   // JSON do corpo vira objeto
        return repository.salvar(produto);
    }
}
```

### Injeção pelo construtor (módulo 01)

```java
private final ProdutoRepository repository;

public ProdutoController(ProdutoRepository repository) {   // o Spring entrega o objeto pronto
    this.repository = repository;
}
```

### Pacotes e regra das setas (módulo 02)

```text
com.trilhamvc.<projeto>/
├── <Projeto>Application.java   o Spring só procura classes daqui para baixo
├── model/          não importa nada do projeto
├── repository/     importa só model
└── controller/     importa model e repository
```

### Dois Controllers, um Repository (módulo 02)

```java
@Repository                                   // o Spring cria UM objeto desta classe
public class ProdutoRepository { ... }

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final ProdutoRepository repository;

    public RelatorioController(ProdutoRepository repository) {   // recebe o MESMO bean do ProdutoController
        this.repository = repository;                            // nunca: new ProdutoRepository()
    }

    @GetMapping("/total-de-produtos")
    public String totalDeProdutos() {
        return "Total de produtos: " + repository.contar();
    }
}
```

### Entidade JPA (módulo 03)

```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity                                                  // a classe vira tabela
@Table(name = "produtos")                                // opcional: só se o nome da tabela for outro
public class Produto {

    @Id                                                  // chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // o banco numera: 1, 2, 3...
    private Long id;

    @Column(nullable = false, length = 100)              // obrigatória, até 100 caracteres
    private String nome;

    @Column(name = "codigo_barras", unique = true)       // outro nome de coluna, sem repetição
    private String codigoBarras;

    private Double preco;                                // Double aceita null ("não informado")

    public Produto() { }                                 // obrigatório para o JPA (e usado pelo Jackson)
}
```

### Banco H2 no application.properties (módulo 03)

```properties
spring.datasource.url=jdbc:h2:mem:loja
spring.h2.console.enabled=true
spring.jpa.show-sql=true
```

Console: `http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:loja`, usuário `sa`, senha em branco.

Dependências no `pom.xml`: `spring-boot-starter-data-jpa`, `spring-boot-h2console` e `com.h2database:h2` (com `<scope>runtime</scope>`).

### Repository com Spring Data (módulo 04)

```java
import org.springframework.data.jpa.repository.JpaRepository;

// <a entidade, o tipo do @Id>. Não precisa de @Repository nem de implementação.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
```

### Métodos prontos do JpaRepository (módulo 04)

```java
List<Produto> todos = repository.findAll();                   // todos (lista vazia se não houver)
Produto p = repository.findById(id).orElse(null);             // o produto, ou null (findById devolve um Optional)
Produto salvo = repository.save(produto);                     // id null: INSERT; id existente: UPDATE. Volta com o id
repository.deleteById(id);                                    // apaga (id inexistente: não faz nada, sem erro)
boolean existe = repository.existsById(id);                   // true / false
long quantidade = repository.count();                         // número de linhas

produto.setId(null);                                          // no POST: garante que o save sempre cria
```

### Dados iniciais com data.sql (módulo 04)

```properties
# application.properties: roda o data.sql DEPOIS de o Hibernate criar as tabelas
spring.jpa.defer-datasource-initialization=true
```

```sql
-- src/main/resources/data.sql (sem o id: o banco numera 1, 2, 3...)
INSERT INTO produto (nome, preco) VALUES ('Teclado', 150.0);
INSERT INTO produto (nome, preco) VALUES ('Mouse', 80.0);
```

### Rotas e verbos HTTP (módulo 05)

```java
@RestController                          // o retorno de cada método vira o corpo da resposta
@RequestMapping("/produtos")             // prefixo de todas as rotas da classe
public class ProdutoController {

    @GetMapping                          // GET    /produtos
    @GetMapping("/quantidade")           // GET    /produtos/quantidade (caminho fixo ganha de /{id})
    @GetMapping("/{id}")                 // GET    /produtos/{id}
    @PostMapping                         // POST   /produtos
    @PutMapping("/{id}")                 // PUT    /produtos/{id}  (substitui tudo)
    @PatchMapping("/{id}")               // PATCH  /produtos/{id}  (altera parte)
    @DeleteMapping("/{id}")              // DELETE /produtos/{id}
}
```

### @RequestMapping (módulo 05)

O `@RequestMapping` é a anotação "mãe" de todas as rotas: diz que caminho (e, opcionalmente, que verbo) chega a um método. As cinco anotações de verbo são atalhos dela.

```java
@RestController
@RequestMapping("/produtos")            // NA CLASSE: prefixo de todas as rotas da classe
public class ProdutoController {

    @GetMapping("/{id}")                // caminho final: prefixo + caminho do método = /produtos/{id}
    public Produto buscar(@PathVariable Long id) { ... }

    @GetMapping                         // sem caminho: o próprio prefixo, GET /produtos
    public List<Produto> listar() { ... }
}
```

```java
// Os atalhos e a forma longa são equivalentes:
@GetMapping("/{id}")
@RequestMapping(path = "/{id}", method = RequestMethod.GET)

// NO MÉTODO e sem "method": aceita QUALQUER verbo (GET, POST, DELETE...). Quase nunca é o que você quer
@RequestMapping("/qualquer")

// Vários caminhos para o mesmo método
@GetMapping({"/baratos", "/em-promocao"})

// Só entra neste método se a URL tiver o parâmetro "nome" (?nome=...)
@GetMapping(path = "/busca", params = "nome")
```

| Onde fica | O que faz |
| --- | --- |
| Na classe | Define o prefixo. Não escolhe verbo: quem escolhe é a anotação de cada método |
| No método, com `method` | Mapeia caminho e verbo, como os atalhos (`@GetMapping` = `method = RequestMethod.GET`) |
| No método, sem `method` | Mapeia só o caminho e aceita todos os verbos. Prefira sempre os atalhos |

Com o prefixo na classe, não repita o caminho nos métodos: `@GetMapping("/produtos/{id}")` dentro de uma classe com `@RequestMapping("/produtos")` vira `/produtos/produtos/{id}`.

### @PathVariable (módulo 05)

```java
// GET /produtos/1/parcelas/3  ->  id = 1, quantidade = 3 (convertidos para o tipo do parâmetro)
@GetMapping("/{id}/parcelas/{quantidade}")
public ResponseEntity<String> calcularParcelas(@PathVariable Long id, @PathVariable int quantidade) { ... }

// Nome do parâmetro diferente do nome entre chaves: diga qual usar
@GetMapping("/{turmaId}/alunos/{alunoId}")
public ResponseEntity<Aluno> buscarAluno(@PathVariable("turmaId") Long idDaTurma,
                                         @PathVariable("alunoId") Long idDoAluno) { ... }
```

### Convenções de rota (módulo 05)

```text
GET    /produtos              lista         (plural, sem verbo no caminho)
GET    /produtos/3            um            (não /produto/3, não /buscarProduto/3)
DELETE /produtos/3            remove        (nunca GET /produtos/apagar/3)
GET    /produtos/3/parcelas/2 hierarquia    (o que pertence a algo fica "dentro" dele)
GET    /produtos/preco-pix    minúsculas, hífen, sem acento
```

### ResponseEntity e status (módulo 06)

```java
return ResponseEntity.ok(produto);                                  // 200 com corpo
return ResponseEntity.created(URI.create("/produtos/" + salvo.getId()))
                     .body(salvo);                                  // 201 + cabeçalho Location
return ResponseEntity.noContent().build();                          // 204 sem corpo
return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");   // 400
return ResponseEntity.notFound().build();                           // 404 sem corpo
return ResponseEntity.status(HttpStatus.CONFLICT).body("...");      // qualquer outro status
```

```java
public ResponseEntity<Produto> buscar(...)   // o corpo é sempre um Produto
public ResponseEntity<?> cadastrar(...)      // o corpo pode ser de tipos diferentes (texto ou Produto)
public ResponseEntity<Void> remover(...)     // nunca tem corpo
```

### POST com 201 e Location (módulo 06)

```java
@PostMapping
public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {   // JSON do corpo vira objeto
    if (produto.getNome() == null || produto.getNome().isBlank()) {
        return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
    }
    produto.setId(null);
    Produto salvo = repository.save(produto);                        // o id só existe depois do save
    return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
}
```

### DELETE com 204 (módulo 06)

```java
@DeleteMapping("/{id}")
public ResponseEntity<Void> remover(@PathVariable Long id) {
    if (!repository.existsById(id)) {
        return ResponseEntity.notFound().build();   // deleteById sozinho não avisa que o id não existe
    }
    repository.deleteById(id);
    return ResponseEntity.noContent().build();
}
```

### Seguindo o Location no requisicoes.http (módulo 06)

```http
# @name criar
POST http://localhost:8080/tarefas
Content-Type: application/json

{ "titulo": "Estudar" }

###
GET http://localhost:8080{{criar.response.headers.Location}}
```

### Controlando o JSON (módulo 07)

```java
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonProperty(access = JsonProperty.Access.READ_ONLY)    // sai, mas não entra
private Long id;

@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)   // entra, mas não sai
private Double custo;

@JsonProperty(access = JsonProperty.Access.READ_ONLY)
@JsonFormat(pattern = "dd/MM/yyyy HH:mm")                // "22/09/2026 18:35" (MM = mês, mm = minuto)
private LocalDateTime dataCadastro = LocalDateTime.now();

public Double getPrecoPix() { ... }                      // getter calculado: vira "precoPix"

@JsonIgnore                                              // nem entra nem sai
public Double getMargem() { ... }

@JsonProperty("preco_venda")                             // renomeia o campo no JSON (entrada e saída)
public Double getPreco() { ... }
```

| Anotação | Entra? | Sai? |
| --- | --- | --- |
| (nenhuma) | Sim | Sim |
| `@JsonIgnore` | Não | Não |
| `WRITE_ONLY` | Sim | Não |
| `READ_ONLY` | Não | Sim |

### Ordem dos campos (módulo 07)

```java
// Padrão do Spring Boot 4: ordem alfabética, qualquer que seja a ordem na classe
// {"dataCadastro": "...", "id": 1, "nome": "Teclado", "preco": 150.0, "precoPix": 135.0}

@JsonPropertyOrder({"id", "nome", "preco"})   // curiosidade: ordem própria (os demais vêm depois)
public class Produto { ... }
```

### Optional, map e orElse (módulo 08)

```java
Optional<Produto> resultado = repository.findById(id);   // a caixa: pode estar vazia

resultado.isPresent();          // true se tem algo dentro
resultado.get();                // o conteúdo; lança NoSuchElementException se vazia (confira antes!)
resultado.orElse(alternativa);  // o conteúdo, ou a alternativa se vazia
resultado.map(p -> p.getNome()); // transforma o conteúdo; caixa vazia continua vazia

// GET por id: 200 com o produto ou 404, sem if e sem null
@GetMapping("/{id}")
public ResponseEntity<Produto> buscar(@PathVariable Long id) {
    return repository.findById(id)
            .map(ResponseEntity::ok)                      // o mesmo que: produto -> ResponseEntity.ok(produto)
            .orElse(ResponseEntity.notFound().build());   // não esqueça o .build()
}
```

### Lambda e referência de método (módulo 08)

```java
parametro -> expressao                   // lambda de uma linha: o resultado é a expressão
produto -> produto.getPreco() * 0.9      // "dado um produto, ele vira o preço com desconto"

Classe::metodo                           // referência de método: forma curta de p -> Classe.metodo(p)
ResponseEntity::ok                       // o mesmo que: p -> ResponseEntity.ok(p)
Filme::getTitulo                         // o mesmo que: f -> f.getTitulo()
```

### POST com 201 e Location (módulo 08)

```java
@PostMapping
public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
    // ... ifs de validação devolvendo ResponseEntity.badRequest().body("Erro: ...")
    Produto salvo = repository.save(produto);                   // volta com o id gerado pelo banco
    return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(salvo);
}

@JsonProperty(access = JsonProperty.Access.READ_ONLY)   // no id: o cliente não escolhe o id
private Long id;
```

### PUT, PATCH e DELETE (módulo 09)

```java
@PutMapping("/{id}")                                   // PUT: substitui tudo
public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
    // ... mesmos ifs de validação do POST
    return repository.findById(id)                     // 1. buscar (o id vem da URL, nunca do corpo)
            .map(existente -> {                        // lambda de várias linhas: chaves e return
                existente.setNome(dados.getNome());    // 2. alterar: todos os campos,
                existente.setPreco(dados.getPreco());  //    inclusive os que vieram null
                return ResponseEntity.ok(repository.save(existente));   // 3. salvar
            })
            .orElse(ResponseEntity.notFound().build());
}

@PatchMapping("/{id}")                                 // PATCH: só o que veio
public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Produto dados) {
    return repository.findById(id)
            .map(existente -> {
                if (dados.getPreco() != null) {        // null = "não enviado" (exige Double, não double)
                    existente.setPreco(dados.getPreco());
                }
                return ResponseEntity.ok(repository.save(existente));
            })
            .orElse(ResponseEntity.notFound().build());
}

@DeleteMapping("/{id}")                                // DELETE: 204 ou 404
public ResponseEntity<Void> remover(@PathVariable Long id) {
    if (!repository.existsById(id)) {
        return ResponseEntity.notFound().build();
    }
    repository.deleteById(id);
    return ResponseEntity.noContent().build();
}
```

### Query methods (módulo 10)

```java
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByNome(String nome);                              // where nome = ?
    List<Produto> findByNomeContainingIgnoreCase(String trecho);        // where upper(nome) like upper('%trecho%')
    List<Produto> findByNomeStartingWith(String inicio);                // where nome like 'inicio%'
    List<Produto> findByPrecoBetween(Double minimo, Double maximo);     // where preco between ? and ? (inclui as pontas)
    List<Produto> findByPrecoLessThanEqualOrderByPrecoAsc(Double max);  // where preco <= ? order by preco
    List<Produto> findByNomeAndPreco(String nome, Double preco);        // where nome = ? and preco = ?
    List<Produto> findAllByOrderByNomeAsc();                            // todos, order by nome
    long countByPrecoLessThan(Double valor);                            // select count(*) ...
    boolean existsByNomeIgnoreCase(String nome);                        // existe alguma linha?
}
// Os parâmetros entram nos ? pela POSIÇÃO. Nome de atributo errado: a API não sobe.
```

### @RequestParam (módulo 10)

```java
@GetMapping                                           // GET /produtos  ou  GET /produtos?nome=tec
public List<Produto> listar(@RequestParam(required = false) String nome) { ... }   // não veio: null

@GetMapping("/faixa-de-preco")                        // GET /produtos/faixa-de-preco?minimo=50&maximo=200
public ResponseEntity<?> listarPorFaixaDePreco(@RequestParam Double minimo,        // obrigatório:
                                               @RequestParam Double maximo) { ... } // não veio = 400

@GetMapping("/baratos")                               // GET /produtos/baratos  ou  ?maximo=200
public List<Produto> listarBaratos(@RequestParam(defaultValue = "100") Double maximo) { ... } // não veio: 100
```

### Bean Validation (módulo 11)

```java
// pom.xml: spring-boot-starter-validation
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@NotBlank(message = "o nome e obrigatorio")            // recusa null, "" e "   "
@Size(max = 100, message = "o nome deve ter no maximo 100 caracteres")
private String nome;

@NotNull(message = "o preco e obrigatorio")            // "veio?"
@PositiveOrZero(message = "o preco deve ser maior ou igual a zero")   // "o valor faz sentido?"
private Double preco;

@PostMapping
public ResponseEntity<Produto> cadastrar(@Valid @RequestBody Produto produto) { ... }   // @Valid liga a conferência
```

| Anotação | Recusa |
| --- | --- |
| `@NotNull` | `null` |
| `@NotEmpty` | `null`, `""` |
| `@NotBlank` | `null`, `""`, `"   "` |
| `@Size(min, max)` | texto ou lista fora do tamanho |
| `@Min` / `@Max` | número abaixo / acima do limite |
| `@Positive` / `@PositiveOrZero` | `0` e negativos / só negativos |
| `@Email`, `@Past`, `@Pattern(regexp = "...")` | e-mail inválido, data não passada, texto fora do padrão |

Só as três `@Not...` recusam `null`. O PATCH não usa `@Valid` (o corpo é parcial).

### Regra com dois campos (módulo 11)

```java
@AssertTrue(message = "a data de fim deve ser igual ou posterior a data de inicio")
@JsonIgnore                                  // sem ele, "periodoValido" apareceria no JSON
public boolean isPeriodoValido() {
    if (dataInicio == null || dataFim == null) {
        return true;                         // quem reclama da ausência é o @NotNull
    }
    return !dataFim.isBefore(dataInicio);
}
```

### Exceções e handler global (módulo 12)

```java
public class RecursoNaoEncontradoException extends RuntimeException {   // unchecked: sem throws
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " nao encontrado");
    }
}

// No Controller: lança e segue; nenhum try/catch
@GetMapping("/{id}")
public Produto buscar(@PathVariable Long id) {                           // 200 com o objeto direto
    return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("produto", id));
}

@RestControllerAdvice                                    // vale para todos os controllers
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)   // quando alguém lançar esta exceção...
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), null);   // ...responda assim
    }

    @ExceptionHandler(Exception.class)                   // último recurso: o mais genérico
    public ResponseEntity<ErroResposta> tratarInesperado(Exception e) {
        log.error("Erro inesperado", e);                 // o detalhe vai para o log, não para o cliente
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno, tente novamente mais tarde", null);
    }
}

@JsonInclude(JsonInclude.Include.NON_NULL)               // atributo nulo não sai no JSON
public class ErroResposta { ... }                        // status, mensagem, campos, momento
```

| Exceção | Quando acontece | Status |
| --- | --- | --- |
| `MethodArgumentNotValidException` | o `@Valid` reprovou | `400` |
| `HttpMessageNotReadableException` | JSON malformado ou tipo errado (`"preco": "abc"`) | `400` |
| `MethodArgumentTypeMismatchException` | `/produtos/abc` | `400` |
| `MissingServletRequestParameterException` | faltou um `@RequestParam` obrigatório | `400` |
| `HttpMediaTypeNotSupportedException` | sem `Content-Type: application/json` | `415` |
| `NoResourceFoundException` | rota que não existe | `404` |
| `HttpRequestMethodNotSupportedException` | verbo que a rota não aceita | `405` |

### Relacionamento um-para-muitos (módulo 13)

```java
// Lado "muitos": o DONO. A coluna categoria_id fica na tabela produto.
@ManyToOne
@JoinColumn(name = "categoria_id")
private Categoria categoria;

// Lado "um": o espelho. mappedBy = o nome do atributo do outro lado.
@OneToMany(mappedBy = "categoria")
@JsonIgnore                                   // corta o JSON infinito: Produto -> Categoria -> produtos -> ...
private List<Produto> produtos = new ArrayList<>();
```

```java
List<Produto> findByCategoriaId(Long categoriaId);      // navega pelo relacionamento: where categoria_id = ?
boolean existsByCategoriaId(Long categoriaId);          // antes de apagar a categoria: 409 se true

@GetMapping("/{id}/produtos")                           // rota aninhada: GET /categorias/1/produtos
public List<Produto> listarProdutos(@PathVariable Long id) { ... }
```

```json
{ "nome": "Mouse Gamer", "preco": 199.9, "categoria": { "id": 1 } }
```

No POST, o corpo aponta a categoria só pelo id; o Controller busca a categoria no `CategoriaRepository` (404 se não existir) antes de salvar.

### enum na entidade (módulo 15)

```java
public enum StatusChamado {                  // uma lista fechada de valores
    ABERTO,
    EM_ATENDIMENTO,
    RESOLVIDO
}

@Enumerated(EnumType.STRING)                 // grava o NOME ("ABERTO"), não a posição (0)
@Column(nullable = false)
private StatusChamado status = StatusChamado.ABERTO;

StatusChamado.values();                      // todos os valores, na ordem da declaração
status.name();                               // "ABERTO"
List<Chamado> findByStatus(StatusChamado status);   // query method com enum
long countByStatus(StatusChamado status);
```

No JSON e na URL, o enum viaja como texto: `"status": "ABERTO"`, `?status=ABERTO`. Um valor que não existe (`"FECHADO"`) vira `400`.
