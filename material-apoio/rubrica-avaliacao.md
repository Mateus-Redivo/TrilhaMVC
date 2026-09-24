# Rubrica de avaliação

Critérios usados na correção dos exercícios e do projeto integrador. Use como checklist antes de entregar: se você consegue marcar tudo, provavelmente a nota vem junto.

## Exercícios dos módulos

| Critério | Peso | O que é observado |
| --- | --- | --- |
| Funciona | 30% | A API sobe sem erros; cada requisição do roteiro de teste devolve o status e o JSON esperados; entradas inválidas não derrubam a aplicação |
| Atende aos requisitos | 30% | Todos os itens do enunciado e os critérios de aceitação presentes |
| Responsabilidades no lugar certo | 25% | Cada classe no pacote certo; o Controller só recebe, aciona e responde; acesso a dados só pelo Repository; nada de regra espalhada |
| Legibilidade | 15% | Nomes descritivos e consistentes; rotas no plural e sem acento; indentação correta; `requisicoes.http` entregue junto |

## Projeto integrador

| Critério | Peso | O que é observado |
| --- | --- | --- |
| Requisitos técnicos | 35% | Os requisitos obrigatórios do enunciado, verificados um a um |
| Arquitetura | 30% | Separação MVC sem furos; status HTTP coerentes; JSON sem dados que não deveriam sair |
| Robustez | 20% | Validação de entrada; erros com mensagem útil e status correto; nenhum caminho devolve 500 por descuido |
| Documentação e organização | 15% | README do projeto com a lista de endpoints e o mapa dos requisitos; `requisicoes.http` cobrindo todos os endpoints |

## O que derruba nota (em qualquer entrega)

- API que não sobe. Entregue a versão anterior que funcionava, nunca uma "quase pronta" quebrada.
- Cópia de colega ou gabarito. Solução idêntica = conversa com os envolvidos.
- `catch` vazio engolindo erro.
- Controller acessando dados sem passar pelo Repository.
- Uso de recursos claramente colados de fora do escopo dos módulos sem saber explicar. Regra simples: **você precisa saber explicar cada linha do que entregar**. Explicou, valeu.

## O que impressiona (além do pedido)

- Testar os limites: e se o id não existir? E se o JSON vier sem um campo? E se o preço vier negativo?
- Status HTTP escolhido com critério, não sempre `200`.
- Um `requisicoes.http` que um colega consegue rodar do começo ao fim sem sua ajuda.
