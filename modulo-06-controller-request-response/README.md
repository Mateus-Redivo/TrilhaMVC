# Módulo 06 — Controller: request e response

No módulo 05 o Controller aprendeu a escolher o método certo para cada rota. Mas olhe para as respostas dele: o `POST` que cria um produto devolve `200 OK`, o mesmo status de uma simples busca. Quem chamou a API não tem como saber, só pelo status, se algo foi criado. Uma resposta HTTP carrega muito mais do que o corpo, e o Controller precisa aprender a usar tudo isso.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Descrever as partes de uma requisição e de uma resposta HTTP
- [ ] Receber JSON com `@RequestBody` e prever o que acontece quando ele não bate com a classe
- [ ] Devolver respostas com `ResponseEntity`, escolhendo entre 200, 201, 204, 400 e 404
- [ ] Explicar o papel dos cabeçalhos `Content-Type` e `Location`

## Pré-requisitos

[Módulo 05](../modulo-05-controller-rotas/) concluído: você sabe como o Spring liga verbo + caminho a um método e usa `@PathVariable`.

## Conceito

### O que tem numa requisição e numa resposta

Uma mensagem HTTP é como uma carta. O envelope diz para onde ela vai e o que tem dentro; a folha dentro do envelope é o conteúdo. Toda requisição e toda resposta têm as mesmas três partes:

```text
POST /produtos HTTP/1.1                   <- linha inicial: verbo, caminho, versão
Host: localhost:8080                      <- cabeçalhos: informações sobre a mensagem
Content-Type: application/json
                                          <- linha em branco: separa cabeçalhos e corpo
{"nome": "Webcam", "preco": 200.0}        <- corpo: os dados
```

```text
HTTP/1.1 201 Created                      <- linha inicial: versão, status
Location: /produtos/4                     <- cabeçalhos
Content-Type: application/json

{"id": 4, "nome": "Webcam", "preco": 200.0, "precoPix": 180.0}
```

Dois cabeçalhos importam muito numa API:

- **`Content-Type`** diz em que formato está o corpo. Na requisição, `application/json` avisa ao Spring que o corpo é JSON; sem ele, o Spring não sabe ler e recusa com `415 Unsupported Media Type`. Na resposta, é o Spring quem preenche: `application/json` para objetos, `text/plain` para textos.
- **`Location`** diz onde encontrar o recurso que acabou de ser criado. É a resposta para a pergunta "criei; e agora, como eu acho ele de novo?".

### `@RequestBody`: JSON vira objeto

Quando o cliente manda um produto no corpo, o método recebe um `Produto` pronto. Quem faz a conversão é o Jackson, a biblioteca de JSON que vem com o Spring. Ele funciona como alguém preenchendo um formulário em branco:

1. Cria um `Produto` vazio com o construtor sem parâmetros (por isso ele é obrigatório).
2. Para cada campo do JSON, procura o setter de mesmo nome: `"preco"` → `setPreco(...)`.
3. Entrega o objeto preenchido ao seu método.

```java
@PostMapping
public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
```

Campo do JSON que não tem setter é ignorado. Setter que não recebeu nada do JSON simplesmente não é chamado, e o atributo fica com o valor inicial (`null`, no caso do `Double preco`). É por isso que o `if (produto.getPreco() == null ...)` funciona.

### `ResponseEntity`: corpo, status e cabeçalhos

Se o método devolve um `Produto` direto, o Spring sempre responde `200`. Para escolher o status, o método devolve um `ResponseEntity`, que é como a embalagem de uma entrega: o produto vai dentro, e a etiqueta por fora diz o status e os cabeçalhos. O `<>` diz o tipo do corpo: `ResponseEntity<Produto>` tem um produto dentro; `ResponseEntity<Void>` nunca tem corpo; `ResponseEntity<?>` pode ter qualquer coisa (no `cadastrar`, é um texto no erro e um `Produto` no sucesso).

Você quase nunca cria um `ResponseEntity` com `new`. Use os atalhos:

| Atalho | Status | Quando usar |
| --- | --- | --- |
| `ResponseEntity.ok(corpo)` | `200 OK` | Deu certo e há dados para devolver |
| `ResponseEntity.created(uri).body(corpo)` | `201 Created` | Um recurso novo foi criado; `uri` vira o cabeçalho `Location` |
| `ResponseEntity.noContent().build()` | `204 No Content` | Deu certo e não há nada para devolver (depois de apagar, por exemplo) |
| `ResponseEntity.badRequest().body(mensagem)` | `400 Bad Request` | O cliente mandou dados inválidos |
| `ResponseEntity.notFound().build()` | `404 Not Found` | O recurso pedido não existe |
| `ResponseEntity.status(HttpStatus.CONFLICT).body(...)` | qualquer um | Para os status que não têm atalho (o 409 aparece no módulo 12) |

Os atalhos sem corpo terminam em `.build()`: é ele que fecha a embalagem.

No `POST`, o endereço do `Location` é montado com `URI.create("/produtos/" + salvo.getId())`. `URI` é a classe do Java que representa um endereço; o `create` transforma o texto nela. O id só existe depois do `save`, então o endereço é montado com o objeto **salvo**.

### Tabela de decisão de status

Qual status devolver? A pergunta tem sempre a mesma ordem, e o diagrama mostra o caminho que o Controller percorre até a resposta:

```mermaid
flowchart LR
    A["Requisição chegou ao método"] --> B{"Os dados enviados<br>são válidos?"}
    B -->|"não"| C["400 Bad Request"]
    B -->|"sim"| D{"O recurso<br>existe?"}
    D -->|"não"| E["404 Not Found"]
    D -->|"sim"| F{"O que a operação fez?"}
    F -->|"criou"| G["201 Created + Location"]
    F -->|"apagou"| H["204 No Content"]
    F -->|"buscou ou alterou"| I["200 OK + dados"]
```

Repare que os erros do cliente (400, 404) são decididos antes da operação acontecer. Três outros status aparecem sem você escrever nada: o `405` (verbo não aceito no caminho, visto no módulo 05), o `415` (corpo num formato que o método não lê) e o `500` (uma exceção que ninguém tratou, ou seja, erro da API).

**Regra de ouro: o status precisa dizer a verdade sozinho. Um cliente que só leia o número da resposta tem que saber o que aconteceu.**

### Quando o JSON não bate com a classe

O Jackson é tolerante em alguns casos e rígido em outros. Vale conhecer cada um, porque todos aparecem na prática:

| O cliente mandou | Resultado | Por quê |
| --- | --- | --- |
| Um campo que o `Produto` não tem (`"cor": "azul"`) | Ignorado, segue normal | Não há `setCor`, e o Jackson, do jeito que o Spring Boot o configura, não reclama |
| Um campo a menos (sem `"preco"`) | O atributo fica `null` | O setter não é chamado; quem decide se isso é erro é o seu `if` |
| Um texto onde vai número (`"preco": "abc"`) | `400`, seu método nem roda | `"abc"` não vira `Double` |
| JSON quebrado (falta uma chave, uma vírgula) | `400`, seu método nem roda | O texto nem é JSON válido |
| Nenhum corpo | `400`, seu método nem roda | O `@RequestBody` é obrigatório |
| Corpo sem o cabeçalho `Content-Type` | `415`, seu método nem roda | Sem saber o formato, o Spring não tenta ler |

Nos casos em que "seu método nem roda", o Spring responde com um JSON de erro padrão, parecido com este: `{"timestamp": "...", "status": 400, "error": "Bad Request", "path": "/produtos"}`. O detalhe do problema só aparece no terminal.

> **Cheiro de código.** O `POST` responde erro em texto puro (`Erro: o nome e obrigatorio`), mas os erros que o Spring gera saem num JSON com outro formato. Um cliente precisa tratar dois formatos diferentes de erro. O [módulo 12 — Tratamento de erros](../modulo-12-tratamento-de-erros/) unifica tudo num formato só.

## Exemplo guiado

- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java) e [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): iguais aos do módulo 05.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): cada método escolhe o seu status; o `POST` devolve 201 com `Location` e o `DELETE` agora apaga de verdade, com 204.
- [data.sql](exemplo/src/main/resources/data.sql): os três produtos de sempre.
- [requisicoes.http](exemplo/requisicoes.http): um caso de sucesso e os erros de cada rota, incluindo os de JSON que não bate.

Para o exemplo ficar enxuto, saíram as rotas de quantidade e de parcelas e os `PUT` e `PATCH` provisórios. O `PUT` e o `PATCH` voltam, de verdade, no [módulo 09 — Update e Delete](../modulo-09-update-e-delete/).

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Leia o comentário do topo do `ProdutoController`: ele lista, para cada rota, os status possíveis. Compare com a tabela de decisão acima.
2. Leia o `cadastrar` de cima para baixo: primeiro as recusas (400), por último a criação (201). Veja que o `Location` é montado com o id do objeto **salvo** (o `setId(null)` antes do `save`, herdado do módulo 04, garante que o cadastro sempre cria um produto novo).
3. Rode o primeiro `POST` do `requisicoes.http` e olhe a resposta inteira, não só o corpo: status `201 Created` e o cabeçalho `Location: /produtos/4`.
4. Rode a requisição seguinte, que segue o `Location`. Esse é o uso real do cabeçalho: o cliente descobre sozinho onde está o que ele criou.
5. Rode os dois `DELETE /produtos/3` em sequência: 204 na primeira vez, 404 na segunda.
6. Rode os casos de JSON que não bate e compare cada resposta com a tabela "Quando o JSON não bate com a classe".

> **Cheiro de código.** Os `if` de validação continuam no `cadastrar`. Se amanhã existir uma rota de alteração, eles vão ser copiados para lá. O [módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/) tira a validação do Controller.

Experimente: pegue o primeiro `POST` (o da Webcam) e faça três alterações, uma de cada vez: (1) apague a linha `Content-Type`; (2) troque `200.0` por `"abc"`; (3) acrescente `"cor": "azul"`. Antes de cada envio, preveja o status. Depois, leia o terminal e descubra o motivo antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-escolhendo-status.md](exercicios/EXERCICIO-01-escolhendo-status.md) (fixação): decidir o status de doze situações.
2. [EXERCICIO-02-respostas-certas.md](exercicios/EXERCICIO-02-respostas-certas.md) (aplicação): corrigir uma API que responde 200 para tudo.
3. [EXERCICIO-03-cadastro-com-201.md](exercicios/EXERCICIO-03-cadastro-com-201.md) (desafio): `POST` com 201 e `Location`, e um cliente que usa o `Location` para buscar.

## Auto-avaliação

- [ ] Sei apontar a linha inicial, os cabeçalhos e o corpo de uma requisição e de uma resposta
- [ ] Sei explicar como o Jackson transforma o JSON do corpo num objeto
- [ ] Escolho entre 200, 201, 204, 400 e 404 sem consultar a tabela
- [ ] Sei para que serve o `Location` e fiz uma requisição seguindo ele
- [ ] Sei prever o que acontece com campo a mais, campo a menos, tipo errado e falta de `Content-Type`

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| `415` e no terminal: `Content-Type 'application/octet-stream' is not supported` | A requisição foi sem `Content-Type: application/json`. Sem saber o formato, o Spring não lê o corpo |
| `400` e no terminal: `JSON parse error: Cannot deserialize value of type java.lang.Double from String "abc"` | Um campo veio com um valor que não cabe no tipo do atributo |
| `400` e no terminal: `Required request body is missing` | A requisição foi sem corpo. No `requisicoes.http`, confira se existe a linha em branco entre os cabeçalhos e o corpo |
| O campo foi enviado, mas chega `null` no método | O nome no JSON não bate com o setter (`"Preco"`, `"price"`). Campo desconhecido é ignorado sem aviso |
| `200` com corpo vazio numa busca que não achou nada | O método devolveu `null` em vez de `ResponseEntity.notFound().build()`. Para o Spring, `null` é um corpo vazio, e o status continua 200 |
| Erro de compilação: `incompatible types: ...HeadersBuilder... cannot be converted to ...ResponseEntity...` | Faltou o `.build()` no fim de `notFound()` ou `noContent()` |

---

Anterior: [Módulo 05](../modulo-05-controller-rotas/) | Próximo: [Módulo 07 — A "View" numa API](../modulo-07-a-view-numa-api/)
