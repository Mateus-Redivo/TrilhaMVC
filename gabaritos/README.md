# Gabaritos

Resoluções comentadas dos exercícios dos módulos.

## Antes de abrir, um combinado

O gabarito existe para você **comparar** com a sua solução, não para substituí-la. A ordem certa é:

1. Tentar de verdade (travar faz parte, é onde o aprendizado acontece).
2. Terminar (ou esgotar suas ideias de verdade).
3. Só então comparar com o gabarito e anotar o que faria diferente.

Quem inverte essa ordem chega ao projeto integrador sem saber começar uma API em branco, e o projeto integrador não tem gabarito.

## Importante: raramente existe UMA resposta certa

Sua solução pode ser diferente do gabarito e ainda assim estar correta. O que importa é atender aos critérios de aceitação do enunciado e devolver as respostas do roteiro de teste. Na dúvida, traga as duas versões para discutir em aula.

## Como as pastas são nomeadas

```text
gabaritos/modulo-NN/exNN-tema/
```

Gabaritos de código são projetos Spring Boot completos (com `pom.xml` e `requisicoes.http`). Exercícios de leitura/análise têm gabarito em `RESPOSTAS.md`.

## Índice

| Módulo | Gabaritos |
| --- | --- |
| [00 — Preparação](../modulo-00-preparacao/) | [ex01-ola-api](modulo-00/ex01-ola-api/) · [ex02-decifrando-o-terminal](modulo-00/ex02-decifrando-o-terminal/) (RESPOSTAS.md) · [ex03-lendo-respostas](modulo-00/ex03-lendo-respostas/) (RESPOSTAS.md) |
| [01 — Por que arquitetura importa](../modulo-01-por-que-arquitetura/) | [ex01-onde-mexer](modulo-01/ex01-onde-mexer/) · [ex02-classificando-linhas](modulo-01/ex02-classificando-linhas/) · [ex03-separando-a-playlist](modulo-01/ex03-separando-a-playlist/) |
| 02 a 15 | em construção |
| [16 — Projeto integrador](../modulo-16-projeto-integrador/) | sem gabarito (é o projeto final, sua vez de criar do zero) |

Todo módulo de conteúdo (02 a 15) terá exatamente 3 exercícios, em ordem crescente de dificuldade (fixação → aplicação → desafio). Os módulos 00 e 01 também têm 3, adaptados ao início da trilha. O módulo 16 não tem exercícios próprios: ele é, inteiro, o exercício final.

## Como executar um gabarito

```bash
cd gabaritos/modulo-01/ex03-separando-a-playlist
mvn spring-boot:run
```

Depois, abra o `requisicoes.http` da pasta e rode as requisições.
