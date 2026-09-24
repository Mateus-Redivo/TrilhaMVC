# Exercício 03 — Regras cruzadas (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | regra entre dois campos, `@AssertTrue`, `@JsonIgnore`, `LocalDate`, `null` em validação |

## Objetivo

Validar uma regra que nenhuma anotação de atributo consegue expressar: "a data de fim não pode ser antes da data de início". A regra depende de **dois** campos ao mesmo tempo. Você vai resolver isso sem nenhum `if` no Controller, e descobrir uma armadilha do Jackson no caminho.

## Antes de começar: `LocalDate`

`LocalDateTime` guarda data e hora. Para um evento, só a data interessa, e para isso existe a `LocalDate` (pacote `java.time`). Três coisas bastam aqui:

```java
LocalDate inicio = LocalDate.of(2026, 11, 9);   // 09/11/2026
inicio.isBefore(outraData);                      // true se inicio vem antes de outraData
inicio.isAfter(outraData);                       // true se inicio vem depois
```

No banco, uma `LocalDate` vira uma coluna `date`. No JSON, com `@JsonFormat(pattern = "dd/MM/yyyy")` no atributo, ela entra e sai como `"09/11/2026"`.

## Requisitos

Crie um projeto novo no Initializr (`Artifact = eventos`, dependências **Spring Web**, **Spring Data JPA**, **Validation** e **H2 Database**; acrescente a `spring-boot-h2console` como nos módulos anteriores). Pacote base `com.trilhamvc.eventos`, banco `jdbc:h2:mem:eventos`.

### Classe Evento (pacote `model`)

Atributos, cada um com a regra entre parênteses:

- `id` (Long), gerado pelo banco, sai no JSON mas não entra
- `nome` (String), obrigatório, no máximo 100 caracteres
- `local` (String), obrigatório
- `dataInicio` (LocalDate), obrigatória, formato `dd/MM/yyyy`
- `dataFim` (LocalDate), obrigatória, formato `dd/MM/yyyy`
- `vagas` (Integer), obrigatório, maior que zero

A regra cruzada: **a data de fim deve ser igual ou posterior à data de início** (evento de um dia só é permitido). Mensagem: `a data de fim deve ser igual ou posterior a data de inicio`.

Ela é escrita como um método `boolean` da própria entidade, anotado com `@AssertTrue(message = "...")`. A Bean Validation chama o método e recusa o objeto se ele devolver `false`.

### Classe EventoRepository (pacote `repository`)

- `JpaRepository<Evento, Long>`, sem métodos próprios.

### Classe EventoController (pacote `controller`)

- `GET /eventos`, `GET /eventos/{id}` (404 se não existir), `POST /eventos` (201 + `Location`) e `PUT /eventos/{id}` (200 ou 404).
- POST e PUT com `@Valid`. **Nenhum** `if` de validação, nem para a regra das datas.

### data.sql

Dois eventos: `Semana de Tecnologia`, local `Auditorio`, de 09/11/2026 a 13/11/2026, 120 vagas; `Oficina de Git`, local `Laboratorio 3`, em 20/11/2026 (um dia só), 25 vagas. Datas no SQL são escritas assim: `DATE '2026-11-09'`.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/eventos/
  EventosApplication.java
  model/
    Evento.java
  repository/
    EventoRepository.java
  controller/
    EventoController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/eventos/1
```

Resposta esperada (repare: nenhum campo além dos seis atributos):

```text
200 OK

{"dataFim":"13/11/2026","dataInicio":"09/11/2026","id":1,"local":"Auditorio","nome":"Semana de Tecnologia","vagas":120}
```

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "Evento ao Contrario", "local": "Quadra", "dataInicio": "10/12/2026", "dataFim": "08/12/2026", "vagas": 50 }
```

Resposta esperada: `400 Bad Request` com o corpo padrão do Spring, e no terminal uma linha com `default message [a data de fim deve ser igual ou posterior a data de inicio]`.

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "Palestra de Carreira", "local": "Auditorio", "dataInicio": "05/12/2026", "dataFim": "05/12/2026", "vagas": 80 }
```

Resposta esperada: `201 Created` com o id 3.

```http
POST http://localhost:8080/eventos
Content-Type: application/json

{ "nome": "Evento Sem Fim", "local": "Quadra", "dataInicio": "10/12/2026", "vagas": 50 }
```

Resposta esperada: `400 Bad Request`, e no terminal **um** erro só, o da data de fim obrigatória (não dois, e nenhum `NullPointerException`).

## Critérios de aceitação

- [ ] Nenhum `if` de validação no Controller
- [ ] Fim antes do início é recusado no POST e no PUT
- [ ] Fim igual ao início é aceito
- [ ] Sem uma das datas, o terminal mostra só o erro de campo obrigatório
- [ ] Nenhuma resposta traz um campo a mais além dos seis atributos
- [ ] `requisicoes.http` cobre as quatro rotas, a regra cruzada e as regras simples

## Dica

Faça primeiro funcionar sem pensar no JSON: escreva o método, rode o `GET /eventos/1` e compare com a resposta esperada. Se aparecer um campo a mais, pergunte-se como o Jackson decide quais campos existem (o módulo 07 respondeu isso). E, dentro do método, pergunte o que acontece quando uma das datas é `null`.

## Para pensar (traga para a aula)

A resposta de erro diz só `400`, e o terminal aponta como campo problemático o nome derivado do seu método (`periodoValido`, se ele se chamar `isPeriodoValido`), um campo que o cliente nunca mandou. Como a API deveria contar ao cliente o que deu errado, e em qual campo? O [módulo 12 — Tratamento de erros](../../modulo-12-tratamento-de-erros/) começa a responder, e o exercício 03 de lá volta a este projeto.
