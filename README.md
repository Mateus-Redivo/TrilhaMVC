# Arquitetura MVC com Java e Spring Boot

Bem-vindo! Este repositório é uma trilha de **arquitetura MVC** aplicada a APIs REST com Java e Spring Boot. Ele foi organizado como uma **sequência de módulos**: cada módulo é uma aula autocontida, com teoria, exemplos, exercícios e um checklist para você saber se está pronto para avançar.

O foco é um só: entender **o papel de cada parte** do MVC e por que separar responsabilidades torna um sistema mais fácil de manter.

## Público-alvo

Estudantes de tecnologia que já programam orientado a objetos em Java e querem entender como uma API de verdade é organizada, além de quem usa Spring Boot "no automático" e quer saber o porquê de cada peça.

## Requisitos

- **JDK** e **Maven**, e um editor de código. O passo a passo está no [Guia do aluno](GUIA-DO-ALUNO.md) e no módulo 00.

**Conhecimento prévio:** programação orientada a objetos em Java (classes, encapsulamento, construtores, coleções e exceções).

## Como estudar com este repositório

1. **Comece pela [introdução](modulo-00-introducao/) e siga a ordem das pastas.** A introdução explica, com analogias do dia a dia, os termos que aparecem em toda a trilha. Cada módulo assume que você concluiu o anterior.
2. Em cada módulo, **leia o README primeiro** (a teoria), depois **rode o projeto de `exemplo/`**, **faça as requisições** do arquivo `requisicoes.http` e só então **faça os exercícios** de `exercicios/`.
3. Use o **checklist de auto-avaliação** no fim de cada módulo. Se algum item falhar, revise antes de seguir.
4. Só consulte a pasta [gabaritos/](gabaritos/) **depois de tentar de verdade**. Errar tentando ensina mais do que ler a resposta.
5. Nunca criou um projeto Spring Boot? Comece pelo [Guia do aluno](GUIA-DO-ALUNO.md).

## A trilha de aprendizagem

O fluxograma mostra a trilha inteira, agrupada por fase. Cada seta quer dizer "o que vem depois assume que você concluiu o anterior".

```mermaid
flowchart TD
    I["Introdução - A trilha em linguagem simples"] --> F

    subgraph F ["Fundamentos"]
        direction LR
        M00["00 - Preparação do ambiente"] --> M01["01 - Por que arquitetura importa"] --> M02["02 - Separação de responsabilidades"]
    end

    subgraph P ["As três partes"]
        direction LR
        M03["03 - Model: a entidade"] --> M04["04 - Model: Repository"] --> M05["05 - Controller: rotas"] --> M06["06 - Controller: request e response"] --> M07["07 - A View numa API"]
    end

    subgraph Q ["CRUD e consultas"]
        direction LR
        M08["08 - Create e Read"] --> M09["09 - Update e Delete"] --> M10["10 - Consultas e filtros"]
    end

    subgraph R ["Robustez e relações"]
        direction LR
        M11["11 - Validação"] --> M12["12 - Erros"] --> M13["13 - Relacionamentos"] --> M14["14 - Limites do Controller"]
    end

    subgraph C ["Fechamento"]
        direction LR
        M15["15 - Estudo de caso"] --> M16["16 - Projeto integrador"]
    end

    F --> P --> Q --> R --> C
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

Cada fase tem uma [revisão](revisoes/README.md) com três exercícios que misturam o que foi ensinado nela. Não são pré-requisito de nenhum módulo.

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

## Licença

- **Conteúdo** (textos, exercícios e materiais didáticos): [CC BY-NC-SA 4.0](LICENSE-CONTEUDO.md). Uso e adaptação livres com crédito, sem fins comerciais, e compartilhando sob a mesma licença.
- **Código** (exemplos e scripts): [MIT](LICENSE).

Autor: [Mateus Redivo](https://github.com/Mateus-Redivo).
