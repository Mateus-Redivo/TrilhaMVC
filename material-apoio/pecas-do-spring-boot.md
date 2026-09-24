# As peças do Spring Boot

Material de consulta sobre o que o Spring Boot faz por você: o que vem em cada dependência do `pom.xml`, quem cria os objetos da aplicação e como ler o log de inicialização. Volte aqui sempre que uma linha do `pom.xml` ou do log parecer mágica.

## Spring × Spring Boot

O **Spring** é um framework: um conjunto grande de bibliotecas para construir aplicações Java (web, acesso a dados, segurança e muito mais). Por muitos anos, usar o Spring exigia configurar tudo à mão: qual servidor, qual banco, como converter JSON.

O **Spring Boot** é uma camada em cima do Spring que chega com essas decisões já tomadas. Ele olha as dependências do seu `pom.xml` e configura sozinho o que faz sentido. Se você quiser outra coisa, muda uma linha do `application.properties`. A ideia se resume em "convenção em vez de configuração": o padrão serve para a maioria dos casos, e você só escreve o que foge dele.

Uma analogia: o Spring é uma loja de materiais de construção; o Spring Boot é a casa pré-montada, com as tomadas no lugar de costume e a opção de mudar o que quiser.

## `@SpringBootApplication`: o ponto de partida

```java
@SpringBootApplication
public class LojaApplication {
    public static void main(String[] args) {
        SpringApplication.run(LojaApplication.class, args);
    }
}
```

Essa anotação junta três ideias:

| Parte | O que faz |
| --- | --- |
| Varredura de componentes | Procura, a partir do pacote desta classe (`com.trilhamvc.loja`) para baixo, as classes marcadas com `@RestController`, `@Repository`, `@RestControllerAdvice` e afins, e cria um objeto de cada |
| Autoconfiguração | Olha as bibliotecas presentes e configura o que falta: achou o Tomcat, sobe um servidor; achou o H2, cria a conexão com o banco |
| Configuração | Permite declarar configurações próprias nesta classe (a trilha não usa) |

É por causa da varredura que a classe `Application` fica na raiz do pacote. Uma classe fora de `com.trilhamvc.loja` não é encontrada.

## Beans e injeção de dependência

Os objetos que o Spring cria e guarda se chamam **beans**. O lugar onde ele os guarda é o **contêiner** (ou *contexto*). Por padrão, cada bean existe uma vez só: o mesmo `ProdutoRepository` é entregue a todo Controller que pedir. Isso é o que o módulo 02 prova com dois controllers compartilhando o mesmo repository.

Quem entrega o bean é a **injeção de dependência**: o Controller declara no construtor o que precisa, e o Spring passa o objeto pronto. O Controller nunca escreve `new ProdutoRepository()`.

```java
public ProdutoController(ProdutoRepository repository) {   // "preciso de um ProdutoRepository"
    this.repository = repository;                          // o Spring entrega o bean
}
```

## O que vem em cada dependência

Cada *starter* é uma dependência que traz várias bibliotecas de uma vez, em versões que funcionam juntas. As versões vêm do `spring-boot-starter-parent`, declarado no topo do `pom.xml`. Por isso as dependências da trilha não têm `<version>`.

| Dependência no `pom.xml` | O que traz de verdade | Para que serve na trilha | Módulo |
| --- | --- | --- | --- |
| `spring-boot-starter-web` | Spring MVC (`spring-webmvc`), Tomcat embutido e Jackson | Receber requisições HTTP, rotear para o Controller, converter JSON | 00 |
| `spring-boot-starter-data-jpa` | Hibernate, Spring Data JPA, JDBC e o pool de conexões HikariCP | Guardar e buscar dados no banco | 03 |
| `spring-boot-h2console` | O console web do H2 | Ver as tabelas em `/h2-console` | 03 |
| `com.h2database:h2` (`runtime`) | O banco H2 e o driver dele | O banco em memória | 03 |
| `spring-boot-starter-validation` | Hibernate Validator (a implementação da Bean Validation) | `@NotBlank`, `@Size`, `@Valid` | 11 |
| `spring-boot-maven-plugin` (em `<build>`) | Os comandos `mvn spring-boot:run` e o empacotamento em um `.jar` executável | Rodar e distribuir a API | 00 |

O `<scope>runtime</scope>` do H2 quer dizer: "o código não usa essa biblioteca diretamente, mas ela precisa estar presente quando a API roda". Seu código nunca importa nada do H2; quem conversa com ele é o Hibernate.

Algumas das bibliotecas trazidas, em uma frase cada:

| Biblioteca | O que é |
| --- | --- |
| **Spring MVC** | A parte do Spring que recebe a requisição e escolhe o método do Controller. O `DispatcherServlet` que aparece no log é a porta de entrada dela |
| **Tomcat** | O servidor web. Ele escuta a porta 8080 e entrega cada requisição ao Spring MVC. "Embutido" quer dizer que ele roda dentro da sua API, sem instalar nada |
| **Jackson** | Converte JSON em objeto (na entrada) e objeto em JSON (na saída). É o assunto do módulo 07 |
| **Hibernate** | Implementa a JPA: cria as tabelas e escreve o SQL. Veja [persistencia-jpa-hibernate.md](persistencia-jpa-hibernate.md) |
| **Spring Data JPA** | Gera a implementação dos repositories a partir da interface |
| **HikariCP** | Um *pool* de conexões: mantém algumas conexões com o banco abertas e as reaproveita, porque abrir uma conexão nova a cada requisição é lento |
| **Hibernate Validator** | Executa as anotações de validação. Apesar do nome, não tem relação com gravar no banco |
| **SLF4J e Logback** | Escrevem o log. O `Logger` do módulo 12 é do SLF4J |

## O `application.properties`

É o painel de ajustes da autoconfiguração. Cada linha muda um padrão:

```properties
# o nome que aparece no log: [loja]
spring.application.name=loja
# outra porta, se a 8080 estiver ocupada
server.port=8081
# qual banco usar
spring.datasource.url=jdbc:h2:mem:loja
# mostrar o SQL no log
spring.jpa.show-sql=true
```

Sem o arquivo, a API sobe do mesmo jeito, com todos os padrões. Cuidado com um detalhe: no `.properties`, comentário só existe em linha própria, começando com `#`. Um `#` no fim de uma linha vira parte do valor.

## Lendo o log de inicialização

Toda vez que a API sobe, o log conta a história da autoconfiguração. As linhas mais importantes, na ordem em que aparecem (encurtadas):

```text
Starting LojaApplication v0.0.1-SNAPSHOT using Java 25.0.2
Finished Spring Data repository scanning in 22 ms. Found 1 JPA repository interface.
Tomcat initialized with port 8080 (http)
HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:loja user=SA
HHH000001: Hibernate ORM core version 7.4.5.Final
Hibernate: drop table if exists produto cascade
Hibernate: create table produto (...)
WARN ... spring.jpa.open-in-view is enabled by default...
H2 console available at '/h2-console'. Database available at 'jdbc:h2:mem:loja'
Tomcat started on port 8080 (http) with context path '/'
Started LojaApplication in 2.25 seconds
```

| Linha | O que ela conta |
| --- | --- |
| `Found 1 JPA repository interface` | O Spring Data achou o `ProdutoRepository` e vai gerar a implementação |
| `Tomcat initialized with port 8080` | O servidor web foi criado. Se a porta estiver ocupada, é aqui que a API falha |
| `HikariPool-1 - Added connection` | A conexão com o banco foi aberta, com a URL do `application.properties` |
| `Hibernate: create table ...` | O Hibernate criou as tabelas a partir das entidades |
| `WARN ... open-in-view` | Um aviso esperado sobre uma configuração padrão do JPA. Não é erro; ignore nesta trilha |
| `Tomcat started on port 8080` | A API está pronta para receber requisições |
| `Started LojaApplication in 2.25 seconds` | A inicialização terminou sem erros |

Quando algo dá errado ao subir, o erro aparece entre essas linhas, e a última palavra costuma ser `APPLICATION FAILED TO START`. Leia de baixo para cima: a causa real é a última `Caused by:`.
