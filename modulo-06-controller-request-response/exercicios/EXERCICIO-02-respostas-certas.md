# Exercício 02 — Respostas certas (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | `ResponseEntity`, 200 × 201 × 204 × 400 × 404, cabeçalho `Location` |

## Objetivo

Corrigir uma API que funciona, mas mente no status: ela responde `200` para tudo, até quando não achou nada ou quando recusou os dados. Você vai manter o comportamento e trocar só o que a resposta diz.

## O código de partida

Gere um projeto no Initializr com `Artifact = petshop` e as dependências **Spring Web**, **Spring Data JPA** e **H2 Database**, mais a `spring-boot-h2console` no `pom.xml`, como no exemplo do módulo. Banco: `jdbc:h2:mem:petshop`.

`model/Pet.java`:

```java
@Entity
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nome;

    private String especie;

    private Integer idade;

    public Pet() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public Integer getIdade() { return idade; }
    public void setIdade(Integer idade) { this.idade = idade; }
}
```

`repository/PetRepository.java`:

```java
public interface PetRepository extends JpaRepository<Pet, Long> {
}
```

`src/main/resources/data.sql`:

```sql
INSERT INTO pet (nome, especie, idade) VALUES ('Rex', 'cachorro', 4);
INSERT INTO pet (nome, especie, idade) VALUES ('Mimi', 'gato', 2);
INSERT INTO pet (nome, especie, idade) VALUES ('Pingo', 'calopsita', 1);
```

`controller/PetController.java`, o problema:

```java
@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetRepository repository;

    public PetController(PetRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Pet> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Pet buscar(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @PostMapping
    public Object cadastrar(@RequestBody Pet pet) {
        if (pet.getNome() == null || pet.getNome().isBlank()) {
            return "Erro: o nome e obrigatorio";
        }
        if (pet.getIdade() != null && pet.getIdade() < 0) {
            return "Erro: a idade nao pode ser negativa";
        }
        return repository.save(pet);
    }

    @DeleteMapping("/{id}")
    public String remover(@PathVariable Long id) {
        repository.deleteById(id);
        return "Pet removido";
    }
}
```

## Requisitos

### Parte 1 — O diagnóstico

Rode o projeto de partida e preencha esta tabela num arquivo `DIAGNOSTICO.md`:

| Requisição | Status atual | Corpo atual | Status certo |
| --- | --- | --- | --- |
| `GET /pets/1` | | | |
| `GET /pets/99` | | | |
| `POST /pets` com um pet válido | | | |
| `POST /pets` sem nome | | | |
| `POST /pets` com idade `-1` | | | |
| `DELETE /pets/1` | | | |
| `DELETE /pets/99` | | | |

### Parte 2 — A correção

Altere só o `PetController`:

- `GET /pets/{id}`: `200` com o pet, ou `404` sem corpo
- `POST /pets`: `201` com o pet salvo e o cabeçalho `Location` apontando para ele; `400` com a mensagem de erro nos dois casos inválidos
- `DELETE /pets/{id}`: `204` sem corpo, ou `404` se o pet não existe
- Nenhum método devolve `Object` nem `null`

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/petshop/
  PetshopApplication.java
  model/
    Pet.java
  repository/
    PetRepository.java
  controller/
    PetController.java
src/main/resources/
  application.properties
  data.sql
DIAGNOSTICO.md
requisicoes.http
```

## Roteiro de teste

```http
POST http://localhost:8080/pets
Content-Type: application/json

{
  "nome": "Bolinha",
  "especie": "hamster",
  "idade": 1
}
```

Resposta esperada:

```text
201 Created
Location: /pets/4

{"especie": "hamster", "id": 4, "idade": 1, "nome": "Bolinha"}
```

```http
DELETE http://localhost:8080/pets/99
```

Resposta esperada:

```text
404 Not Found
```

## Critérios de aceitação

- [ ] `DIAGNOSTICO.md` com as sete linhas preenchidas antes da correção
- [ ] Os sete casos da tabela respondem com o status da coluna "Status certo"
- [ ] O `POST` válido devolve o cabeçalho `Location` com o id do pet criado
- [ ] Nenhum `200` sobrou em caso de erro
- [ ] `requisicoes.http` entregue cobrindo os sete casos

## Dica

Comece pelo tipo de retorno de cada método. Quando ele vira `ResponseEntity<...>`, o compilador passa a recusar cada `return` que ainda não diz o status, e ele mesmo aponta o que falta corrigir.

## Para pensar (traga para a aula)

No projeto de partida, `DELETE /pets/99` responde `Pet removido`, mesmo sem nenhum pet 99. Por que o `deleteById` não reclamou? Que consequência isso tem para quem usa a API?
