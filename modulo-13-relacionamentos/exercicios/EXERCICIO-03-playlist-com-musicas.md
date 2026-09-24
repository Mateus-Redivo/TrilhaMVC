# Exercício 03 — Playlist com músicas (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 2h | `@ManyToOne`, `@OneToMany(mappedBy)`, rotas aninhadas com dois `@PathVariable`, JSON sem ciclo, apagar o pai |

## Objetivo

A playlist do módulo 01 cresce: agora existem várias playlists, e cada música pertence a uma delas. Toda a parte das músicas fica **dentro** da playlist na URL (`/playlists/1/musicas/2`). O desafio é que a música não traz a playlist no corpo: quem diz a playlist é a URL.

## Requisitos

Projeto `playlist`, pacote `com.trilhamvc.playlist`, banco `jdbc:h2:mem:playlist`, mesmas dependências do exemplo.

### Classe Playlist (pacote `model`)

- `id` (Long, gerado pelo banco, sai mas não entra)
- `nome` (String), obrigatório: `"o nome da playlist e obrigatorio"`
- `musicas` (List de Musica), o lado `@OneToMany(mappedBy)`. Sai na resposta, não entra no `POST`

### Classe Musica (pacote `model`)

- `id` (Long, gerado pelo banco, sai mas não entra)
- `titulo` (String), obrigatório: `"o titulo e obrigatorio"`
- `artista` (String), opcional
- `duracaoSegundos` (Integer), obrigatório e maior que zero: `"a duracao deve ser maior que zero"`
- `playlist` (Playlist), o lado dono. **Nunca** aparece no JSON (nem entra, nem sai): a URL já diz de qual playlist a música é

### Repositories (pacote `repository`)

- `PlaylistRepository`
- `MusicaRepository` com três query methods: as músicas de uma playlist, "existe alguma música nesta playlist?" e "a música de id X **na** playlist de id Y"

### Pacote `exception`

Copie o do exemplo do módulo e ajuste o pacote.

### PlaylistController (pacote `controller`)

| Verbo e rota | Sucesso | Erros |
| --- | --- | --- |
| `GET /playlists` | `200` | |
| `GET /playlists/{id}` | `200`, com as músicas | `404` |
| `POST /playlists` | `201` + `Location` | `400` |
| `DELETE /playlists/{id}` | `204` | `404`; `409` se tiver músicas |
| `GET /playlists/{id}/musicas` | `200` (pode ser `[]`) | `404` se a playlist não existe |
| `POST /playlists/{id}/musicas` | `201` + `Location: /playlists/{id}/musicas/{musicaId}` | `400`; `404` se a playlist não existe |
| `GET /playlists/{playlistId}/musicas/{musicaId}` | `200` | `404` se a música não existe **ou é de outra playlist** |
| `DELETE /playlists/{playlistId}/musicas/{musicaId}` | `204` | `404`, pela mesma regra |

### data.sql

- Playlists `Estudo` (1), `Treino` (2) e `Vazia` (3)
- `Aquarela` (Toquinho, 250 s) e `Vinheta` (Banda X, 130 s) na playlist 1; `Corrida` (DJ Y, 200 s) na playlist 2

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/playlist/
  PlaylistApplication.java
  model/
    Playlist.java
    Musica.java
  repository/
    PlaylistRepository.java
    MusicaRepository.java
  exception/
    (os 4 arquivos do exemplo)
  controller/
    PlaylistController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/playlists/1
```

Resposta esperada:

```text
200 OK

{"id":1,"musicas":[{"artista":"Toquinho","duracaoSegundos":250,"id":1,"titulo":"Aquarela"},{"artista":"Banda X","duracaoSegundos":130,"id":2,"titulo":"Vinheta"}],"nome":"Estudo"}
```

```http
POST http://localhost:8080/playlists/3/musicas
Content-Type: application/json

{ "titulo": "Silencio", "artista": "Ninguem", "duracaoSegundos": 60 }
```

Resposta esperada:

```text
201 Created
Location: /playlists/3/musicas/4

{"artista":"Ninguem","duracaoSegundos":60,"id":4,"titulo":"Silencio"}
```

Casos que precisam funcionar:

- `GET /playlists/2/musicas/1` responde `404`: a música 1 existe, mas é da playlist 1
- `DELETE /playlists/1` responde `409` com `"playlist possui musicas e nao pode ser removida"`
- `GET /playlists/99/musicas` responde `404`, e `GET /playlists/3/musicas` (antes do POST acima) responde `200 []`

## Critérios de aceitação

- [ ] Nenhuma resposta entra em ciclo
- [ ] O corpo do `POST /playlists/{id}/musicas` não tem playlist: ela vem da URL
- [ ] Uma música nunca é encontrada pela URL de outra playlist
- [ ] Nenhum caminho do roteiro responde `500`
- [ ] O `@Valid` do `POST` de música funciona mesmo sem a playlist no corpo
- [ ] `requisicoes.http` cobre as oito rotas e todos os erros da tabela

## Dica

O `@Valid` confere a música **antes** de o seu método rodar, quando a playlist ainda não foi associada. Pense no que acontece se você colocar `@NotNull` no atributo `playlist`. Para a regra "a música X na playlist Y", um query method pode devolver `Optional<Musica>`, exatamente como o `findById`: `findByIdAndPlaylistId(Long id, Long playlistId)`.

## Desafio extra (opcional)

Acrescente `GET /playlists/{id}/duracao-total`, respondendo `6 min 20 s` para a playlist 1. Escreva num comentário **por que** você colocou esse cálculo onde colocou. É a mesma pergunta do exercício 03 do módulo 01, e o módulo 14 começa por ela.

## Para pensar (traga para a aula)

Seu Controller agora recebe dois repositories e decide sozinho três regras: "a música é desta playlist?", "a playlist pode ser apagada?" e "a playlist existe?". Quantas dessas decisões têm a ver com HTTP?
