# Persistência com JPA e Hibernate

Material de consulta sobre as peças que fazem um objeto Java virar linha de uma tabela. Ele complementa os módulos [03 — Model: a entidade](../modulo-03-model-entidade/), [04 — Model: Repository e Spring Data](../modulo-04-model-repository/), [10 — Consultas derivadas](../modulo-10-consultas-derivadas/) e [13 — Relacionamentos](../modulo-13-relacionamentos/). Não é preciso ler antes dos módulos: volte aqui quando um nome confundir.

## As peças, de baixo para cima

Quando o Controller chama `repository.save(produto)`, a chamada atravessa várias camadas até virar um `INSERT` no banco. O diagrama mostra o caminho, da peça que você escreve até o banco:

```mermaid
flowchart TD
    subgraph L1 [" "]
        direction LR
        A["Seu código<br>ProdutoController"] --> B["Spring Data JPA<br>a implementação do ProdutoRepository"] --> C["JPA<br>as regras: @Entity, @Id, EntityManager"]
    end
    subgraph L2 [" "]
        direction LR
        D["Hibernate<br>quem segue as regras e escreve o SQL"] --> E["JDBC<br>o jeito padrão do Java mandar SQL a um banco"] --> F["Driver do H2<br>o tradutor específico de cada banco"]
    end
    subgraph L3 [" "]
        direction LR
        G[("Banco H2")]
    end
    L1 --> L2 --> L3
```

Cada peça só conhece a de baixo. Você escreve as duas de cima (a entidade e a interface do Repository); o resto vem pronto nas dependências.

| Peça | O que é | Onde aparece no projeto |
| --- | --- | --- |
| **JDBC** | A API do próprio Java para falar com bancos: abrir conexão, mandar SQL em texto, ler o resultado linha a linha. Tudo o que está acima é construído sobre ele | não aparece: fica escondido |
| **Driver** | A biblioteca que traduz as chamadas JDBC para a "língua" de um banco específico. Cada banco tem o seu | `com.h2database:h2` no `pom.xml` (o H2 traz o banco e o driver juntos) |
| **JPA** (Jakarta Persistence) | Uma **especificação**: um documento com regras e um conjunto de anotações e interfaces. Sozinha, não executa nada | `import jakarta.persistence...` |
| **Hibernate** | A biblioteca que **implementa** a JPA. É ela que lê suas anotações, cria as tabelas e escreve o SQL | as linhas `Hibernate: ...` no log |
| **Spring Data JPA** | Uma camada do Spring em cima da JPA. Gera a implementação dos repositories a partir de uma interface e monta consultas pelo nome do método | `extends JpaRepository`, `spring-boot-starter-data-jpa` |
| **H2** | Um banco de dados pequeno, escrito em Java, que roda dentro da própria API | `jdbc:h2:mem:loja` no `application.properties` |

Uma analogia para a dupla que mais confunde: a JPA é a norma da tomada (o formato dos pinos, a voltagem), e o Hibernate é o fabricante que produz a tomada seguindo a norma. Existem outros fabricantes (EclipseLink, por exemplo), mas o seu código fala com a norma. Por isso os imports são `jakarta.persistence`, e não `org.hibernate`.

O nome técnico para essa ideia de ligar objetos a tabelas é **ORM** (*Object-Relational Mapping*, mapeamento objeto-relacional). O Hibernate é um ORM.

## Como a tabela nasce

Ninguém escreve `CREATE TABLE` nesta trilha. Ao subir a API, acontece isto:

```mermaid
sequenceDiagram
    participant SB as Spring Boot
    participant H as Hibernate
    participant DB as Banco H2
    SB->>H: inicia com as configurações do application.properties
    H->>H: procura classes com @Entity no pacote da aplicação
    H->>DB: drop table if exists produto cascade
    H->>DB: create table produto (...)
    SB->>DB: roda o data.sql, se existir
    SB->>SB: sobe o Tomcat e passa a aceitar requisições
```

Três detalhes desse caminho:

- **Só entram as classes do pacote da aplicação.** O Spring procura entidades a partir do pacote da classe com `@SpringBootApplication` (`com.trilhamvc.loja`) para baixo. Uma entidade fora dele não vira tabela.
- **Quem decide apagar e criar é o `ddl-auto`.** Veja a seção seguinte.
- **O `data.sql` precisa esperar as tabelas.** Por padrão, o Spring rodaria o `data.sql` antes de o Hibernate criar as tabelas, e os `INSERT` falhariam. A linha `spring.jpa.defer-datasource-initialization=true` (módulo 04) inverte a ordem.

## O `ddl-auto`: o que fazer com as tabelas ao subir

DDL (*Data Definition Language*) é a parte do SQL que cria e altera a estrutura do banco: `CREATE TABLE`, `ALTER TABLE`, `DROP TABLE`. A propriedade `spring.jpa.hibernate.ddl-auto` diz ao Hibernate o quanto ele pode mexer nessa estrutura:

| Valor | O que o Hibernate faz ao subir a API | Os dados sobrevivem? | Quando usar |
| --- | --- | --- | --- |
| `create-drop` | Apaga e cria as tabelas; apaga de novo ao desligar | Não | Testes e bancos em memória. **É o padrão quando o banco é embutido (H2)** |
| `create` | Apaga e cria as tabelas | Não | Recomeçar do zero a cada execução |
| `update` | Cria tabelas e colunas que faltam; nunca apaga nada | Sim | Protótipos. Não remove colunas antigas nem corrige tipos, então o banco vai acumulando sobras |
| `validate` | Não mexe em nada: só confere se as tabelas batem com as entidades. Se não baterem, a API não sobe | Sim | Produção, com as tabelas criadas por scripts de migração |
| `none` | Nada | Sim | Produção, quando outra ferramenta cuida do banco |

Com um banco que não é embutido (PostgreSQL, MySQL), o padrão do Spring Boot é `none`: ele só apaga tabelas sozinho quando o banco é descartável.

Nesta trilha a linha não aparece no `application.properties`, porque o padrão `create-drop` é exatamente o que se quer. Se quiser escrevê-la para deixar explícito:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

Por isso o log de toda inicialização começa com `Hibernate: drop table if exists produto cascade` e só depois mostra o `create table`. Faça o teste no exemplo do módulo 04: com `spring.jpa.hibernate.ddl-auto=none`, nenhum `create table` aparece no log, e a API nem sobe. O `data.sql` tenta inserir numa tabela que não existe: `Table "PRODUTO" not found (this database is empty)`.

## Nomes: o padrão e como mudar

O Hibernate converte os nomes do Java para o estilo comum em bancos: minúsculas, com `_` separando as palavras.

| No Java | No banco (padrão) | Para mudar |
| --- | --- | --- |
| Classe `Produto` | Tabela `produto` | `@Table(name = "produtos")` na classe |
| Classe `ItemPedido` | Tabela `item_pedido` | `@Table(name = "itens")` |
| Atributo `nome` | Coluna `nome` | `@Column(name = "nome_produto")` |
| Atributo `dataCadastro` | Coluna `data_cadastro` | `@Column(name = "criado_em")` |
| Atributo `categoria` (`@ManyToOne`) | Coluna `categoria_id` | `@JoinColumn(name = "id_categoria")` |

**Regra de ouro: `@Entity` cria a tabela; `@Table`, `@Column` e `@JoinColumn` só ajustam nomes e detalhes.**

Esses nomes valem só para o banco. No `data.sql` e no console do H2 você usa `data_cadastro`; no Java e no JSON continua `dataCadastro`.

## O `@Column` por inteiro

O módulo 03 usa quatro atributos do `@Column`: `name`, `nullable`, `length` e `unique`. Ele tem outros, menos comuns, que resolvem casos específicos. Esta é a lista completa, com o efeito de cada um no SQL gerado (conferido no log do Hibernate):

| Atributo | Padrão | O que faz | Exemplo | SQL gerado |
| --- | --- | --- | --- | --- |
| `name` | nome do atributo em `snake_case` | Nome da coluna | `@Column(name = "codigo_barras")` | `codigo_barras ...` |
| `nullable` | `true` | `false` torna a coluna obrigatória | `@Column(nullable = false)` | `nome varchar(100) not null` |
| `length` | `255` | Tamanho máximo de um texto | `@Column(length = 13)` | `varchar(13)` |
| `unique` | `false` | Proíbe dois registros com o mesmo valor | `@Column(unique = true)` | `codigo_barras varchar(13) unique` |
| `precision` e `scale` | dependem do banco | Total de dígitos e quantos ficam depois da vírgula. Só servem para `BigDecimal` | `@Column(precision = 10, scale = 2)` | `preco_exato numeric(10,2)` |
| `insertable` | `true` | `false` deixa a coluna fora de todo `INSERT` | `@Column(insertable = false)` | a coluna some do `insert into ...` |
| `updatable` | `true` | `false` deixa a coluna fora de todo `UPDATE`: o valor gravado na criação nunca muda | `@Column(updatable = false)` | a coluna some do `update ... set` |
| `columnDefinition` | nenhum | Escreve você mesmo o trecho do SQL da coluna | `@Column(columnDefinition = "varchar(20) default 'SEM-CODIGO'")` | `codigo varchar(20) default 'SEM-CODIGO'` |
| `table` | a tabela da entidade | Coloca a coluna numa tabela secundária (caso raro, fora da trilha) | | |

Os atributos mais úteis dessa lista, na prática:

- **`updatable = false` em datas de criação.** Um `dataCadastro` com `updatable = false` fica protegido até de um PUT com bug: o Hibernate nem inclui a coluna no `UPDATE`. É uma segunda barreira, no banco, além do `READ_ONLY` do JSON (módulo 07).
- **`precision` e `scale` em dinheiro.** Esta trilha usa `Double` para preço, por simplicidade. Em sistemas reais, dinheiro costuma ser `BigDecimal` com `@Column(precision = 10, scale = 2)`, porque `double` guarda uma aproximação (`0.1 + 0.2` dá `0.30000000000000004`).

Três pegadinhas, todas testadas:

| Situação | O que acontece |
| --- | --- |
| `@Column(precision = 10, scale = 2)` num `Double` | A API nem sobe: `IllegalArgumentException: scale has no meaning for SQL floating point types`. Casas decimais fixas são coisa de `BigDecimal` |
| `default` escrito no `columnDefinition` | O banco só usa o valor padrão quando a coluna fica **fora** do `INSERT`. O Hibernate manda todas as colunas, com `null` nas vazias, então o `default` não se aplica. Para um valor inicial, inicialize o atributo no Java (`private String codigo = "SEM-CODIGO";`) |
| `columnDefinition` com SQL de um banco específico | Funciona no H2 e pode quebrar ao trocar de banco. Use só quando nenhum outro atributo resolve |

**Regras do banco × regras da entrada.** Tudo o que o `@Column` define é regra do **banco**: vale na hora de gravar, e a violação vira um erro do banco (um `500`, se ninguém tratar). As regras da **entrada**, conferidas no JSON que chega, são as anotações de validação do [módulo 11](../modulo-11-validacao-de-entrada/). Uma entidade bem feita costuma ter as duas: `@Column(length = 100)` e `@Size(max = 100)`, `@Column(nullable = false)` e `@NotBlank`.

## Anotações vizinhas do `@Column`

| Anotação | O que faz | SQL gerado | Onde aparece |
| --- | --- | --- | --- |
| `@Transient` | O atributo existe no objeto, mas não vira coluna | nenhuma coluna | para dados só de memória |
| `@Lob` | Texto ou binário grande, sem o limite de 255 | `descricao clob` | descrições longas, arquivos |
| `@Enumerated(EnumType.STRING)` | Grava o nome do valor de um `enum` (`"ALTA"`), e não a posição (`0`) | `varchar(...)` | módulo 15 |
| `@JoinColumn(name = "...")` | O nome da coluna de chave estrangeira de um relacionamento | `categoria_id bigint` | módulo 13 |

Não confunda o `@Transient` do JPA (`jakarta.persistence.Transient`) com a palavra-chave `transient` do Java: são coisas diferentes, e só a anotação tira a coluna da tabela. Um getter calculado, como o `getPrecoPix()`, não precisa de `@Transient`, porque o JPA olha os **atributos** da classe, e não os getters.

## O que o Repository faz por baixo

Com `spring.jpa.show-sql=true`, o log mostra o SQL de cada método. Uma tradução aproximada:

| Método | SQL gerado |
| --- | --- |
| `findAll()` | `select ... from produto` |
| `findById(1)` | `select ... from produto where id=?` |
| `save(p)` com `id` nulo | `insert into produto (...) values (...)` |
| `save(p)` com `id` preenchido | `select ... where id=?` e depois `update produto set ... where id=?` |
| `deleteById(1)` | `select ... where id=?` e depois `delete from produto where id=?` |
| `existsById(1)` | `select count(*) from produto where id=?` |
| `count()` | `select count(*) from produto` |
| `findByNomeContainingIgnoreCase("tec")` | `select ... where upper(nome) like upper(?)` |

O `?` é um **parâmetro**: o valor vai separado do texto do SQL. É isso que protege a API contra *SQL injection*, o ataque em que alguém manda um pedaço de SQL no lugar de um nome. Enquanto você usar os métodos do Repository, essa proteção vem de graça.

## Propriedades úteis

| Propriedade | Para que serve | Módulo |
| --- | --- | --- |
| `spring.datasource.url=jdbc:h2:mem:loja` | Qual banco usar. `mem` = em memória; `loja` = o nome | 03 |
| `spring.h2.console.enabled=true` | Liga o console web em `/h2-console` (usuário `sa`, senha vazia) | 03 |
| `spring.jpa.show-sql=true` | Mostra no log cada SQL que o Hibernate executa | 03 |
| `spring.jpa.defer-datasource-initialization=true` | Roda o `data.sql` depois de criar as tabelas | 04 |
| `spring.jpa.hibernate.ddl-auto=...` | O que fazer com as tabelas ao subir (padrão com H2: `create-drop`) | 03 |
| `spring.jpa.properties.hibernate.format_sql=true` | Quebra o SQL do log em várias linhas, mais fácil de ler | opcional |

## Do H2 em memória para um banco de verdade

O H2 em memória é um banco de treino: some tudo quando a API para. Numa aplicação real, a troca é de configuração, não de código. As entidades, os repositories e os controllers continuam iguais.

1. **Dependência:** troca-se o `com.h2database:h2` pelo driver do banco escolhido (por exemplo, `org.postgresql:postgresql`).
2. **Conexão:** `spring.datasource.url`, `username` e `password` apontam para o servidor do banco. Em produção esses valores não ficam escritos no arquivo: vêm de variáveis de ambiente, assunto da trilha de DevOps.
3. **Tabelas:** o `ddl-auto` vira `validate` ou `none`, e as tabelas passam a ser criadas por **scripts de migração**, arquivos SQL numerados e versionados junto com o código (ferramentas como Flyway e Liquibase). Assim, cada mudança no banco fica registrada e pode ser repetida em qualquer ambiente, e nenhum dado é apagado por acidente.

## Confusões comuns

| Confusão | Esclarecimento |
| --- | --- |
| "JPA e Hibernate são a mesma coisa" | A JPA é a especificação; o Hibernate é uma implementação dela. Você escreve JPA, e o Hibernate executa |
| "O Hibernate Validator é parte do Hibernate que grava no banco" | São projetos diferentes do mesmo grupo. O Hibernate ORM grava no banco; o Hibernate Validator executa a Bean Validation (`@NotBlank`, `@Size`) do módulo 11 |
| "Spring Data JPA substitui a JPA" | Ele fica em cima da JPA e a usa. Sem JPA e Hibernate por baixo, o `JpaRepository` não funciona |
| "Sem `@Table` não existe tabela" | Quem cria a tabela é o `@Entity`. O `@Table` só muda o nome |
| "O `data.sql` passa pelo construtor da entidade" | Não: ele é SQL puro, direto no banco. Valores iniciais escritos no Java (`dataCadastro = LocalDateTime.now()`) não se aplicam, e o `INSERT` precisa informar a coluna |
| "O console do H2 mostra um banco diferente do da API" | Ele mostra o mesmo banco, desde que a JDBC URL digitada seja a do `application.properties`. Com outra URL, o H2 cria um banco novo e vazio |
