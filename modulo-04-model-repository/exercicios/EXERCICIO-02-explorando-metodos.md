# Exercício 02 — Explorando métodos (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | `findAll`, `findById`, `save`, `count`, `existsById`, `deleteById`, `data.sql`, SQL no log |

## Objetivo

Usar os seis métodos prontos do `JpaRepository` numa API pequena e **ler o SQL** que cada um gera. Ao final, você sabe o que cada método faz, o que devolve e o que ele custa para o banco.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = agenda` e as mesmas dependências do exemplo do módulo. Banco H2 em memória chamado `agenda`, console ligado, SQL no log e `data.sql` habilitado.

### Classe Contato (pacote `model`)

- Entidade com `id` (gerado pelo banco), `nome` (obrigatório, até 100), `telefone` (opcional, até 20) e `email` (opcional, até 150)
- Construtor vazio, getters e setters

### Interface ContatoRepository (pacote `repository`)

- Estende `JpaRepository`, sem nenhum método declarado

### data.sql

- Três contatos: `Ana Souza`, `Bruno Lima` e `Carla Dias`, com telefone e e-mail inventados por você
- Sem informar o `id`

### Classe ContatoController (pacote `controller`)

Prefixo `/contatos`. Cada método pronto aparece em pelo menos uma rota:

| Rota | Método do Repository | Resposta |
| --- | --- | --- |
| `GET /contatos` | `findAll` | a lista |
| `GET /contatos/quantidade` | `count` | o número |
| `GET /contatos/{id}` | `findById` | o contato, ou `404` |
| `POST /contatos` | `save` | o contato salvo; `400` com `Erro: o nome e obrigatorio` se faltar o nome |
| `DELETE /contatos/{id}` | `existsById` e `deleteById` | o texto `Contato N removido`, ou `404` se não existir |

Para a rota de `DELETE`, use `@DeleteMapping("/{id}")`: funciona como o `@GetMapping`, só que para o verbo DELETE. O [módulo 05 — Controller: rotas e verbos HTTP](../../modulo-05-controller-rotas/) apresenta todos os verbos com calma.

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
requisicoes.http
```

## Roteiro de teste

Com a API recém-iniciada:

```http
POST http://localhost:8080/contatos
Content-Type: application/json

{ "nome": "Davi Rocha", "telefone": "(11) 90000-0004" }
```

Resposta esperada:

```text
200 OK

{"email":null,"id":4,"nome":"Davi Rocha","telefone":"(11) 90000-0004"}
```

```http
DELETE http://localhost:8080/contatos/2
```

Resposta esperada:

```text
200 OK

Contato 2 removido
```

Mandando o mesmo `DELETE` de novo, a resposta deve ser `404 Not Found`. E `GET /contatos/quantidade` deve responder `3` (eram 3, entrou 1, saiu 1).

## Parte 2: o SQL de cada método

Rode cada rota e copie do log as linhas `Hibernate: ...` que ela produziu.

| Rota | Linhas `Hibernate:` no log | Quantos comandos SQL? |
| --- | --- | --- |
| `GET /contatos` | | |
| `GET /contatos/quantidade` | | |
| `GET /contatos/1` | | |
| `POST /contatos` | | |
| `DELETE /contatos/3` | | |

## Perguntas

**a)** O JSON que você mandou no `POST` não tinha `id`. O que o `save` devolveu tinha. De onde ele veio?

**b)** A rota de `DELETE` gerou mais de um comando SQL. Quais, e por que você acha que o `deleteById` precisa do primeiro?

**c)** Tire o `existsById` do `DELETE` e mande `DELETE /contatos/99`. O que a API responde? Por que isso é um problema para quem usa a API?

## Critérios de aceitação

- [ ] Os seis métodos (`findAll`, `findById`, `save`, `count`, `existsById`, `deleteById`) usados
- [ ] As respostas do roteiro batem, inclusive o `404` no segundo `DELETE`
- [ ] Tabela da Parte 2 preenchida com o SQL real do seu log
- [ ] Perguntas (a), (b) e (c) respondidas
- [ ] `requisicoes.http` entregue com todas as rotas e os casos de erro, em ordem para rodar de cima para baixo

## Dica

Para ler o log sem se perder, limpe o terminal (ou role até o fim) antes de cada requisição. Assim, as linhas `Hibernate:` que aparecem são só as daquela rota.
