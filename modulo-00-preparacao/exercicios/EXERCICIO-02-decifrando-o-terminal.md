# Exercício 02 — Decifrando o terminal (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 40 min | log de inicialização, erros de ambiente, leitura de mensagem de erro |

## Objetivo

Aprender a ler o terminal da API. Quando algo dá errado, a resposta da requisição diz pouco: a explicação de verdade está no terminal.

## Parte 1: a inicialização que deu certo

Suba o exemplo do módulo e encontre no terminal:

**a)** A linha que mostra em qual porta a API está escutando.

**b)** A linha que diz quanto tempo ela levou para subir.

**c)** O nome do servidor web embutido que aparece no log.

## Parte 2: provocando erros

Para cada item, faça a alteração, tente subir a API, anote **a primeira linha que explica o problema** e depois desfaça a alteração.

| # | Alteração | Linha do erro | O que ela quer dizer, com suas palavras |
| --- | --- | --- | --- |
| 1 | Suba a API duas vezes, em dois terminais | | |
| 2 | No `pom.xml`, troque `<java.version>25</java.version>` por `99` | | |
| 3 | Apague o `;` do final do `return` no `OlaController` | | |
| 4 | Troque `@RestController` por `@RestControler` (com um "l" só) | | |

## Parte 3: a pergunta que importa

**d)** Nos quatro casos, a API chegou a subir? O que isso significa para quem está tentando fazer uma requisição nela?

## Critérios de aceitação

- [ ] As três linhas da Parte 1 identificadas
- [ ] Tabela da Parte 2 preenchida nas quatro linhas
- [ ] Resposta da Parte 3 em até três frases

## Dica

Leia o erro de baixo para cima: a última linha `Caused by:` costuma ser a causa real. E provoque um erro por vez, desfazendo antes de provocar o próximo, para saber qual mudança gerou qual mensagem.
