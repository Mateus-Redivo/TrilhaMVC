# Exercício 03 — Corrigindo rotas ruins (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | convenções REST, verbo certo para cada ação, `@RequestMapping` como prefixo, caminho fixo × variável |

## Objetivo

Refatorar uma API que funciona, mas cujas rotas foram escritas sem nenhuma convenção. Você vai trocar caminhos e verbos sem mudar o que cada operação faz, e registrar o "de → para" para quem usa a API saber o que mudou.

## O código de partida

Gere um projeto no Initializr com `Artifact = agenda` e as mesmas dependências do exercício 02 (Web, Data JPA, H2 e `spring-boot-h2console`). Banco: `jdbc:h2:mem:agenda`.

`model/Contato.java`:

```java
@Entity
public class Contato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    private String telefone;

    private boolean favorito;

    public Contato() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public boolean isFavorito() { return favorito; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }
}
```

`repository/ContatoRepository.java`:

```java
public interface ContatoRepository extends JpaRepository<Contato, Long> {
}
```

`src/main/resources/data.sql`:

```sql
INSERT INTO contato (nome, telefone, favorito) VALUES ('Ana Souza', '11 91111-1111', true);
INSERT INTO contato (nome, telefone, favorito) VALUES ('Bruno Lima', '11 92222-2222', false);
INSERT INTO contato (nome, telefone, favorito) VALUES ('Carla Dias', '11 93333-3333', true);
```

`controller/AgendaController.java`, o problema:

```java
@RestController
public class AgendaController {

    private final ContatoRepository repository;

    public AgendaController(ContatoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/getContatos")
    public List<Contato> getContatos() {
        return repository.findAll();
    }

    @GetMapping("/contato/{id}")
    public ResponseEntity<Contato> contato(@PathVariable Long id) {
        Contato contato = repository.findById(id).orElse(null);
        if (contato == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(contato);
    }

    @PostMapping("/cadastrarContato")
    public ResponseEntity<?> novo(@RequestBody Contato contato) {
        if (contato.getNome() == null || contato.getNome().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        return ResponseEntity.ok(repository.save(contato));
    }

    @GetMapping("/contato/deletar/{id}")
    public String deletar(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return "Contato nao encontrado";
        }
        repository.deleteById(id);
        return "Contato removido";
    }

    @GetMapping("/Contatos/Favoritos")
    public List<Contato> favoritos() {
        List<Contato> favoritos = new ArrayList<>();
        for (Contato c : repository.findAll()) {
            if (c.isFavorito()) {
                favoritos.add(c);
            }
        }
        return favoritos;
    }

    @GetMapping("/contatos/total_de_contatos")
    public long total() {
        return repository.count();
    }

    @PostMapping("/contatos/favoritar/{id}")
    public ResponseEntity<Contato> favoritar(@PathVariable Long id) {
        Contato contato = repository.findById(id).orElse(null);
        if (contato == null) {
            return ResponseEntity.notFound().build();
        }
        contato.setFavorito(true);
        return ResponseEntity.ok(repository.save(contato));
    }
}
```

Rode, teste cada rota e **anote as respostas** antes de mexer em qualquer coisa.

## Requisitos

### Parte 1 — O diagnóstico

Crie um arquivo `DE-PARA.md` na raiz do projeto com uma tabela: rota antiga, rota nova, e qual convenção a rota antiga violava. Uma rota pode violar mais de uma.

### Parte 2 — A refatoração

- Renomeie a classe para `ContatoController` e coloque o prefixo do recurso na classe
- Todas as rotas passam a começar pelo mesmo recurso, no plural e em minúsculas
- Nenhum caminho com verbo, maiúscula, `_` ou acento
- Os métodos seguem os nomes da trilha (`listar`, `buscar`, `cadastrar`, `remover`, `contar`...)
- Remover um contato que não existe passa a responder `404` (hoje responde `200` com um texto)
- Além de marcar como favorito, a API passa a permitir **desmarcar**. Pense no favorito como algo que "pertence" ao contato e que pode ser colocado ou tirado, e escolha os verbos de acordo

O comportamento de cada operação (o que ela lê e o que ela grava) não muda.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/agenda/
  AgendaApplication.java
  model/
    Contato.java
  repository/
    ContatoRepository.java
  controller/
    ContatoController.java
src/main/resources/
  application.properties
  data.sql
DE-PARA.md
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/contatos/favoritos
```

Resposta esperada:

```text
200 OK

[{"favorito": true, "id": 1, "nome": "Ana Souza", "telefone": "11 91111-1111"}, {"favorito": true, "id": 3, "nome": "Carla Dias", "telefone": "11 93333-3333"}]
```

```http
DELETE http://localhost:8080/contatos/99
```

Resposta esperada:

```text
404 Not Found
```

```http
GET http://localhost:8080/contato/deletar/2
```

Resposta esperada (a rota antiga não existe mais):

```text
404 Not Found
```

## Critérios de aceitação

- [ ] `DE-PARA.md` com as sete rotas antigas, a rota nova de cada uma e as convenções violadas
- [ ] Nenhuma rota nova repete o prefixo: ele está só na classe
- [ ] Nenhuma operação que altera dados usa `GET`
- [ ] `GET /contatos/favoritos` e `GET /contatos/quantidade` funcionam ao lado de `GET /contatos/{id}`
- [ ] Remover um id inexistente responde `404`
- [ ] Marcar e desmarcar favorito funcionam, e desmarcar é uma rota nova documentada no `DE-PARA.md`
- [ ] `requisicoes.http` entregue cobrindo todas as rotas novas e os casos de `404`

## Dica

Para cada rota antiga, faça duas perguntas: "com o quê?" e "o que fazer?". A primeira resposta vira o caminho; a segunda vira o verbo. No favorito, o "com o quê" é o favorito **do** contato 3.

## Para pensar (traga para a aula)

Um aplicativo de celular já usava `/getContatos`. Depois da sua refatoração, ele quebra. Como uma API de verdade muda rotas sem deixar os clientes na mão?

## Desafio extra (opcional)

Acrescente `GET /contatos/{id}/telefone`, que devolve só o telefone do contato como texto. Ele conflita com alguma rota que já existe?
