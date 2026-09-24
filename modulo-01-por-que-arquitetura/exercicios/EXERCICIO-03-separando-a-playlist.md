# Exercício 03 — Separando a playlist (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | Model, Repository, Controller, injeção pelo construtor |

## Objetivo

Transformar uma API tudo junto em MVC, mantendo as respostas idênticas. É a versão MVC do exemplo do módulo, feita por você, em outro domínio.

## O código de partida

Gere um projeto no Initializr (`Artifact = playlist`, dependência **Spring Web**) e cole esta classe no pacote `com.trilhamvc.playlist`:

```java
@RestController
public class PlaylistController {

    private final List<Map<String, Object>> musicas = new ArrayList<>();
    private long proximoId = 1;

    @GetMapping("/musicas")
    public List<Map<String, Object>> listar() {
        return musicas;
    }

    @GetMapping("/musicas/{id}")
    public ResponseEntity<?> buscar(@PathVariable long id) {
        for (Map<String, Object> m : musicas) {
            if ((long) m.get("id") == id) {
                return ResponseEntity.ok(m);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/musicas")
    public ResponseEntity<?> adicionar(@RequestBody Map<String, Object> dados) {
        Object titulo = dados.get("titulo");
        Object artista = dados.get("artista");
        Object duracao = dados.get("duracaoSegundos");
        if (titulo == null || titulo.toString().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o titulo e obrigatorio");
        }
        if (!(duracao instanceof Number) || ((Number) duracao).intValue() <= 0) {
            return ResponseEntity.badRequest().body("Erro: a duracao deve ser maior que zero");
        }
        Map<String, Object> musica = new LinkedHashMap<>();
        musica.put("id", proximoId++);
        musica.put("titulo", titulo.toString().trim());
        musica.put("artista", artista == null ? "Desconhecido" : artista.toString());
        musica.put("duracaoSegundos", ((Number) duracao).intValue());
        musicas.add(musica);
        return ResponseEntity.ok(musica);
    }

    @GetMapping("/musicas/duracao-total")
    public String duracaoTotal() {
        int total = 0;
        for (Map<String, Object> m : musicas) {
            total += (int) m.get("duracaoSegundos");
        }
        return (total / 60) + " min " + (total % 60) + " s";
    }
}
```

Rode, teste e **anote as respostas** de cada requisição antes de mexer em qualquer coisa. Elas são o seu gabarito de comportamento.

## Requisitos

### Classe Musica (pacote `model`)

- Atributos `id` (Long), `titulo` (String), `artista` (String), `duracaoSegundos` (int), com getters e setters
- Construtor vazio
- Se `artista` chegar vazio, a resposta deve mostrar `"Desconhecido"`, como no original. Decida você onde essa regra mora e justifique num comentário

### Classe MusicaRepository (pacote `repository`)

- Anotada com `@Repository`
- É a única classe que conhece a lista
- Métodos `listarTodas()`, `buscarPorId(long id)` e `salvar(Musica m)`

### Classe MusicaController (pacote `controller`)

- Recebe o `MusicaRepository` pelo construtor
- Mesmas rotas e mesmas respostas do original
- Não conhece a lista e não usa `Map`

### A rota duracao-total

Nenhuma das três classes parece o lugar perfeito para ela. Coloque onde achar melhor e escreva, num comentário acima do método, **por que** escolheu esse lugar. Esta é a pergunta que o módulo 14 vai retomar.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/playlist/
  PlaylistApplication.java
  model/
    Musica.java
  repository/
    MusicaRepository.java
  controller/
    MusicaController.java
requisicoes.http
```

## Roteiro de teste

```http
POST http://localhost:8080/musicas
Content-Type: application/json

{ "titulo": "Aquarela", "duracaoSegundos": 250 }
```

Resposta esperada, depois da refatoração:

```text
200 OK

{"artista":"Desconhecido","duracaoSegundos":250,"id":1,"titulo":"Aquarela"}
```

Repare que a ordem dos campos mudou em relação à versão com `Map`, que devolvia `id`, `titulo`, `artista` e `duracaoSegundos`, na ordem em que foram colocados no mapa. Com a classe `Musica`, o Spring Boot 4 escreve os campos em ordem alfabética (o módulo 07 explica por quê). A ordem não muda o significado de um JSON: "respostas iguais" quer dizer os mesmos campos, com os mesmos valores.

Depois de cadastrar uma segunda música de 130 segundos, `GET /musicas/duracao-total` deve responder `6 min 20 s`.

## Critérios de aceitação

- [ ] Todas as respostas iguais às anotadas antes da refatoração
- [ ] Nenhum `Map` no código final
- [ ] O Controller não tem nenhuma lista como atributo
- [ ] O Repository é recebido pelo construtor, sem `new MusicaRepository()`
- [ ] Os dois comentários de justificativa estão escritos
- [ ] `requisicoes.http` entregue cobrindo as quatro rotas e os dois casos de erro

## Dica

Separe uma classe por vez, na ordem do exemplo do módulo: primeiro a `Musica` (o que é uma música), depois o `MusicaRepository` (onde as músicas ficam), por último o Controller. Rode o roteiro de teste a cada passo, e não só no fim.

## Desafio extra (opcional)

Adicione `DELETE /musicas/{id}`, respondendo `404` quando o id não existir. Quantas classes você precisou abrir?
