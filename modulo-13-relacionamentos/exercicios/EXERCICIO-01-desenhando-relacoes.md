# Exercício 01 — Desenhando relações (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 40 min | cardinalidade, chave estrangeira, lado dono, `mappedBy`, apagar o pai |

## Objetivo

Antes de escrever qualquer `@ManyToOne`, é preciso enxergar o relacionamento no papel: quem é "um", quem é "muitos" e onde fica a coluna. Este exercício treina esse olhar em quatro domínios diferentes, sem código.

## Os domínios

| # | Domínio | Frase do cliente |
| --- | --- | --- |
| 1 | Escola | "Cada aluno está matriculado em uma turma. Uma turma tem vários alunos." |
| 2 | Delivery | "Um pedido tem vários itens (2 pizzas, 1 refrigerante). Um item só existe dentro do seu pedido." |
| 3 | Clínica veterinária | "Cada animal tem um tutor responsável. Um tutor pode ter vários animais, ou nenhum ainda." |
| 4 | Faculdade | "Um aluno cursa várias disciplinas. Uma disciplina tem vários alunos." |

## Parte 1: preencha a tabela

Para cada domínio, preencha as colunas. Em "Ao apagar o pai", escolha entre **recusar (409)**, **apagar os filhos junto** ou **desligar os filhos** e justifique em uma frase.

| # | Cardinalidade (1:1, 1:N ou N:N) | Tabela que recebe a chave estrangeira (e o nome da coluna) | Classe com o `@ManyToOne` | Classe com o `@OneToMany(mappedBy = "...")` | Ao apagar o pai |
| --- | --- | --- | --- | --- | --- |
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |

## Parte 2: perguntas

**a)** O domínio 4 não cabe no molde dos outros três. Tente colocar a chave estrangeira em `aluno` e depois em `disciplina`: o que dá errado em cada tentativa? Sugira uma terceira tabela que resolva, com as colunas dela.

**b)** No domínio 1, escreva as duas declarações Java (só o atributo com as anotações, uma em cada classe) para o relacionamento Turma e Aluno.

**c)** No domínio 3, um tutor recém-cadastrado ainda não tem animais. `GET /tutores/7/animais` deve responder o quê? E `GET /tutores/99/animais`, se o tutor 99 não existe?

**d)** Um colega esqueceu o `mappedBy` no `@OneToMany` do domínio 1. A API sobe normalmente. O que aparece de diferente no terminal, na hora do `create table`?

## Critérios de aceitação

- [ ] As quatro linhas da tabela preenchidas, com a coluna de chave estrangeira nomeada (ex.: `turma_id`)
- [ ] Cada decisão de "apagar o pai" justificada
- [ ] (a) explica por que uma coluna só não resolve o N:N
- [ ] (b) usa `@ManyToOne`, `@JoinColumn` e `@OneToMany(mappedBy)` no lado certo
- [ ] (c) e (d) respondidas com o status ou a mensagem esperada

## Dica

Para achar o lado "muitos", complete a frase "um ___ tem vários ___". A chave estrangeira vai para a tabela da segunda lacuna.

## Para pensar (traga para a aula)

No domínio 2, o preço do item deve ser copiado do cardápio no momento do pedido ou lido do cardápio sempre que alguém consulta o pedido? O que acontece com pedidos antigos quando a pizza fica mais cara?
