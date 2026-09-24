# Exercício 03 — Duas visões (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | serialização, `@JsonIgnore`, o limite da entidade como View, registro de decisão |

## Objetivo

Sentir na prática o limite do fim do módulo: uma entidade só consegue ter uma View. Você vai tentar atender duas telas diferentes com a mesma classe, vai encontrar o conflito e vai registrar, com suas palavras, o que tentou e o que decidiu. Este exercício vale tanto pela reflexão quanto pelo código.

## A situação

Uma escola tem um catálogo de cursos. O aplicativo tem duas telas:

- **A lista de cursos**, que mostra dezenas de cursos de uma vez. Ela só precisa de `id`, `nome` e `cargaHoraria`. Mandar a descrição inteira de cada curso deixa a lista lenta no celular.
- **A página do curso**, que mostra tudo: `id`, `nome`, `cargaHoraria`, `professor`, `descricao` e `vagas`.

## Requisitos

Gere um projeto no Initializr com `Artifact = cursos` e as mesmas dependências do exemplo do módulo. Banco: `jdbc:h2:mem:cursos`.

### Classe Curso (pacote `model`)

- Entidade com `id` (Long, gerado pelo banco), `nome` (String, obrigatório, até 100 caracteres), `cargaHoraria` (Integer), `professor` (String), `descricao` (String, até 500 caracteres) e `vagas` (Integer)
- Construtor vazio, getters e setters

### Carga inicial (`data.sql`)

Três cursos, com todas as colunas preenchidas e descrições de pelo menos duas frases.

### As rotas

| Verbo | Caminho | Resposta |
| --- | --- | --- |
| `GET` | `/cursos` | `200` com a lista **resumida**: só `cargaHoraria`, `id` e `nome` de cada curso |
| `GET` | `/cursos/{id}` | `200` com o curso **completo**, ou `404` |

### Parte 1 — Só com anotações

Tente atender as duas rotas usando apenas a entidade `Curso` e as anotações do módulo. Anote o que acontece com cada tentativa.

### Parte 2 — Faça funcionar

Encontre um jeito de as duas rotas responderem como pedido, usando só Java e o que você já viu na trilha (nenhuma biblioteca nova). A rota de detalhe continua devolvendo a entidade.

### Parte 3 — O registro da decisão

Crie um arquivo `DECISAO.md` na raiz do projeto, curto (meia página basta), com:

1. O que você tentou na Parte 1 e por que não deu certo.
2. A solução da Parte 2 e o que ela custou (código a mais, duplicação, riscos).
3. O que aconteceria com a sua solução se aparecesse uma terceira tela, com outra combinação de campos.

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/cursos/
  CursosApplication.java
  model/
    Curso.java
  repository/
    CursoRepository.java
  controller/
    CursoController.java
  (outras classes que a sua solução pedir)
src/main/resources/
  application.properties
  data.sql
DECISAO.md
requisicoes.http
```

## Roteiro de teste

```http
GET http://localhost:8080/cursos
```

Resposta esperada (os nomes e números são os do seu `data.sql`):

```text
200 OK

[{"cargaHoraria": 40, "id": 1, "nome": "Java para iniciantes"}, ...]
```

```http
GET http://localhost:8080/cursos/1
```

Resposta esperada:

```text
200 OK

{"cargaHoraria": 40, "descricao": "...", "id": 1, "nome": "Java para iniciantes", "professor": "...", "vagas": 30}
```

## Critérios de aceitação

- [ ] `GET /cursos` devolve só três campos por curso
- [ ] `GET /cursos/{id}` devolve os seis campos, e `404` para id inexistente
- [ ] `DECISAO.md` responde os três itens da Parte 3
- [ ] `requisicoes.http` entregue com as duas rotas e o caso de `404`

## Dica

Na Parte 1, faça a tentativa mais óbvia (`@JsonIgnore` na `descricao`) e rode a rota de detalhe. Na Parte 2, lembre que o método do Controller pode devolver qualquer objeto, não só entidades: o Jackson serializa qualquer classe com getters.

## Para pensar (traga para a aula)

A sua solução da Parte 2 criou algo que não é Model, não é Controller e só existe por causa da resposta. Em qual das três partes do MVC ele se encaixa? Na trilha de arquitetura em camadas, esse "algo" ganha nome e lugar próprio.
