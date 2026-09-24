# Respostas — Exercício 02 do módulo 00

As linhas exatas variam com a versão do Spring e do sistema operacional. O que importa é ter encontrado a linha certa e saber explicá-la.

## Parte 1

**a)** A linha do Tomcat com `Tomcat started on port 8080 (http)`.

**b)** A última linha da inicialização: `Started OlaApplication in X seconds`.

**c)** Tomcat.

## Parte 2

| # | Alteração | Linha do erro (trecho) | O que ela quer dizer |
| --- | --- | --- | --- |
| 1 | Subir duas vezes | `Port 8080 was already in use` | Só um programa pode escutar numa porta. A primeira API já está nela |
| 2 | `java.version` 99 | `release version 99 not supported` | O Maven pediu ao compilador uma versão de Java que não existe |
| 3 | Sem `;` | `COMPILATION ERROR` ... `';' expected` | Erro de compilação comum: o código nem chegou a virar programa |
| 4 | `@RestControler` | `cannot find symbol` ... `class RestControler` | A anotação com nome errado não existe; para o Java, é um nome qualquer que ninguém declarou |

## Parte 3

**d)** Não. Em nenhum dos quatro casos a API ficou no ar. Para quem faz a requisição, o resultado é sempre o mesmo, "connection refused", sem nenhuma pista do motivo. A explicação só existe no terminal de quem subiu a API.
