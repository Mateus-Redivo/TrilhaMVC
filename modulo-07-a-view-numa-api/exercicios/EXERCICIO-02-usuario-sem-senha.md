# Exercício 02 — Usuário sem senha (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | `WRITE_ONLY`, `READ_ONLY`, `@JsonFormat`, `LocalDateTime`, `data.sql` com todas as colunas |

## Objetivo

Construir o cadastro de usuários de um sistema, o caso clássico de "o dado entra, mas nunca sai": a senha. Junto com ela, dois campos que o servidor define sozinho e o cliente só pode ler.

## Requisitos

Gere um projeto no Initializr com `Artifact = usuarios` e as mesmas dependências do exemplo do módulo. Banco: `jdbc:h2:mem:usuarios`.

### Classe Usuario (pacote `model`)

| Atributo | Tipo | Regra |
| --- | --- | --- |
| `id` | `Long` | Gerado pelo banco |
| `nome` | `String` | Obrigatório, até 100 caracteres |
| `email` | `String` | Obrigatório, até 120 caracteres |
| `senha` | `String` | Obrigatória no cadastro; **entra, mas nunca sai** no JSON |
| `dataCriacao` | `LocalDateTime` | Começa com o momento da criação; **sai** no formato `dd/MM/yyyy HH:mm`; o cliente não consegue definir |
| `ativo` | `boolean` | Todo usuário nasce ativo; **sai**, mas o cliente não consegue definir |

Construtor vazio, getters e setters (para o `boolean`, use `isAtivo()`). `dataCriacao` não precisa de setter.

### Interface UsuarioRepository (pacote `repository`)

- Estende `JpaRepository<Usuario, Long>`

### Carga inicial (`data.sql`)

Dois usuários, com **todas** as colunas preenchidas (inclusive `senha`, `data_criacao` e `ativo`): Ana Souza (`ana@escola.com`, ativa) e Bruno Lima (`bruno@escola.com`, inativo).

### Classe UsuarioController (pacote `controller`)

| Verbo | Caminho | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET` | `/usuarios` | `200` com a lista | |
| `GET` | `/usuarios/{id}` | `200` com o usuário | `404` |
| `POST` | `/usuarios` | `201` com o usuário e `Location` | `400` (veja abaixo) |

O `POST` recusa com `400`, com mensagem sem acento:

- nome vazio ou ausente
- e-mail vazio, ausente ou sem `@`
- senha ausente ou com menos de 6 caracteres

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/usuarios/
  UsuariosApplication.java
  model/
    Usuario.java
  repository/
    UsuarioRepository.java
  controller/
    UsuarioController.java
src/main/resources/
  application.properties
  data.sql
requisicoes.http
```

## Roteiro de teste

```http
POST http://localhost:8080/usuarios
Content-Type: application/json

{
  "nome": "Carla Dias",
  "email": "carla@escola.com",
  "senha": "segredo123",
  "ativo": false,
  "dataCriacao": "01/01/2020 10:00"
}
```

Resposta esperada (a data é a do momento do cadastro):

```text
201 Created
Location: /usuarios/3

{"ativo": true, "dataCriacao": "22/09/2026 18:35", "email": "carla@escola.com", "id": 3, "nome": "Carla Dias"}
```

Sem `senha` na resposta, `ativo` continua `true` e a data não é a de 2020.

```http
POST http://localhost:8080/usuarios
Content-Type: application/json

{
  "nome": "Diego Rocha",
  "email": "diego@escola.com",
  "senha": "123"
}
```

Resposta esperada:

```text
400 Bad Request

Erro: a senha deve ter pelo menos 6 caracteres
```

## Critérios de aceitação

- [ ] Nenhuma resposta da API, em nenhuma rota, contém a senha
- [ ] A senha enviada no `POST` foi gravada (confira no console do H2)
- [ ] `ativo` e `dataCriacao` enviados pelo cliente são ignorados
- [ ] `GET /usuarios` mostra a data dos usuários do `data.sql` formatada, e não `null`
- [ ] Os três casos de `400` funcionam, com mensagens sem acento
- [ ] `requisicoes.http` entregue com as rotas e todos os erros

## Dica

Para cada atributo, responda duas perguntas antes de escolher a anotação: "o cliente pode mandar?" e "o cliente pode ver?". Duas respostas, quatro combinações, e o módulo mostrou uma anotação para cada uma delas.

## Para pensar (traga para a aula)

Abra o console do H2 e rode `SELECT * FROM USUARIO`. A senha está lá, legível. Quem tiver acesso ao banco (ou a um backup dele) lê a senha de todo mundo. Esconder do JSON resolve o problema da senha? Como sistemas de verdade guardam senhas?
