# Exercício 01 — Mapeando o sistema (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 1h | leitura de código alheio, papel de cada classe, rastreio de uma requisição, `enum` |

## Objetivo

Entender a central de chamados **sem alterar nada**: primeiro usando a API, depois mapeando as classes e, por fim, seguindo duas requisições pelo código. É o que você faz no primeiro dia num projeto novo.

## Parte 1: use a API e preveja

Com a API do exemplo recém-iniciada (sem ter rodado o `requisicoes.http`), preencha a coluna "Previsão" **antes** de mandar cada requisição. Só depois rode e preencha "Real". Use o `data.sql` e o README para prever.

| # | Requisição | Previsão (status e motivo) | Real |
| --- | --- | --- | --- |
| 1 | `GET /chamados?status=ABERTO&prioridade=ALTA` | | |
| 2 | `GET /chamados/resumo` | | |
| 3 | `PATCH /chamados/3/status` com `{ "status": "EM_ATENDIMENTO" }` | | |
| 4 | `PATCH /chamados/5/status` com `{ "status": "RESOLVIDO" }` | | |
| 5 | `PATCH /chamados/4/tecnico` com `{ "tecnicoId": 3 }` | | |
| 6 | `DELETE /setores/1` | | |
| 7 | `GET /chamados?status=aberto` | | |
| 8 | `POST /chamados` com `{ "titulo": "Teste", "prioridade": "URGENTE", "setor": { "id": 1 } }` | | |
| 9 | `DELETE /chamados/2` | | |
| 10 | `GET /tecnicos/1` | | |

Conte quantas previsões você acertou. Para cada erro, anote o que você não sabia.

## Parte 2: o mapa das classes

Para cada classe do exemplo, escreva o papel dela em **uma** frase e os módulos da trilha que ela usa.

| Classe | Pacote | Papel em uma frase | Módulos |
| --- | --- | --- | --- |
| `Setor` | | | |
| `Tecnico` | | | |
| `Chamado` | | | |
| `Prioridade` e `StatusChamado` | | | |
| `ChamadoRepository` | | | |
| `SetorController` | | | |
| `ChamadoController` | | | |
| `AlteracaoDeStatus` | | | |
| `GlobalExceptionHandler` | | | |
| `ErroResposta` | | | |

Depois, separe as rotas de `/chamados` em duas listas: as que **mudam** o estado do servidor e as que só **consultam**.

## Parte 3: rastreie duas requisições

Para cada requisição, liste em ordem cada passo que acontece, do momento em que ela chega até a resposta: quem converte o corpo, quem valida, qual método do Controller roda, quais métodos de Repository são chamados, que exceção é lançada (se houver), qual handler responde e com que status. Use o diagrama "Rastreando uma requisição" do README como modelo.

**A.** `PATCH /chamados/5/status` com `{ "status": "EM_ATENDIMENTO" }`, com a API recém-iniciada.

**B.** `POST /chamados` com `{ "titulo": "Teste", "prioridade": "BAIXA", "setor": { "id": 99 } }`.

## Perguntas

**a)** Na requisição 7 da Parte 1, o Controller nem chega a rodar. Quem recusou o pedido, e por quê?

**b)** A resposta da requisição 10 não tem o campo `senha`, mas o técnico tem senha no banco. Qual anotação explica isso, e de qual módulo ela é?

**c)** A rota `GET /chamados/resumo` e a rota `GET /chamados/{id}` poderiam confundir o Spring. Por que `resumo` não é tratado como um id?

**d)** O `SetorController` e o `TecnicoController` recebem o `ChamadoRepository` pelo construtor, embora não cuidem de chamados. Para quê?

**e)** A regra "técnico inativo não recebe chamados" aparece em que método? Se a Carla (inativa) já estivesse atribuída a um chamado, o `PATCH /chamados/{id}/status` impediria que esse chamado entrasse em atendimento?

## Critérios de aceitação

- [ ] As 10 requisições da Parte 1 com previsão e resultado real
- [ ] As 10 linhas da Parte 2 preenchidas, e as rotas de `/chamados` separadas em "mudam" e "consultam"
- [ ] Os dois rastreios da Parte 3 com todos os passos, do corpo ao status
- [ ] (a) a (e) respondidas com suas palavras
- [ ] Nenhum arquivo do exemplo foi alterado

## Dica

Para rastrear, abra o `ChamadoController` e siga as chamadas com o dedo: cada `repository.algumaCoisa` é um passo, cada `throw` interrompe o caminho e pula direto para o `GlobalExceptionHandler`. O que acontece **antes** do método (Jackson e `@Valid`) também conta.
