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
| [Introdução — A trilha em linguagem simples](../modulo-00-introducao/) | [ex01-o-restaurante](introducao/ex01-o-restaurante/) (RESPOSTAS.md) · [ex02-traduzindo-pedidos](introducao/ex02-traduzindo-pedidos/) (RESPOSTAS.md) · [ex03-sua-propria-analogia](introducao/ex03-sua-propria-analogia/) (RESPOSTAS.md) |
| [00 — Preparação](../modulo-00-preparacao/) | [ex01-ola-api](modulo-00/ex01-ola-api/) · [ex02-decifrando-o-terminal](modulo-00/ex02-decifrando-o-terminal/) (RESPOSTAS.md) · [ex03-lendo-respostas](modulo-00/ex03-lendo-respostas/) (RESPOSTAS.md) |
| [01 — Por que arquitetura importa](../modulo-01-por-que-arquitetura/) | [ex01-onde-mexer](modulo-01/ex01-onde-mexer/) · [ex02-classificando-linhas](modulo-01/ex02-classificando-linhas/) · [ex03-separando-a-playlist](modulo-01/ex03-separando-a-playlist/) |
| [02 — Separação de responsabilidades](../modulo-02-separacao-de-responsabilidades/) | [ex01-rastreando-a-requisicao](modulo-02/ex01-rastreando-a-requisicao/) (RESPOSTAS.md) · [ex02-quem-pode-chamar-quem](modulo-02/ex02-quem-pode-chamar-quem/) (RESPOSTAS.md) · [ex03-biblioteca-em-pacotes](modulo-02/ex03-biblioteca-em-pacotes/) |
| [03 — Model: a entidade](../modulo-03-model-entidade/) | [ex01-produto-entidade](modulo-03/ex01-produto-entidade/) · [ex02-mapeando-colunas](modulo-03/ex02-mapeando-colunas/) · [ex03-tres-entidades](modulo-03/ex03-tres-entidades/) |
| [04 — Model: Repository e Spring Data](../modulo-04-model-repository/) | [ex01-trocando-o-repository](modulo-04/ex01-trocando-o-repository/) · [ex02-explorando-metodos](modulo-04/ex02-explorando-metodos/) · [ex03-playlist-persistente](modulo-04/ex03-playlist-persistente/) |
| [05 — Controller: rotas e verbos HTTP](../modulo-05-controller-rotas/) | [ex01-tabela-de-rotas](modulo-05/ex01-tabela-de-rotas/) (RESPOSTAS.md) · [ex02-rotas-com-path-variable](modulo-05/ex02-rotas-com-path-variable/) · [ex03-corrigindo-rotas-ruins](modulo-05/ex03-corrigindo-rotas-ruins/) |
| [06 — Controller: request e response](../modulo-06-controller-request-response/) | [ex01-escolhendo-status](modulo-06/ex01-escolhendo-status/) (RESPOSTAS.md) · [ex02-respostas-certas](modulo-06/ex02-respostas-certas/) · [ex03-cadastro-com-201](modulo-06/ex03-cadastro-com-201/) |
| [07 — A "View" numa API](../modulo-07-a-view-numa-api/) | [ex01-prevendo-o-json](modulo-07/ex01-prevendo-o-json/) (RESPOSTAS.md) · [ex02-usuario-sem-senha](modulo-07/ex02-usuario-sem-senha/) · [ex03-duas-visoes](modulo-07/ex03-duas-visoes/) (com DECISAO.md) |
| [08 — Create e Read](../modulo-08-create-e-read/) | [ex01-optional-no-papel](modulo-08/ex01-optional-no-papel/) (RESPOSTAS.md) · [ex02-catalogo-de-filmes](modulo-08/ex02-catalogo-de-filmes/) · [ex03-get-com-map](modulo-08/ex03-get-com-map/) |
| [09 — Update e Delete](../modulo-09-update-e-delete/) | [ex01-put-ou-patch](modulo-09/ex01-put-ou-patch/) (RESPOSTAS.md) · [ex02-crud-completo](modulo-09/ex02-crud-completo/) · [ex03-patch-seguro](modulo-09/ex03-patch-seguro/) |
| [10 — Consultas derivadas e filtros](../modulo-10-consultas-derivadas/) | [ex01-traduzindo-nomes](modulo-10/ex01-traduzindo-nomes/) (RESPOSTAS.md) · [ex02-filtros-do-catalogo](modulo-10/ex02-filtros-do-catalogo/) · [ex03-filtros-combinados](modulo-10/ex03-filtros-combinados/) |
| [11 — Validação de entrada](../modulo-11-validacao-de-entrada/) | [ex01-anotacao-certa](modulo-11/ex01-anotacao-certa/) (RESPOSTAS.md) · [ex02-validando-o-catalogo](modulo-11/ex02-validando-o-catalogo/) · [ex03-regras-cruzadas](modulo-11/ex03-regras-cruzadas/) |
| [12 — Tratamento de erros](../modulo-12-tratamento-de-erros/) | [ex01-mapa-de-erros](modulo-12/ex01-mapa-de-erros/) (RESPOSTAS.md) · [ex02-handler-global](modulo-12/ex02-handler-global/) · [ex03-erros-de-validacao-legiveis](modulo-12/ex03-erros-de-validacao-legiveis/) |
| [13 — Relacionamentos entre entidades](../modulo-13-relacionamentos/) | [ex01-desenhando-relacoes](modulo-13/ex01-desenhando-relacoes/) (RESPOSTAS.md) · [ex02-categorias-e-produtos](modulo-13/ex02-categorias-e-produtos/) · [ex03-playlist-com-musicas](modulo-13/ex03-playlist-com-musicas/) |
| [14 — Limites do Controller](../modulo-14-limites-do-controller/) | [ex01-controller-gordo](modulo-14/ex01-controller-gordo/) (RESPOSTAS.md) · [ex02-regra-duplicada](modulo-14/ex02-regra-duplicada/) (RESPOSTAS.md) · [ex03-proposta-de-camada](modulo-14/ex03-proposta-de-camada/) (RESPOSTAS.md) |
| [15 — Estudo de caso](../modulo-15-estudo-de-caso/) | [ex01-mapeando-o-sistema](modulo-15/ex01-mapeando-o-sistema/) (RESPOSTAS.md) · [ex02-nova-funcionalidade](modulo-15/ex02-nova-funcionalidade/) · [ex03-revisao-de-arquitetura](modulo-15/ex03-revisao-de-arquitetura/) (RESPOSTAS.md) |
| [16 — Projeto integrador](../modulo-16-projeto-integrador/) | sem gabarito (é o projeto final, sua vez de criar do zero) |
| [Revisão: Fundamentos](../revisoes/README.md) | [ex01-balcao-de-consertos](revisoes/fundamentos/ex01-balcao-de-consertos/) · [ex02-setas-no-lugar](revisoes/fundamentos/ex02-setas-no-lugar/) · [ex03-pecas-e-consertos](revisoes/fundamentos/ex03-pecas-e-consertos/) |
| [Revisão: As três partes](../revisoes/README.md) | [ex01-cadastro-de-pecas](revisoes/as-tres-partes/ex01-cadastro-de-pecas/) · [ex02-cliente-sem-segredo](revisoes/as-tres-partes/ex02-cliente-sem-segredo/) · [ex03-rotas-da-oficina](revisoes/as-tres-partes/ex03-rotas-da-oficina/) |
| [Revisão: CRUD e consultas](../revisoes/README.md) | [ex01-crud-de-servicos](revisoes/crud-e-consultas/ex01-crud-de-servicos/) · [ex02-filtros-do-estoque](revisoes/crud-e-consultas/ex02-filtros-do-estoque/) · [ex03-ordens-de-servico](revisoes/crud-e-consultas/ex03-ordens-de-servico/) |
| [Revisão: Robustez e relações](../revisoes/README.md) | [ex01-erros-que-explicam](revisoes/robustez-e-relacoes/ex01-erros-que-explicam/) · [ex02-bicicletas-e-donos](revisoes/robustez-e-relacoes/ex02-bicicletas-e-donos/) · [ex03-limite-por-mecanico](revisoes/robustez-e-relacoes/ex03-limite-por-mecanico/) |

Todo módulo de conteúdo (02 a 15) tem exatamente 3 exercícios, em ordem crescente de dificuldade (fixação → aplicação → desafio). Os módulos 00 e 01 também têm 3, adaptados ao início da trilha, e a introdução tem 3 exercícios sem código. O módulo 16 não tem exercícios próprios: ele é, inteiro, o exercício final.

## Como executar um gabarito

```bash
cd gabaritos/modulo-01/ex03-separando-a-playlist
mvn spring-boot:run
```

Depois, abra o `requisicoes.http` da pasta e rode as requisições.
