# Respostas — Exercício 01 do módulo 15

## Parte 1

| # | Real | Motivo |
| --- | --- | --- |
| 1 | `200` com um chamado só, o 3 ("Projetor sem imagem") | Único chamado `ABERTO` e `ALTA` no `data.sql` |
| 2 | `200` `{"ABERTO":3,"EM_ATENDIMENTO":1,"RESOLVIDO":2}` | Contagem por status; a ordem é a da declaração do enum |
| 3 | `409` "o chamado precisa de um tecnico antes de entrar em atendimento" | O chamado 3 está `ABERTO`, mas sem técnico |
| 4 | `409` "nao e possivel mudar o status de ABERTO para RESOLVIDO" | Pular etapa é proibido |
| 5 | `409` "o tecnico 3 esta inativo e nao pode receber chamados" | A Carla está inativa |
| 6 | `409` "o setor 1 possui chamados e nao pode ser removido" | Apagar o pai com filhos (módulo 13) |
| 7 | `400` "valor invalido para o parametro status" | `aberto` não é um valor do enum (a conversão diferencia maiúsculas) |
| 8 | `400` "corpo da requisicao invalido" | `URGENTE` não é uma `Prioridade`; o Jackson recusa o corpo |
| 9 | `409` "apenas chamados com status ABERTO podem ser removidos" | O chamado 2 está `EM_ATENDIMENTO` |
| 10 | `200` `{"ativo":true,"email":"ana.souza@escola.edu.br","id":1,"nome":"Ana Souza"}` | Sem a senha (veja a pergunta b) |

## Parte 2

| Classe | Pacote | Papel | Módulos |
| --- | --- | --- | --- |
| `Setor` | `model` | Um setor da escola, que abre chamados | 03, 11, 13 |
| `Tecnico` | `model` | Quem atende os chamados; pode estar inativo | 03, 07, 11 |
| `Chamado` | `model` | Um pedido de ajuda, com prioridade, status, setor e técnico | 03, 07, 11, 13, 15 (`enum`) |
| `Prioridade` e `StatusChamado` | `model` | As listas fechadas de valores possíveis | 15 |
| `ChamadoRepository` | `repository` | Busca e grava chamados, com consultas por status, prioridade, setor e técnico | 04, 10 |
| `SetorController` | `controller` | As rotas de `/setores`, incluindo a rota aninhada e o `409` ao apagar | 05, 06, 08, 09, 13 |
| `ChamadoController` | `controller` | As rotas de `/chamados` e as regras do ciclo de vida do chamado | 05, 06, 08, 10, 14 |
| `AlteracaoDeStatus` | `controller` | O formato do corpo de um PATCH de status; não é entidade | 11, 14 (prévia de DTO) |
| `GlobalExceptionHandler` | `exception` | Transforma toda exceção numa resposta de erro no formato único | 12 |
| `ErroResposta` | `exception` | O formato único de erro (`mensagem`, `momento`, `status`, `campos`) | 12 |

Rotas de `/chamados` que **mudam** o estado: `POST /chamados`, `PATCH /chamados/{id}/status`, `PATCH /chamados/{id}/tecnico`, `DELETE /chamados/{id}`. As que só **consultam**: `GET /chamados` (com ou sem filtros), `GET /chamados/resumo`, `GET /chamados/{id}`.

## Parte 3

**A.** `PATCH /chamados/5/status` com `EM_ATENDIMENTO`:

1. O Spring escolhe o método pela rota: `ChamadoController.alterarStatus`.
2. O Jackson converte o corpo num `AlteracaoDeStatus`; o texto `"EM_ATENDIMENTO"` vira `StatusChamado.EM_ATENDIMENTO`.
3. O `@Valid` confere o `@NotNull` do status: passa.
4. `alterarStatus` chama `chamadoExistente(5)`, que chama `repository.findById(5)`: o chamado existe, está `ABERTO` e tem a técnica Ana.
5. A regra de transição: `ABERTO` para `EM_ATENDIMENTO` é permitido (`vaiAtender` é `true`).
6. A segunda regra: o chamado tem técnico, então passa.
7. `chamado.setStatus(EM_ATENDIMENTO)` e `repository.save(chamado)`.
8. O método devolve o `Chamado`; o Spring responde `200` e o Jackson escreve o JSON (com o setor e o técnico inteiros, sem a senha).

**B.** `POST /chamados` com o setor 99:

1. O Spring escolhe `ChamadoController.cadastrar`.
2. O Jackson converte o corpo num `Chamado`. `BAIXA` é uma `Prioridade` válida; `"setor": { "id": 99 }` vira um `Setor` só com o id.
3. O `@Valid` confere: título presente, prioridade presente, setor presente (o objeto existe). Passa.
4. `cadastrar` chama `setorInformado(...)`. O id não é nulo, então chama `setorRepository.findById(99)`: vazio.
5. O `orElseThrow` lança `RecursoNaoEncontradoException("setor", 99)`. O método é interrompido: nada é gravado.
6. A exceção sobe até o Spring, que chama o handler dela no `GlobalExceptionHandler`.
7. O handler responde `404` com `{"mensagem":"setor 99 nao encontrado",...}`.

## Perguntas

**a)** O Spring, ao converter o parâmetro da URL. `status` é do tipo `StatusChamado`, e `"aberto"` não é o nome de nenhum valor (os nomes são em maiúsculas). A conversão falha com `MethodArgumentTypeMismatchException`, e o `GlobalExceptionHandler` responde `400`.

**b)** `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)` no atributo `senha` do `Tecnico`: entra no POST, nunca sai. É do módulo 07.

**c)** Porque, quando uma URL serve a um caminho fixo (`/resumo`) e a um molde (`/{id}`), o Spring escolhe o caminho fixo, que é mais específico (módulo 05). E, mesmo que não escolhesse, `"resumo"` não viraria um `Long`.

**d)** Para as regras e rotas que dependem dos chamados. O `SetorController` usa o `ChamadoRepository` na rota aninhada `GET /setores/{id}/chamados` e para recusar (`409`) a remoção de um setor que tem chamados. O `TecnicoController` usa na rota `GET /tecnicos/{id}/chamados`.

**e)** Só no `atribuirTecnico` (`PATCH /chamados/{id}/tecnico`). O `alterarStatus` só confere se o chamado **tem** técnico, não se ele está ativo. Então, se a Carla já estivesse atribuída (por exemplo, atribuída antes de ficar inativa), o chamado entraria em atendimento com ela. É uma regra que existe numa rota e falta noutra: o mesmo sintoma do módulo 14.
