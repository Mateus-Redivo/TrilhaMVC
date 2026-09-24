# Módulo 00 — Preparação do ambiente

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Instalar e verificar o JDK 25 e o Maven
- [ ] Gerar um projeto Spring Boot no Spring Initializr
- [ ] Subir uma API com `mvn spring-boot:run` e reconhecer quando ela está no ar
- [ ] Fazer uma requisição HTTP e ler a resposta: status e corpo

## Pré-requisitos

Java orientado a objetos: classes, métodos, construtores e pacotes. Nada de Spring ainda. Se palavras como API, HTTP, JSON ou status ainda soam estranhas, leia antes a [Introdução — A trilha em linguagem simples](../modulo-00-introducao/): ela explica cada uma com analogias do dia a dia.

## Preparando a máquina

Siga o passo a passo de instalação no [GUIA-DO-ALUNO.md](../GUIA-DO-ALUNO.md). Volte aqui quando `java -version` e `mvn -version` responderem no seu terminal.

## Conceito

### De programa de console para API

Até aqui seus programas Java tinham um `main` que rodava do começo ao fim, conversava com você pelo `Scanner` e terminava. Uma API funciona de outro jeito:

- Ela **sobe e fica esperando**. Não termina sozinha.
- Ninguém digita nada nela. Ela recebe **requisições** de outros programas (um navegador, um app, o Postman).
- Para cada requisição, ela devolve uma **resposta** e volta a esperar.

```mermaid
sequenceDiagram
    participant C as Cliente (navegador, app, Postman)
    participant A as API (Spring Boot, porta 8080)
    C->>A: GET /ola
    A-->>C: 200 OK + "Ola, API!"
    C->>A: GET /nao-existe
    A-->>C: 404 Not Found
```

### Quem faz o trabalho pesado

Escrever do zero um programa que escuta a rede, entende HTTP e chama o método certo daria meses de trabalho. O **Spring Boot** já traz tudo isso pronto, inclusive um servidor web embutido (o Tomcat). Você escreve só as classes do seu sistema, com **anotações** dizendo ao Spring o papel de cada uma.

### Gerando o projeto

Em [start.spring.io](https://start.spring.io/), preencha:

| Campo | Valor |
| --- | --- |
| Project | Maven |
| Language | Java |
| Spring Boot | a versão estável mais recente (sem `SNAPSHOT` nem `M`) |
| Group | `com.trilhamvc` |
| Artifact | `ola` |
| Packaging | Jar |
| Java | 25 |
| Dependencies | **Spring Web** |

Clique em **Generate**, descompacte o `.zip` e abra a pasta no VS Code. O que importa por enquanto:

```text
ola/
├── pom.xml                                   <- lista de dependências (o Spring está aqui)
└── src/main/java/com/trilhamvc/ola/
    └── OlaApplication.java                   <- a classe com o main que sobe a API
```

## Exemplo guiado

- [OlaApplication.java](exemplo/src/main/java/com/trilhamvc/ola/OlaApplication.java): o `main` gerado pelo Initializr, sem nenhuma alteração.
- [OlaController.java](exemplo/src/main/java/com/trilhamvc/ola/controller/OlaController.java): a única classe escrita à mão. Um endpoint que responde a `GET /ola`.
- [requisicoes.http](exemplo/requisicoes.http): as requisições para testar.

```bash
cd exemplo
mvn spring-boot:run
```

Espere a linha `Started OlaApplication in ... seconds` e rode as requisições do `requisicoes.http`. Não se preocupe ainda com o que cada anotação faz: o [módulo 05](../modulo-05-controller-rotas/) explica tudo com calma. Aqui o objetivo é só ver o ciclo requisição → resposta funcionando.

Experimente: com a API rodando, abra um **segundo** terminal e rode `mvn spring-boot:run` de novo na mesma pasta. A segunda execução vai falhar. Leia a mensagem com calma e descubra o motivo antes de ir para a seção "Erros comuns".

## Exercícios

1. [EXERCICIO-01-ola-api.md](exercicios/EXERCICIO-01-ola-api.md) (fixação): gerar, rodar e alterar sua primeira API.
2. [EXERCICIO-02-decifrando-o-terminal.md](exercicios/EXERCICIO-02-decifrando-o-terminal.md) (aplicação): ler os erros de inicialização mais comuns.
3. [EXERCICIO-03-lendo-respostas.md](exercicios/EXERCICIO-03-lendo-respostas.md) (desafio): interpretar status e corpo de respostas.

## Auto-avaliação

- [ ] `java -version` e `mvn -version` respondem no meu terminal
- [ ] Gerei um projeto no Initializr e ele subiu sem erro
- [ ] Sei identificar no terminal a linha que diz que a API está no ar
- [ ] Fiz uma requisição e sei apontar o status e o corpo da resposta
- [ ] Sei explicar por que uma API "não termina" como um programa de console

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| `Port 8080 was already in use` | Outra API (provavelmente a sua mesma, num terminal esquecido) já ocupa a porta. Pare a outra com `Ctrl + C` |
| `mvn: command not found` / `'mvn' não é reconhecido` | O Maven não está no `PATH`. Volte ao GUIA-DO-ALUNO |
| `invalid target release: 25` | O Maven está usando um JDK mais antigo. Confira o `JAVA_HOME` |
| Requisição devolve "connection refused" | A API não está no ar: ela caiu ou você parou o terminal |
| `404` numa rota que você acabou de criar | Você alterou o código mas não reiniciou a API. Pare e suba de novo |

---

Anterior: [Introdução](../modulo-00-introducao/) | Próximo: [Módulo 01 — Por que arquitetura importa](../modulo-01-por-que-arquitetura/)
