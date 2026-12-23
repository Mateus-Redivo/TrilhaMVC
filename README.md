# Arquitetura MVC com Spring Boot

Bem-vindo! Este repositório é a trilha de **arquitetura MVC** aplicada a APIs REST com Java e Spring Boot. Ele foi organizado como uma **sequência de módulos**: cada módulo é uma aula autocontida, com teoria, exemplo comentado, exercícios e um checklist para você saber se está pronto para avançar.

Esta é a primeira de uma série de trilhas de arquitetura. Aqui o foco é um só: entender **o papel de cada parte** do MVC e por que separar responsabilidades torna um sistema mais fácil de manter. A arquitetura em camadas (com Service, DTO e afins) é assunto da trilha seguinte.

## Como estudar com este repositório

1. **Comece pela [introdução](modulo-00-introducao/) e siga a ordem das pastas.** A introdução explica, com analogias do dia a dia, os termos que aparecem em toda a trilha. Cada módulo assume que você concluiu o anterior.
2. Em cada módulo, **leia o README primeiro** (a teoria), depois **rode o projeto de `exemplo/`**, **faça as requisições** do arquivo `requisicoes.http` e só então **faça os exercícios** de `exercicios/`.
3. Use o **checklist de auto-avaliação** no fim de cada módulo. Se algum item falhar, revise antes de seguir.
4. Só consulte a pasta [gabaritos/](gabaritos/) **depois de tentar de verdade**. Errar tentando ensina mais do que ler a resposta.
5. Nunca criou um projeto Spring Boot? Comece pelo [GUIA-DO-ALUNO.md](GUIA-DO-ALUNO.md).

## A trilha de aprendizagem

O fluxograma mostra a ordem dos módulos, da introdução ao projeto integrador. Cada seta quer dizer "este módulo assume que você concluiu o anterior".

```mermaid
flowchart TD
    I["Introdução - A trilha em linguagem simples"] --> M0["00 - Preparação do ambiente"]
    M0 --> M1["01 - Por que arquitetura importa"]
    M1 --> M2["02 - Separação de responsabilidades"]
    M2 --> M3["03 - Model: a entidade"]
    M3 --> M4["04 - Model: Repository e Spring Data"]
    M4 --> M5["05 - Controller: rotas e verbos HTTP"]
    M5 --> M6["06 - Controller: request e response"]
    M6 --> M7["07 - A View numa API"]
    M7 --> M8["08 - Create e Read"]
    M8 --> M9["09 - Update e Delete"]
    M9 --> M10["10 - Consultas derivadas e filtros"]
    M10 --> M11["11 - Validação de entrada"]
    M11 --> M12["12 - Tratamento de erros"]
    M12 --> M13["13 - Relacionamentos entre entidades"]
    M13 --> M14["14 - Limites do Controller"]
    M14 --> M15["15 - Estudo de caso"]
    M15 --> M16["16 - Projeto integrador"]
```

| Módulo | Tema | O que você vai aprender |
| --- | --- | --- |
| [Introdução](modulo-00-introducao/) | A trilha em linguagem simples | API, HTTP, JSON, status e MVC explicados com analogias, antes de qualquer código |
| [00](modulo-00-preparacao/) | Preparação do ambiente | Instalar JDK e Maven, gerar um projeto no Spring Initializr, fazer a primeira requisição |
| [01](modulo-01-por-que-arquitetura/) | Por que arquitetura importa | O problema que o MVC resolve, comparando a mesma API em duas versões |
| [02](modulo-02-separacao-de-responsabilidades/) | Separação de responsabilidades | Model, View e Controller numa API; a convenção de pacotes |
| [03](modulo-03-model-entidade/) | Model: a entidade | `@Entity`, `@Id`, mapeamento de atributo para coluna |
| [04](modulo-04-model-repository/) | Model: Repository e Spring Data | `JpaRepository` e os métodos que já vêm prontos |
| [05](modulo-05-controller-rotas/) | Controller: rotas e verbos HTTP | `@RestController`, `@RequestMapping`, `@PathVariable` |
| [06](modulo-06-controller-request-response/) | Controller: request e response | `@RequestBody`, `ResponseEntity`, status HTTP |
| [07](modulo-07-a-view-numa-api/) | A "View" numa API | Serialização JSON, o que expor e o que esconder |
| [08](modulo-08-create-e-read/) | Create e Read | POST e GET (lista e por id), `Optional` |
| [09](modulo-09-update-e-delete/) | Update e Delete | PUT, PATCH e DELETE, idempotência |
| [10](modulo-10-consultas-derivadas/) | Consultas derivadas e filtros | Query methods, `@RequestParam` |
| [11](modulo-11-validacao-de-entrada/) | Validação de entrada | Bean Validation, `@Valid` |
| [12](modulo-12-tratamento-de-erros/) | Tratamento de erros | `@RestControllerAdvice`, exceções personalizadas, status corretos |
| [13](modulo-13-relacionamentos/) | Relacionamentos entre entidades | `@OneToMany` / `@ManyToOne` e o cuidado com o JSON |
| [14](modulo-14-limites-do-controller/) | Limites do Controller | O que o Controller não deveria fazer, e para onde isso vai |
| [15](modulo-15-estudo-de-caso/) | Estudo de caso | Uma API completa que integra tudo que foi visto |
| [16](modulo-16-projeto-integrador/) | Projeto integrador | Você constrói sua própria API, do zero |

## As três partes do MVC e onde elas aparecem

| Parte | Em uma frase | Módulos |
| --- | --- | --- |
| Model | Os dados do sistema e o acesso a eles | 03, 04, 10, 13 |
| View | A forma como os dados chegam a quem pediu (aqui, o JSON) | 07 |
| Controller | Recebe a requisição, aciona o Model e devolve a resposta | 05, 06, 08, 09 |

Validação (11) e erros (12) atravessam as três partes. O módulo 14 mostra o ponto em que só três partes já não bastam.

## Revisões

Cada bloco de módulos tem uma [revisão](revisoes/README.md) com três exercícios que misturam o que foi ensinado nele. Não são pré-requisito de nenhum módulo.

## Estrutura de cada módulo

```text
modulo-XX-nome/
├── README.md             <- a aula: teoria, exemplo explicado, erros comuns
├── exemplo/              <- projeto Spring Boot pronto para rodar e estudar
│   ├── pom.xml
│   ├── requisicoes.http  <- as requisições para testar o exemplo
│   └── src/main/java/com/trilhamvc/<projeto>/
│       ├── model/        <- as entidades (Produto, Musica, Livro...)
│       ├── repository/   <- o acesso aos dados
│       ├── controller/   <- as rotas da API
│       └── exception/    <- exceções personalizadas, quando houver
└── exercicios/           <- enunciados para você resolver
```

Essa separação em pacotes é a própria arquitetura MVC escrita em pastas. Ela é usada em todos os módulos.

## Material de apoio

- [GUIA-DO-ALUNO.md](GUIA-DO-ALUNO.md): como instalar tudo e como rodar e testar os projetos.
- [GLOSSARIO.md](GLOSSARIO.md): os termos de arquitetura, HTTP e Spring explicados em linguagem simples.
- [material-apoio/resumo-sintaxe.md](material-apoio/resumo-sintaxe.md): cola rápida com o mapa do MVC, os verbos HTTP, os códigos de status e a sintaxe de cada módulo.
- [material-apoio/pecas-do-spring-boot.md](material-apoio/pecas-do-spring-boot.md): o que vem em cada dependência do `pom.xml`, quem cria os objetos da aplicação e como ler o log de inicialização.
- [material-apoio/persistencia-jpa-hibernate.md](material-apoio/persistencia-jpa-hibernate.md): JPA, Hibernate, Spring Data e H2, como a tabela nasce, `@Table` e `@Column`, e o caminho até um banco de produção.
- [material-apoio/rubrica-avaliacao.md](material-apoio/rubrica-avaliacao.md): como os exercícios são avaliados.
- [gabaritos/](gabaritos/): resoluções comentadas dos exercícios (use com responsabilidade).

## Pré-requisito da trilha

Programação orientada a objetos em Java: classes, encapsulamento, construtores, coleções e exceções. Se algum desses termos ainda não é confortável, a [TrilhaPOO](https://github.com/Mateus-Redivo/TrilhaPOO) cobre todos eles.

## Público-alvo

Estudantes de tecnologia que já programam orientado a objetos em Java e querem entender como uma API de verdade é organizada, além de quem usa Spring Boot "no automático" e quer saber o porquê de cada peça.

## Licença

- **Conteúdo** (textos, exercícios e materiais didáticos): [CC BY-NC-SA 4.0](LICENSE-CONTEUDO.md). Uso e adaptação livres com crédito, sem fins comerciais, e compartilhando sob a mesma licença.
- **Código** (exemplos e scripts): [MIT](LICENSE).

Autor: [Mateus Redivo](https://github.com/Mateus-Redivo).
