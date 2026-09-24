# Exercício 02 — Nova funcionalidade (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 2h | entidade nova com relacionamento, rotas aninhadas, `@Valid`, regra de negócio com `409`, mexer em código existente sem quebrar |

## Objetivo

A equipe de TI pediu um jeito de registrar o andamento de cada chamado: "reiniciei o computador", "vou trocar a memória amanhã". Você vai acrescentar **comentários** aos chamados na API do exemplo, seguindo os padrões que o sistema já usa. O desafio real não é o código novo: é encaixá-lo num sistema que já existe sem quebrar nenhuma das 62 requisições do `requisicoes.http` original.

## Código de partida

Uma cópia da pasta `exemplo/` deste módulo. Trabalhe na cópia, não no original.

## Requisitos

### Classe Comentario (pacote `model`)

| Atributo | Regra | Mensagem |
| --- | --- | --- |
| `id` (Long) | Gerado pelo banco; sai na resposta, não entra | |
| `texto` (String) | Obrigatório, sem ser só espaços; no máximo 500 caracteres | `o texto e obrigatorio` / `o texto deve ter no maximo 500 caracteres` |
| `autor` (String) | Obrigatório, sem ser só espaços; no máximo 100 caracteres | `o autor e obrigatorio` / `o autor deve ter no maximo 100 caracteres` |
| `dataCriacao` (LocalDateTime) | Preenchida com o momento da criação; sai no formato `dd/MM/yyyy HH:mm`, não entra | |
| `chamado` (Chamado) | O lado dono do relacionamento. **Nunca** aparece no JSON: o chamado vem da URL | |

O `Chamado` não ganha nenhuma lista de comentários: o JSON de um chamado continua igual ao de hoje.

### ComentarioRepository (pacote `repository`)

Três query methods: os comentários de um chamado, do mais antigo para o mais novo; "o comentário X **do** chamado Y"; e "este chamado tem algum comentário?".

### Rotas

Crie um `ComentarioController` (em vez de aumentar o `ChamadoController`, que já é o maior do sistema).

| Verbo e rota | Sucesso | Erros |
| --- | --- | --- |
| `GET /chamados/{id}/comentarios` | `200`, lista em ordem de criação (pode ser `[]`) | `404` se o chamado não existe |
| `GET /chamados/{chamadoId}/comentarios/{comentarioId}` | `200` | `404` se o comentário não existe **ou é de outro chamado** |
| `POST /chamados/{id}/comentarios` | `201` + `Location: /chamados/{id}/comentarios/{comentarioId}` | `400`; `404` se o chamado não existe; `409` se o chamado está `RESOLVIDO`, com a mensagem `chamado resolvido nao recebe comentarios` |

### A mudança no que já existe

Hoje, `DELETE /chamados/{id}` apaga um chamado `ABERTO`. Com comentários, o banco vai recusar esse DELETE (os comentários apontam para o chamado), e o cliente receberia `500`. Faça o DELETE responder `409` com a mensagem `chamado com comentarios nao pode ser removido`.

### data.sql

Acrescente três comentários: dois no chamado 2 (autor `Bruno Lima`, em `03/03/2026` às 10:00 e às 16:30) e um no chamado 4 (autor `Secretaria`). Informe a coluna `data_criacao` nos INSERTs.

## Estrutura de pastas

Só os arquivos novos ou alterados:

```text
src/main/java/com/trilhamvc/chamados/
  model/
    Comentario.java                 (novo)
  repository/
    ComentarioRepository.java       (novo)
  controller/
    ComentarioController.java       (novo)
    ChamadoController.java          (alterado: DELETE)
src/main/resources/
  data.sql                          (alterado)
requisicoes-comentarios.http        (novo)
```

## Roteiro de teste

Com a API recém-iniciada:

```http
GET http://localhost:8080/chamados/2/comentarios
```

Resposta esperada:

```text
200 OK

[{"autor":"Bruno Lima","dataCriacao":"03/03/2026 10:00","id":1,"texto":"Reiniciei o computador, o problema continua."},{"autor":"Bruno Lima","dataCriacao":"03/03/2026 16:30","id":2,"texto":"Vou trocar a memoria amanha."}]
```

```http
POST http://localhost:8080/chamados/3/comentarios
Content-Type: application/json

{ "texto": "Testei outro cabo HDMI, sem sucesso.", "autor": "Sala dos Professores" }
```

Resposta esperada:

```text
201 Created
Location: /chamados/3/comentarios/4

{"autor":"Sala dos Professores","dataCriacao":"24/09/2026 17:30","id":4,"texto":"Testei outro cabo HDMI, sem sucesso."}
```

```http
POST http://localhost:8080/chamados/1/comentarios
Content-Type: application/json

{ "texto": "Voltou a falhar.", "autor": "Secretaria" }
```

Resposta esperada (o chamado 1 está resolvido):

```text
409 Conflict

{"mensagem":"chamado resolvido nao recebe comentarios","momento":"24/09/2026 17:30:36","status":409}
```

```http
DELETE http://localhost:8080/chamados/3
```

Resposta esperada, depois do POST acima:

```text
409 Conflict

{"mensagem":"chamado com comentarios nao pode ser removido","momento":"24/09/2026 17:30:36","status":409}
```

Por fim, `GET /chamados/4/comentarios/1` responde `404`: o comentário 1 existe, mas é do chamado 2.

## Critérios de aceitação

- [ ] As três rotas da tabela funcionam com todos os erros previstos
- [ ] Um `"chamado"` mandado no corpo do POST é ignorado: vale o da URL
- [ ] O JSON de `GET /chamados/{id}` não mudou
- [ ] `DELETE` de chamado com comentários responde `409`, e não `500`
- [ ] O `requisicoes.http` original do módulo, rodado inteiro com a API recém-iniciada, continua com todas as respostas iguais às dos comentários
- [ ] `requisicoes-comentarios.http` cobre as rotas novas e os erros

## Dica

Use o exercício 03 do módulo 13 (playlist com músicas) como mapa: a relação entre `Comentario` e `Chamado` é a mesma entre `Musica` e `Playlist`, com a diferença de que aqui o lado "um" não tem a lista. Antes de escrever o DELETE, rode o `requisicoes.http` original e veja qual requisição apaga um chamado: ela vai continuar funcionando?

## Desafio extra (opcional)

O `GET /chamados/{id}` devolve o chamado sem os comentários, e o cliente precisa de duas requisições para mostrar a tela de um chamado. Uma alternativa seria colocar a lista de comentários no JSON do chamado. Pense nos prós e contras (lembre das listagens de `GET /chamados`) e escreva sua conclusão num comentário no `ComentarioController`.

## Para pensar (traga para a aula)

Você acabou de colocar mais uma regra do ciclo de vida ("chamado resolvido não recebe comentários") num Controller, e uma regra nova no DELETE de outro Controller. Quantos arquivos alguém precisa ler hoje para saber tudo o que pode e não pode acontecer com um chamado resolvido?
