# Módulo 03 — Model: a entidade

Até aqui os produtos viviam numa lista, dentro da memória da API. Sistema de verdade guarda dados num banco, e banco não entende objetos Java: entende tabelas, linhas e colunas. A ponte entre os dois mundos se chama JPA, e o primeiro passo é ensinar à classe de Model como ela vira uma tabela.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Explicar o que é JPA e o que é uma entidade
- [ ] Anotar uma classe com `@Entity`, `@Id`, `@GeneratedValue` e `@Column`
- [ ] Relacionar atributo com coluna e classe com tabela
- [ ] Configurar o banco H2 no `application.properties` e inspecionar as tabelas no console

## Pré-requisitos

[Módulo 02](../modulo-02-separacao-de-responsabilidades/) concluído: você sabe o papel do Model e do Repository e por que o Repository é o único que sabe onde os dados ficam.

## Conceito

### Por que os dados sumiam: memória × banco

Pare a API do módulo 02 e suba de novo. Onde foram parar os produtos? Sumiram, porque a lista existia só na memória do programa. Guardar dados numa lista é como escrever num quadro branco: prático, mas alguém apaga no fim da aula. Um banco de dados é o caderno: organizado em tabelas, consultável e compartilhável.

Para o Java conversar com um banco, entram quatro peças. Os nomes confundem no começo, então vale separar:

| Peça | O que é | Onde aparece |
| --- | --- | --- |
| **JPA** | As regras de como um objeto vira linha de tabela (as anotações `@Entity`, `@Id`...) | `import jakarta.persistence...` |
| **Hibernate** | A biblioteca que segue essas regras e escreve o SQL de verdade | as linhas `Hibernate: ...` no log |
| **Spring Data JPA** | O starter que traz JPA e Hibernate já configurados | `spring-boot-starter-data-jpa` no `pom.xml` |
| **H2** | Um banco de dados pequeno, que roda dentro da própria API | `com.h2database:h2` no `pom.xml` |

Uma observação honesta: nesta trilha o H2 roda **em memória**, então os dados ainda somem quando a API para. Ele é um banco de treino: SQL de verdade, tabelas de verdade, sem instalar nada. Trocar por um banco que grava em disco (como PostgreSQL ou MySQL) é mudar a configuração, não o código das classes.

### Classe ↔ tabela, objeto ↔ linha, atributo ↔ coluna

A ideia central do JPA cabe numa tabela de correspondência:

| No Java | No banco |
| --- | --- |
| A classe `Produto` | A tabela `produto` |
| Um objeto `new Produto("Teclado", 150.0)` | Uma linha da tabela |
| O atributo `nome` | A coluna `nome` |
| O atributo `id` | A chave primária, que identifica cada linha |

O diagrama mostra a mesma ideia com dados: dois objetos na memória, duas linhas na tabela.

```mermaid
flowchart LR
    subgraph Java["No Java"]
        O1["Produto<br>id = 1<br>nome = Teclado<br>preco = 150.0"]
        O2["Produto<br>id = 2<br>nome = Mouse<br>preco = 80.0"]
    end
    subgraph Banco["Tabela PRODUTO"]
        L["ID | NOME | PRECO<br>1 | Teclado | 150.0<br>2 | Mouse | 80.0"]
    end
    O1 --> L
    O2 --> L
```

Cada objeto vira uma linha, e cada atributo vira uma coluna. O `precoPix` não aparece na tabela: ele não é atributo, é um getter calculado.

### `@Entity`, `@Id`, `@GeneratedValue` e `@Column`

Quatro anotações bastam para transformar o `Produto` em entidade:

```java
@Entity                                                 // esta classe vira a tabela "produto"
public class Produto {

    @Id                                                 // esta é a chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // quem numera é o banco: 1, 2, 3...
    private Long id;

    @Column(nullable = false, length = 100)             // coluna obrigatória, até 100 caracteres
    private String nome;

    private Double preco;                               // sem anotação: vira coluna com o padrão
}
```

**Regra de ouro: toda entidade precisa de `@Entity` na classe e de exatamente um atributo com `@Id`.**

Todo atributo de uma entidade vira coluna, mesmo sem `@Column`. A anotação só serve para mudar o padrão:

| Atributo do `@Column` | O que muda | Exemplo |
| --- | --- | --- |
| `name` | O nome da coluna (o padrão é o nome do atributo, com `_` antes das maiúsculas: `anoIngresso` vira `ano_ingresso`) | `@Column(name = "nome_completo")` |
| `nullable` | Se a coluna aceita ficar vazia (padrão: aceita) | `@Column(nullable = false)` |
| `length` | Tamanho máximo de um texto (padrão: 255) | `@Column(length = 100)` |
| `unique` | Se dois registros podem ter o mesmo valor (padrão: podem) | `@Column(unique = true)` |

### Quando a tabela precisa de outro nome: `@Table`

Por padrão, a tabela recebe o nome da classe: `Produto` vira `produto`. Quem transforma a classe em tabela é o `@Entity`. O `@Table` é opcional e serve para mudar esse padrão, por exemplo quando a tabela já existe com outro nome ou quando a equipe segue uma convenção (nomes no plural, um prefixo):

```java
@Entity
@Table(name = "produtos")   // a tabela passa a se chamar "produtos"
public class Produto { ... }
```

O `@Table` está para a classe como o `@Column` está para o atributo: os dois mudam só o banco. No Java e no JSON, a classe continua sendo `Produto` e o atributo continua sendo `nome`. O exercício 02 pratica os dois.

### Por que `Double` e não `double`

Com `double`, o que acontece se o cliente mandar um JSON sem o campo `preco`? O atributo fica com o valor padrão, `0.0`, e o produto é cadastrado **de graça**, sem nenhum aviso. O tipo primitivo `double` não tem como dizer "não informado".

O Java tem, para cada tipo primitivo, uma classe equivalente (chamada de classe **empacotadora**, ou *wrapper*) que aceita `null`:

| Primitivo | Empacotadora | Diferença que importa aqui |
| --- | --- | --- |
| `double` | `Double` | só `Double` aceita `null` |
| `int` | `Integer` | só `Integer` aceita `null` |
| `long` | `Long` | só `Long` aceita `null` |
| `boolean` | `Boolean` | só `Boolean` aceita `null` |

O Java converte sozinho entre os dois (`Double d = 150.0;` funciona), então no dia a dia quase não se nota a diferença. Para entidades, a empacotadora é a escolha certa: uma coluna do banco pode estar vazia, e "não informado" é diferente de zero. A contrapartida é que o Controller precisa checar o `null` **antes** de comparar, senão `null < 0` lança `NullPointerException`:

```java
// o || para na primeira parte quando ela é verdadeira: com preço null, o "< 0" nem é avaliado
if (produto.getPreco() == null || produto.getPreco() < 0) {
```

### O construtor vazio obrigatório (e por quê)

Quando o Hibernate lê uma linha do banco, ele não sabe chamar `new Produto("Teclado", 150.0)`: ele cria um objeto **vazio** e depois preenche atributo por atributo. O Jackson faz algo parecido com o JSON do `POST`. Por isso a especificação do JPA exige um construtor sem parâmetros.

A pegadinha: o Java só cria esse construtor sozinho quando a classe não tem **nenhum** construtor. No momento em que você escreve um construtor com parâmetros, o vazio some, a menos que você o escreva também:

```java
public Produto() {                          // continua obrigatório
}

public Produto(String nome, Double preco) { // opcional, só por conveniência
    this.nome = nome;
    this.preco = preco;
}
```

O exemplo tem só o vazio, escrito de propósito, com um comentário explicando por quê. O [módulo 04](../modulo-04-model-repository/) mostra o erro que aparece quando ele falta.

### Onde ver as tabelas que o Spring criou

Quem cria a tabela? O Hibernate, ao subir a API: ele lê as classes com `@Entity` e gera o `CREATE TABLE` sozinho. Para enxergar isso, o `application.properties` ganhou três linhas:

```properties
spring.application.name=loja
# banco H2, em memória, chamado "loja"
spring.datasource.url=jdbc:h2:mem:loja
# liga o console web do H2
spring.h2.console.enabled=true
# mostra no log todo SQL que o Hibernate executa
spring.jpa.show-sql=true
```

Sem a linha do `datasource.url`, o Spring inventa um nome aleatório para o banco, e você teria que caçar esse nome no log para abrir o console. Com o `show-sql`, o log mostra o SQL gerado, parecido com isto (a ordem das colunas pode variar):

```text
Hibernate: create table produto (preco float(53), id bigint generated by default as identity, nome varchar(100) not null, primary key (id))
```

Compare com a classe: `varchar(100) not null` veio do `@Column`, e `generated by default as identity` veio do `@GeneratedValue`.

Mas por que o Hibernate cria a tabela sem ninguém pedir? Por causa de uma configuração que o Spring Boot escolhe por você, a `spring.jpa.hibernate.ddl-auto`. Com um banco embutido como o H2, o padrão é `create-drop`: apagar e criar as tabelas ao subir a API, e apagar de novo ao desligar. Por isso o log mostra `Hibernate: drop table if exists produto cascade` logo antes do `create table`. Os valores possíveis:

| Valor de `ddl-auto` | O que o Hibernate faz ao subir a API |
| --- | --- |
| `create-drop` | Apaga e cria as tabelas; apaga de novo ao desligar (o padrão com H2) |
| `create` | Apaga e cria as tabelas |
| `update` | Cria o que falta, sem apagar os dados que já existem |
| `validate` | Só confere se as tabelas batem com as entidades; se não baterem, a API não sobe |
| `none` | Nada: as tabelas precisam existir antes |

Nesta trilha o padrão serve bem, e você não precisa escrever a linha. Em produção, com um banco de verdade, ninguém deixa o Hibernate apagar tabelas: usa-se `validate` ou `none`, e as tabelas são criadas por scripts de migração. O [material de apoio sobre persistência](../material-apoio/persistencia-jpa-hibernate.md) detalha essas peças.

## Exemplo guiado

O [exemplo/](exemplo/) é a loja do módulo 02, com o `Produto` transformado em entidade. O `RelatorioController` saiu para o exemplo ficar enxuto: a lição dele já foi aprendida.

- [pom.xml](exemplo/pom.xml): três dependências novas (JPA, console do H2 e o H2).
- [application.properties](exemplo/src/main/resources/application.properties): a configuração do banco.
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): agora uma entidade, com `Double preco` e o construtor vazio obrigatório.
- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): ainda com a lista, de propósito.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): as mesmas rotas, agora recusando preço ausente.
- [requisicoes.http](exemplo/requisicoes.http): as requisições para testar.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra o `Produto` e ache as quatro anotações. Para cada atributo, diga qual coluna ele vira.
2. Suba a API e procure no log a linha `Hibernate: create table produto (...)`. Confira o `varchar(100) not null`.
3. Procure também `H2 console available at '/h2-console'. Database available at 'jdbc:h2:mem:loja'`.
4. Rode o `requisicoes.http`. Repare no `POST` sem `preco`: ele é recusado com `400`.
5. Abra `http://localhost:8080/h2-console` no navegador. Em **JDBC URL** digite `jdbc:h2:mem:loja`, usuário `sa`, senha em branco, e clique em **Connect**. A tabela `PRODUTO` aparece à esquerda.
6. Rode `SELECT * FROM PRODUTO;` no console. Ela está **vazia**, mesmo depois dos cadastros.

Por que vazia? Porque o Model tem duas metades: a **entidade** (o que é um produto) e o **Repository** (onde ele fica). Neste módulo só a primeira mudou. A tabela existe, mas o `ProdutoRepository` continua gravando na lista.

> **Cheiro de código.** Neste momento o projeto tem dois lugares para guardar produtos: a lista do Repository e a tabela do banco, e um não sabe do outro. O [módulo 04 — Model: Repository e Spring Data](../modulo-04-model-repository/) apaga a lista e liga o Repository à tabela.

Experimente: no console do H2, rode `INSERT INTO PRODUTO (NOME, PRECO) VALUES ('Cadeira', 500.0);` e depois `SELECT * FROM PRODUTO;`. A Cadeira está lá. Agora faça `GET /produtos` na API: ela aparece? Depois pare a API, apague o `@Id` do `Produto` e tente subir de novo. Descubra o motivo de cada resultado antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-produto-entidade.md](exercicios/EXERCICIO-01-produto-entidade.md) (fixação): transformar o Produto do módulo 01 em entidade e achar a tabela no console.
2. [EXERCICIO-02-mapeando-colunas.md](exercicios/EXERCICIO-02-mapeando-colunas.md) (aplicação): ajustar nomes, tamanhos e obrigatoriedade com `@Column` e `@Table`, e provar as regras no console.
3. [EXERCICIO-03-tres-entidades.md](exercicios/EXERCICIO-03-tres-entidades.md) (desafio): modelar Livro, Autor e Editora, ainda sem relacionamento.

## Auto-avaliação

- [ ] Sei explicar a diferença entre JPA, Hibernate e H2
- [ ] Sei dizer qual coluna cada atributo do `Produto` vira, e de onde veio o `varchar(100) not null`
- [ ] Sei explicar por que `preco` virou `Double`
- [ ] Sei explicar por que o construtor vazio é obrigatório
- [ ] Abri o console do H2, achei a tabela `PRODUTO` e rodei um `SELECT`
- [ ] Sei explicar por que a tabela está vazia depois de um `POST` neste módulo

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| `Entity 'com.trilhamvc.loja.model.Produto' has no identifier (every '@Entity' class must declare or inherit at least one '@Id' or '@EmbeddedId' property)` | Falta o `@Id`. Sem chave primária, o Hibernate não sabe identificar cada linha, e a API nem sobe |
| `package jakarta.persistence does not exist` | Falta o `spring-boot-starter-data-jpa` no `pom.xml`. Se o código veio de um tutorial antigo com `javax.persistence`, troque para `jakarta.persistence` |
| No console: `Database "..." not found, either pre-create it or allow remote database creation` | A **JDBC URL** do console não é a do `application.properties`. O padrão do console é `jdbc:h2:~/test`: troque por `jdbc:h2:mem:loja` |
| `SELECT * FROM PRODUTO` vazio depois de um `POST` | Neste módulo é o esperado: o Repository ainda grava na lista. O módulo 04 resolve |
| No console: `NULL not allowed for column "NOME"` (ou `NULL não é permitido para a coluna "NOME"`) | Um `INSERT` sem nome. É o `nullable = false` funcionando: a regra está no próprio banco |
| `WARN ... spring.jpa.open-in-view is enabled by default...` | Não é erro. É um aviso sobre uma configuração avançada do JPA; ignore por enquanto |

---

Anterior: [Módulo 02](../modulo-02-separacao-de-responsabilidades/) | Próximo: [Módulo 04 — Model: Repository e Spring Data](../modulo-04-model-repository/)
