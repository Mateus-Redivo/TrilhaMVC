# Respostas — Exercício 03 da introdução

Não existe resposta única: cada aluno escolhe o seu lugar. Abaixo, um exemplo completo com uma oficina mecânica e os pontos que diferenciam uma boa resposta.

## Exemplo: uma oficina mecânica

| Conceito | Na oficina |
| --- | --- |
| Cliente | O dono do carro |
| Servidor | A oficina, com toda a equipe |
| API | A lista de serviços na parede (troca de óleo, alinhamento, revisão) e o jeito de pedir: no balcão, com a placa do carro |
| Requisição | A ordem de serviço preenchida no balcão |
| Resposta com `201` | "Ordem de serviço aberta, número 152" |
| Resposta com `404` | "Não temos nenhum carro com essa placa aqui" |
| Resposta com `400` | "Faltou o telefone para contato na ordem de serviço" |
| Model | O almoxarifado com as peças e o arquivo com a ficha de cada carro, cuidados pelo almoxarife |
| View | A nota do serviço: sempre no mesmo formato, mostrando o que o cliente precisa ver (e não o preço de custo das peças) |
| Controller | O atendente do balcão: recebe o pedido, consulta o almoxarifado e devolve a resposta |

Texto de exemplo:

> Quando você leva o carro à oficina, não entra no almoxarifado para pegar as peças: você fala com o atendente no balcão e escolhe um serviço da lista na parede. Essa lista, com o jeito certo de pedir, é o que os programadores chamam de API. O seu pedido vira uma ordem de serviço, e a oficina sempre responde algo: "sua ordem é a número 152", "não achei seu carro" ou "faltou o seu telefone". Nos sistemas, cada tipo de resposta tem um número, para o programa do outro lado entender na hora o que aconteceu. Dentro da oficina, cada um tem uma função: o atendente atende, o almoxarife cuida das peças e das fichas, e a nota sai sempre no mesmo modelo. Se o atendente começasse a guardar peças na gaveta dele, logo ninguém acharia nada. Separar as funções assim, em quem atende, quem cuida dos dados e como o resultado é entregue, é o que se chama MVC.

## O que diferencia uma boa resposta

- **Model, View e Controller são personagens diferentes.** Se o mesmo personagem faz duas funções, a analogia esconde justamente o ponto do MVC.
- **O cliente não tem acesso direto aos dados.** Na oficina, o dono do carro não entra no almoxarifado. Uma analogia em que o cliente "pega sozinho" não mostra o papel do Controller nem do Repository.
- **Os erros são diferentes entre si.** O `404` (não existe) e o `400` (pedido incompleto) precisam ser situações que o cliente resolveria de jeitos diferentes.
- **O texto não usa jargão sem explicar.** "API", "requisição" e "MVC" podem aparecer, desde que a frase explique o que são.

## Para pensar

Algumas quebras comuns das analogias:

- Pessoas lembram do cliente; uma API trata cada requisição sozinha, sem memória das anteriores.
- Na oficina, o atendente pode improvisar um serviço fora da lista; uma API só aceita os pedidos previstos.
- No mundo real, o atendente atende uma pessoa por vez; um servidor atende muitas requisições ao mesmo tempo.
