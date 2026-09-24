# Exercício 03 — PATCH seguro (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | PATCH, tipos primitivos × objetos (`double` × `Double`), `null` como "não enviado", prova por requisições |

## Objetivo

Consertar um PATCH que apaga dados sem ninguém perceber, e **provar** o conserto com uma sequência de requisições. A causa não está no Controller sozinho: está nos tipos da entidade.

## Código de partida

A cantina da escola tem uma API de lanches. Gere um projeto com `Artifact = cantina` e as mesmas dependências do exemplo do módulo (banco `jdbc:h2:mem:cantina`), e use estas classes:

```java
@Entity
public class Lanche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    private double preco;
    private int estoque;
    private boolean disponivel;

    public Lanche() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
}
```

```java
@RestController
@RequestMapping("/lanches")
public class LancheController {

    private final LancheRepository repository;

    public LancheController(LancheRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Lanche> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lanche> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Lanche> alterar(@PathVariable Long id, @RequestBody Lanche dados) {
        return repository.findById(id)
                .map(existente -> {
                    if (dados.getNome() != null) {
                        existente.setNome(dados.getNome());
                    }
                    existente.setPreco(dados.getPreco());
                    existente.setEstoque(dados.getEstoque());
                    existente.setDisponivel(dados.isDisponivel());
                    return ResponseEntity.ok(repository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
```

`LancheRepository` estende `JpaRepository<Lanche, Long>`. O `data.sql`:

```sql
INSERT INTO lanche (nome, preco, estoque, disponivel) VALUES ('Pao de queijo', 4.5, 30, TRUE);
INSERT INTO lanche (nome, preco, estoque, disponivel) VALUES ('Coxinha', 6.0, 20, TRUE);
INSERT INTO lanche (nome, preco, estoque, disponivel) VALUES ('Suco natural', 7.0, 0, FALSE);
```

## Requisitos

### Parte 1: reproduza o defeito

Antes de mudar qualquer coisa, rode `PATCH /lanches/2` com `{"estoque": 5}` e depois `GET /lanches/2`. Anote o que aconteceu com o preço e com a disponibilidade da coxinha, e explique a causa num comentário no topo do `LancheController`.

### Parte 2: conserte

- A entidade passa a usar `Double`, `Integer` e `Boolean`. Com `Boolean` (objeto), escreva o getter como `getDisponivel()`.
- O PATCH altera só os campos que vieram (não nulos).
- O PATCH valida só o que veio, respondendo `400` com texto: nome vazio (`Erro: o nome nao pode ficar vazio`), preço negativo (`Erro: o preco deve ser maior ou igual a zero`), estoque negativo (`Erro: o estoque deve ser maior ou igual a zero`).
- `{"preco": 0}` é um pedido legítimo (lanche de cortesia no dia da festa) e deve ser aceito. Por isso, um conserto como `if (dados.getPreco() != 0)` **não** serve.
- Id inexistente responde `404`.

### Parte 3: prove

Escreva um `requisicoes.http` que funcione como prova, de cima para baixo com a API recém-iniciada: para cada campo, um PATCH que manda **só** aquele campo, seguido de um GET mostrando que os outros três não mudaram. Inclua o PATCH com preço zero, o PATCH com `{}` e os três casos de `400`.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/cantina/
  CantinaApplication.java
  model/
    Lanche.java
  repository/
    LancheRepository.java
  controller/
    LancheController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
PATCH http://localhost:8080/lanches/2
Content-Type: application/json

{
  "estoque": 5
}
```

Resposta esperada, depois do conserto:

```text
200 OK

{"disponivel":true,"estoque":5,"id":2,"nome":"Coxinha","preco":6.0}
```

```http
PATCH http://localhost:8080/lanches/1
Content-Type: application/json

{
  "preco": 0
}
```

Resposta esperada:

```text
200 OK

{"disponivel":true,"estoque":30,"id":1,"nome":"Pao de queijo","preco":0.0}
```

## Critérios de aceitação

- [ ] Comentário da Parte 1 explicando por que `double`, `int` e `boolean` tornam o PATCH impossível de acertar
- [ ] Entidade com `Double`, `Integer` e `Boolean`
- [ ] Um PATCH com um único campo nunca altera os outros três
- [ ] `{"preco": 0}` aceito e gravado como `0.0`; `{"disponivel": false}` aceito
- [ ] Os três casos de `400` e o `404` funcionando
- [ ] `requisicoes.http` de prova com PATCH + GET para cada um dos quatro campos

## Dica

Pergunte, para cada tipo: quando o JSON não traz este campo, que valor o atributo tem depois que o Jackson cria o objeto? Para `double`, `int` e `boolean`, a resposta não é `null`.

## Para pensar (traga para a aula)

A cantina quer "tirar o preço" de um lanche que ainda não foi precificado, deixando o campo vazio. Com a convenção "`null` = não enviado", dá para fazer isso pelo PATCH? Que alternativas existem (outro verbo, uma rota específica, outra convenção no JSON), e o que cada uma custa?
