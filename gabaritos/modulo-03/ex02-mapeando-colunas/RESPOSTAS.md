# Respostas — Exercício 02 do módulo 03

O projeto desta pasta é a solução da parte de código, e o [consultas.sql](consultas.sql) traz os comandos do roteiro com o resultado de cada um. Aqui ficam só as respostas das perguntas.

**a)**

| Trecho do `create table` | De onde veio |
| --- | --- |
| `alunos` | `@Table(name = "alunos")` na classe |
| `nome_completo varchar(120) not null` | `@Column(name = "nome_completo", nullable = false, length = 120)` |
| `ano_ingresso integer not null` | o nome veio do padrão (`anoIngresso` → `ano_ingresso`); o `integer` veio do tipo `Integer`; o `not null` veio do `@Column(nullable = false)` |
| `email varchar(150) unique` | `@Column(unique = true, length = 150)`; sem `nullable = false`, a coluna aceita vazio |

**b)** Para o banco, `NULL` quer dizer "valor desconhecido", e dois valores desconhecidos não são considerados iguais. Por isso a regra de unicidade só compara e-mails que foram informados: dois alunos sem e-mail convivem sem problema, mas dois com `ana@escola.com` não.

**c)** Do padrão de nomes do Spring: quando não há `name`, o nome da coluna é o nome do atributo com `_` antes de cada letra maiúscula, tudo em minúsculas. `anoIngresso` vira `ano_ingresso`. Escrever `@Column(name = "ano_ingresso")` só repetiria o padrão.
