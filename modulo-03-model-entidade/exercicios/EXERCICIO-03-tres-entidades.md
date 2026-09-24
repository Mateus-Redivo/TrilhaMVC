# Exercício 03 — Três entidades (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 1h30 | modelagem de entidades, tipos empacotadores, `@Column`, restrições no banco |

## Objetivo

Modelar sozinho as entidades de um acervo de biblioteca a partir de uma descrição em português, como acontece na vida real: ninguém entrega a lista de anotações pronta. Você decide tipos, tamanhos e regras, justifica cada decisão e prova as regras no console do H2.

As três entidades ficam **soltas**, sem ligação entre si. Ligar livro a autor é assunto de outro módulo, e a parte 3 mostra por quê.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = acervo` e as mesmas dependências do exemplo do módulo. Banco H2 em memória chamado `acervo`, console ligado e SQL no log. Sem Controller e sem Repository.

### Parte 1: modele a partir do que o bibliotecário disse

> "Todo livro tem título, que pode ser comprido, mas nunca passa de 150 letras, e tem um ISBN de 13 dígitos que nunca se repete. O ano de publicação e o número de páginas às vezes a gente não sabe, principalmente em doação antiga.
> Todo autor tem nome. Nacionalidade e ano de nascimento, nem sempre.
> Cada editora tem um nome, e não existem duas editoras com o mesmo nome. A cidade da editora às vezes está faltando."

Crie as classes `Livro`, `Autor` e `Editora` no pacote `model`, cada uma com `id` gerado pelo banco, construtor vazio, getters e setters.

Entregue também uma tabela de decisões (em `DECISOES.md`), com uma linha por atributo:

| Entidade | Atributo | Tipo Java | Obrigatório? | Único? | Tamanho | Por quê |
| --- | --- | --- | --- | --- | --- | --- |
| Livro | isbn | ... | ... | ... | ... | ... |

### Parte 2: prove as regras no console

Num `consultas.sql`, escreva e rode no console:

- 3 `INSERT` válidos em cada tabela (inclua pelo menos um livro sem ano e um autor sem nacionalidade)
- 1 `INSERT` que viola cada regra de obrigatoriedade, de unicidade e de tamanho que você criou
- 1 `SELECT` de cada tabela no final

Anote em comentário, abaixo de cada comando, o resultado que o console mostrou.

### Parte 3: e o autor do livro?

O bibliotecário quer saber quem escreveu cada livro. Duas colegas propuseram soluções, usando só o que você sabe até agora:

- **Proposta A:** acrescentar `String nomeAutor` no `Livro`.
- **Proposta B:** acrescentar `Long autorId` no `Livro`, guardando o id da tabela `autor`.

Responda no `DECISOES.md`:

**a)** Com a proposta A, o que acontece se alguém digitar "Machado de Asis" (com um "s" só) em um dos livros? E se o autor mudar de nome artístico?

**b)** Com a proposta B, o que impede alguém de gravar `autorId = 99` quando não existe o autor 99? E o que acontece com os livros se o autor 1 for apagado?

## Estrutura de pastas

```text
src/main/java/com/trilhamvc/acervo/
  AcervoApplication.java
  model/
    Livro.java
    Autor.java
    Editora.java
src/main/resources/
  application.properties
consultas.sql
DECISOES.md
```

## Roteiro de teste

Ao subir a API, o log deve mostrar três linhas `Hibernate: create table`, uma para `autor`, uma para `editora` e uma para `livro`. No console:

```sql
INSERT INTO EDITORA (NOME, CIDADE) VALUES ('Companhia das Letras', 'Sao Paulo');
INSERT INTO EDITORA (NOME) VALUES ('Companhia das Letras');
```

Resultado esperado:

```text
1: funciona
2: erro "Unique index or primary key violation" (ou "Violação de índice único ou de chave primária")
```

## Critérios de aceitação

- [ ] As três tabelas aparecem no log e no console
- [ ] Todas as regras ditas pelo bibliotecário estão no banco (cada uma provada por um `INSERT` que falha)
- [ ] Nenhum atributo opcional usa tipo primitivo (`int`, `double`)
- [ ] `DECISOES.md` com a tabela completa e as respostas (a) e (b)
- [ ] `consultas.sql` com os resultados anotados

## Dica

O ISBN tem 13 dígitos, mas é um número de verdade? Pergunte-se: você faria conta com ele? Pode começar com zero? Isso decide o tipo.

## Para pensar (traga para a aula)

Nenhuma das duas propostas da parte 3 deixa o banco garantir que o livro aponta para um autor que existe. O [módulo 13 — Relacionamentos entre entidades](../../modulo-13-relacionamentos/) mostra como o JPA liga duas entidades e o que o banco passa a garantir.
