# Respostas — Exercício 01 da introdução

## Parte 1

| # | No restaurante | Letra | Conceito |
| --- | --- | --- | --- |
| 1 | A pessoa sentada à mesa | D | Cliente |
| 2 | O cardápio | A | API |
| 3 | O pedido anotado | B | Requisição |
| 4 | O garçom | E | Controller |
| 5 | A ficha técnica de um prato | F | Entidade |
| 6 | O estoquista | G | Repository |
| 7 | A despensa | H | Banco de dados |
| 8 | O prato arrumado na bandeja | I | View (o JSON) |
| 9 | "Esse prato não existe" | J | Status `404` |
| 10 | O porteiro | K | Validação |
| 11 | O balcão de reclamações | L | Tratamento de erros centralizado |
| 12 | O restaurante montado | M | Spring Boot |

Sobram a C (resposta) e a N (`201`). A resposta seria o garçom voltando à mesa com o prato ou com um aviso; o `201` seria "anotado, seu pedido é o número 9".

## Parte 2

| # | Tarefa | Parte | Por quê |
| --- | --- | --- | --- |
| 1 | Guardar o preço | Model | É dado do sistema |
| 2 | Receber o pedido | Controller | É atender |
| 3 | Duas casas decimais na resposta | View | É a forma como o dado aparece |
| 4 | Buscar os ingredientes | Model | É acesso aos dados (o Repository) |
| 5 | Dizer "não temos esse prato" | Controller | É escolher a resposta (o `404`) |
| 6 | Saber o que um prato tem | Model | É o que o dado **é** (a entidade) |
| 7 | Esconder o custo da resposta | View | É decidir o que aparece |
| 8 | Escolher qual resposta devolver | Controller | É atender e responder |

A 5 e a 8 confundem: "não temos esse prato" parece dado, mas quem **decide responder** isso ao cliente é o Controller, depois de perguntar ao Model.

## Perguntas

**a)** Porque ele não sabe onde cada coisa fica, pode pegar o que não devia e bagunçar a despensa para todo mundo. Num sistema, se qualquer parte mexesse direto nos dados, seria impossível saber quem mudou o quê, e uma mudança na forma de guardar os dados quebraria o sistema inteiro. Com o Repository como único caminho até os dados, só um lugar precisa saber onde eles ficam.

**b)** Porque a API não é usada por uma pessoa olhando uma tela, e sim por outro programa. A "apresentação" que importa é a forma dos dados na resposta: quais campos aparecem, com que nomes e em que formato. Quem desenha a tela é o app ou o site que consome a API.

**c)** Exemplos possíveis: `201` ao criar uma conta num site, ao publicar uma foto, ao agendar uma consulta. `404` ao buscar um pedido de delivery com um número que não existe, ao abrir o perfil de um usuário apagado, ao consultar um CEP inexistente.
