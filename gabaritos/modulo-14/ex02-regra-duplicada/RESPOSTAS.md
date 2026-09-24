# Respostas — Exercício 02 do módulo 14

## Parte 1: a regra do custo

**1.**

| Método | Condição do `if` | Mensagem |
| --- | --- | --- |
| `cadastrar` (POST) | `produto.getCusto() != null && produto.getPreco() < produto.getCusto()` | `o preco nao pode ser menor que o custo` |
| `atualizar` (PUT) | `dados.getCusto() != null && dados.getPreco() <= dados.getCusto()` | `preco abaixo do custo` |
| `alterar` (PATCH) | `dados.getPreco() != null && dados.getCusto() != null && dados.getPreco() < dados.getCusto()` | `o preco nao pode ser menor que o custo` |
| `reajustar` | `produto.getCusto() != null && novoPreco < produto.getCusto()` | `o reajuste deixaria o preco abaixo do custo` |

**2.**

| Cenário | POST | PUT | PATCH | reajuste |
| --- | --- | --- | --- | --- |
| A. Preço igual ao custo | aceita | **recusa** | aceita | não se aplica |
| B. Preço 30 e custo 45 no corpo | recusa | recusa | recusa | não se aplica |
| C. Só o preço 50, Teclado com custo 90 | não se aplica | não se aplica | **aceita** | não se aplica |
| D. Reajuste até o preço igual ao custo | não se aplica | não se aplica | não se aplica | aceita |

**3.** Dois métodos estão errados:

- **PUT, cenário A.** O `<=` recusa o preço igual ao custo, que o cliente permite. O mesmo produto que o POST acabou de aceitar (`Pendrive`, 40 e 40) é recusado quando o PUT manda os mesmos valores. O `requisicoes.http` do exemplo mostra isso: `201` no POST e `409` no PUT.
- **PATCH, cenário C.** A condição só roda quando o preço **e** o custo vêm no corpo. Mandando só o preço, o PATCH compara nada com nada, e o Teclado passa a custar 50 com custo 90. A regra do cliente foi violada, e a API respondeu `200`.

As mensagens também divergem (três textos diferentes para a mesma regra). Não é um erro de comportamento, mas quem consome a API precisa tratar três textos.

## Parte 2: a regra do nome

**4.**

| Método | Como confere | Diferencia maiúsculas? |
| --- | --- | --- |
| `cadastrar` (POST) | `repository.existsByNomeIgnoreCase(nome)`: uma consulta no banco | Não |
| `atualizar` (PUT) | Busca **todos** os produtos com `findAll()` e compara um por um com `equals`, pulando o próprio produto | **Sim** |
| `alterar` (PATCH) | Não confere | (não se aplica) |

**5.**

| Pedido | Resposta real |
| --- | --- |
| `POST` com `"MOUSE"` | `409`: o POST ignora maiúsculas |
| `PUT /produtos/3` com `"MOUSE"` | **`200`**: o `equals` acha `"Mouse"` diferente de `"MOUSE"`, e agora existem dois "mouses" |
| `PUT /produtos/3` com `"Mouse"` | `409` |
| `PATCH /produtos/1` com `"Mouse"` | **`200`**: o PATCH nem confere |

Um terceiro problema, este de desempenho: o PUT carrega a tabela inteira na memória para conferir um nome. Com oito produtos não se nota; com cem mil, cada PUT vira uma consulta enorme. O POST resolve com uma consulta que devolve só `true` ou `false`.

## Parte 3: prove com requisições

```http
### PUT com preço igual ao custo: hoje 409, deveria ser 200
PUT http://localhost:8080/produtos/9
Content-Type: application/json

{ "nome": "Pendrive", "preco": 40.0, "custo": 40.0, "categoria": { "id": 3 } }

### PATCH só com o preço abaixo do custo (Teclado, custo 90): hoje 200, deveria ser 409
PATCH http://localhost:8080/produtos/1
Content-Type: application/json

{ "preco": 50.0 }

### PUT renomeando o Monitor para "MOUSE": hoje 200, deveria ser 409
PUT http://localhost:8080/produtos/3
Content-Type: application/json

{ "nome": "MOUSE", "preco": 900.0, "custo": 650.0, "categoria": { "id": 2 } }

### PATCH renomeando o Teclado para "Mouse": hoje 200, deveria ser 409
PATCH http://localhost:8080/produtos/1
Content-Type: application/json

{ "nome": "Mouse" }
```

(O primeiro precisa do produto 9, criado pelo POST do `requisicoes.http` do exemplo.)

## Perguntas

**a)** Copiando e ajustando. Cada pedido novo chegou num mês diferente, e quem escreveu o PUT copiou o `if` do POST e trocou `produto` por `dados`; no caminho, um `<` virou `<=`. Quem escreveu o PATCH lembrou que os campos podem ser nulos e acrescentou um `&&`, sem perceber que isso desligava a regra no caso mais comum. Nenhuma das mudanças parece errada lida isoladamente: o erro só aparece quando as cópias ficam lado a lado.

**b)** Quatro lugares. O risco é esquecer um (e a API passa a ter duas regras ao mesmo tempo) ou repetir a mudança com uma pequena diferença em cada lugar, criando divergências novas.

**c)** Com a condição escrita uma vez só, o erro do PUT (o `<=`) some, e as mensagens ficam iguais. O erro do PATCH **continua**: ele chamaria `conferirCusto(dados.getPreco(), dados.getCusto())`, e o custo do corpo é nulo quando só o preço vem. O problema do PATCH não é a condição, é **com que valores** ela é conferida. A regra fala do produto como ele vai ficar depois da alteração, então a conferência certa é depois de aplicar as mudanças: `conferirCusto(produto.getPreco(), produto.getCusto())`. E o método continuaria preso no Controller, sem servir para nada fora do HTTP.

**d)** Uma regra sobre **um** objeto só precisa do próprio objeto, então pode morar nele: a entidade `Produto` poderia ter um método `boolean precoAbaixoDoCusto()`. Uma regra sobre **todos** os objetos precisa consultar o banco, e a entidade não conhece o Repository. Ela precisa de alguém que conheça o Repository e não seja o Controller. Esse "alguém" é a camada de serviço do README.
