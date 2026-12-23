# Módulo 07 — A "View" numa API

O JSON aparece sozinho desde o módulo 00: o método devolve um `Produto` e o cliente recebe `{"id": 1, "nome": "Teclado", ...}`. Mas quem decidiu que o `precoPix` sairia na resposta? E se o produto tiver um preço de custo, que a concorrência adoraria ver? A View de uma API é o formato da resposta, e ela merece a mesma atenção que o Model e o Controller: o que sai por ela, sai para qualquer um que faça a requisição.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Prever o JSON que o Spring gera a partir de uma classe
- [ ] Decidir o que expor e o que esconder, reconhecendo dados que nunca devem sair
- [ ] Usar `@JsonIgnore`, `@JsonProperty` (com `WRITE_ONLY` e `READ_ONLY`) e `@JsonFormat`
- [ ] Explicar o limite de deixar a entidade decidir a própria View

## Pré-requisitos

[Módulo 06](../modulo-06-controller-request-response/) concluído: você sabe como o `@RequestBody` transforma o JSON em objeto e como o `ResponseEntity` monta a resposta.

## Conceito

### Serialização: getters viram campos

Transformar um objeto em JSON se chama **serialização**. Quem faz isso no Spring é o Jackson, a mesma biblioteca que, no módulo 06, transformava JSON em objeto. Mas como ele sabe quais campos colocar?

Pense num fotógrafo tirando a foto de uma vitrine: só sai na foto o que está exposto. Para o Jackson, a vitrine são os **getters públicos**. Atributo privado sem getter não aparece; getter sem atributo aparece. O diagrama mostra o caminho do objeto até o texto que o cliente recebe:

```mermaid
flowchart LR
    P["Produto<br>getId()<br>getNome()<br>getPreco()<br>getPrecoPix()"] --> J["Jackson<br>(chama cada getter)"]
    J --> R["JSON<br>id: 1<br>nome: Teclado<br>preco: 150.0<br>precoPix: 135.0"]
```

Repare que o `precoPix` não é atributo de nada: ele existe só porque existe um `getPrecoPix()`. As regras do Jackson são poucas:

| No Java | No JSON |
| --- | --- |
| `getNome()` | `"nome"` (tira o `get` e troca a primeira letra por minúscula) |
| `isAtivo()` num `boolean` | `"ativo"` |
| `getPrecoPix()`, sem atributo `precoPix` | `"precoPix"`, com o valor calculado |
| atributo `private String senha` sem getter | não aparece |
| `calcularDesconto()` | não aparece: não começa com `get` nem `is` |

O nome no JSON vem do **getter**, não do atributo. Um atributo `preco` com o getter `getValor()` sai como `"valor"`.

### O caso do `getPrecoPix`, de volta

No módulo 01, o `getPrecoPix()` foi classificado como "Model e View ao mesmo tempo". Agora dá para entender por quê: a regra "o Pix tem 10% de desconto" é do Model, mas ela aparece na resposta só porque virou um getter. Isso funciona nos dois sentidos. **Todo getter público que você escrever vai para a resposta**, inclusive um `getSenha()` criado "só para uso interno".

### A ordem dos campos

O Jackson que vem com o Spring Boot 4 escreve os campos em **ordem alfabética**: `{"dataCadastro": ..., "id": 1, "nome": "Teclado", "preco": 150.0, "precoPix": 135.0}`. Não importa a ordem dos atributos na classe. Para quem usa a API, a ordem também não importa: um cliente lê os campos pelo nome, nunca pela posição.

Se quiser uma ordem própria, existe `@JsonPropertyOrder({"id", "nome", "preco"})` em cima da classe (os campos não listados vêm depois, em ordem alfabética). É só curiosidade: nesta trilha, ninguém precisa dele.

Duas exceções que você vai encontrar:

- Um `Map` sai na ordem em que as chaves foram colocadas. O JSON de erro padrão do Spring é um `Map`, por isso ele começa com `timestamp`.
- Se a classe tiver, além do construtor vazio, **um único** construtor com parâmetros, o Jackson passa a usar esse construtor para criar o objeto e coloca os campos dele no começo do JSON. Por isso o `Produto` da loja tem só o construtor vazio.

### O que expor e o que esconder

A resposta de uma API é uma porta aberta: qualquer pessoa que souber a URL faz a requisição e lê tudo. Antes de devolver uma entidade, pergunte campo por campo: "quem lê isto precisa saber disto?".

| Tipo de dado | Exemplo | Sai na resposta? |
| --- | --- | --- |
| Credenciais | senha, token de acesso | Nunca |
| Dados internos do negócio | preço de custo, margem de lucro | Não, para o cliente comum |
| Controles internos | `excluido`, `versao`, "precisa revisar" | Não |
| Dados pessoais de outras pessoas | CPF, e-mail, telefone | Só para quem tem direito a eles |
| O que o cliente precisa para usar o recurso | id, nome, preço, data de cadastro | Sim |

**Regra de ouro: na dúvida, não expõe. Um campo escondido pode ser liberado amanhã; um dado que vazou não volta.**

### `@JsonIgnore`, `WRITE_ONLY` e `READ_ONLY`

O exemplo ganhou três informações novas no `Produto`, cada uma com uma necessidade diferente:

- `custo`: o cliente (o sistema da loja) **envia** no cadastro, mas ele **nunca sai** na resposta.
- `dataCadastro`: **sai** na resposta, mas o cliente **não escolhe**: é sempre o momento do cadastro.
- `getMargem()`: nem entra nem sai. Existe no objeto para uso interno.

Cada necessidade tem sua anotação:

| Anotação | Entra (no `POST`)? | Sai (na resposta)? | Uso típico |
| --- | --- | --- | --- |
| (nenhuma) | Sim | Sim | A maioria dos campos |
| `@JsonIgnore` | Não | Não | Valores calculados internos (`getMargem`) |
| `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)` | Sim | Não | Senha, custo |
| `@JsonProperty(access = JsonProperty.Access.READ_ONLY)` | Não | Sim | O id, datas e valores que o servidor define |

O `id` também ganhou `READ_ONLY`. Desde o módulo 04, o `cadastrar` fazia `produto.setId(null)` antes do `save`, para um `"id": 1` vindo no JSON não sobrescrever o Teclado. Com a anotação, o id **sai** na resposta, mas **não entra**: o Jackson nem lê o `"id"` do corpo, e aquela linha saiu do Controller. A regra "o cliente não escolhe o id" passou a morar junto do próprio id.

`WRITE_ONLY` quer dizer "só escrita": o cliente só escreve. `READ_ONLY`, "só leitura": o cliente só lê. O `@JsonIgnore` bloqueia os dois sentidos, e esse é o erro mais comum do módulo: usá-lo na senha faz o cadastro receber a senha sempre `null`.

Um detalhe que surpreende: o `dataCadastro` não tem setter, e mesmo assim, sem o `READ_ONLY`, o Jackson conseguiria preenchê-lo com o que o cliente mandasse. Não ter setter **não** protege um campo. A anotação protege.

### Datas: `LocalDateTime` e `@JsonFormat`

`LocalDateTime` é a classe do Java (pacote `java.time`) que guarda uma data com hora, como "22/09/2026 às 18:35". `LocalDateTime.now()` devolve o momento atual. No `Produto`, o atributo começa com `LocalDateTime.now()`, então todo produto criado pelo `POST` nasce com a data e a hora do cadastro.

Sem formatação, o Jackson escreve a data no padrão internacional: `"2026-09-22T18:35:30.123456"`. O `@JsonFormat` escolhe o formato:

```java
@JsonFormat(pattern = "dd/MM/yyyy HH:mm")   // "22/09/2026 18:35"
private LocalDateTime dataCadastro = LocalDateTime.now();
```

No padrão, `dd` é o dia, `MM` o mês, `yyyy` o ano, `HH` a hora (0 a 23) e `mm` os minutos. Maiúscula e minúscula mudam tudo: `MM` é mês, `mm` é minuto.

Para mudar o **nome** de um campo, use `@JsonProperty` com o nome desejado: com `@JsonProperty("preco_venda")` no `getPreco()`, o campo sai como `"preco_venda"`, e é também esse nome que o cliente precisa mandar no `POST`.

### O limite: a entidade decidindo a própria View

Tudo funcionou, mas repare onde as decisões de View foram parar: dentro do `Produto`, que é também a tabela do banco. Agora imagine três telas usando a mesma API:

```mermaid
flowchart LR
    E["Produto<br>(uma classe só,<br>um conjunto de anotações)"] --> L["Lista da loja:<br>só nome e preço"]
    E --> D["Página do produto:<br>tudo, menos o custo"]
    E --> A["Painel do gerente:<br>tudo, inclusive custo e margem"]
```

As anotações valem para todas as respostas ao mesmo tempo. Se o `custo` é `WRITE_ONLY`, o painel do gerente também não recebe. Uma entidade só tem **uma** View, e uma API real costuma precisar de várias.

> **Cheiro de código.** A entidade `Produto` agora tem três responsabilidades: o que é um produto, como ele vira tabela (`@Entity`, `@Column`) e como ele vira JSON (`@JsonIgnore`, `@JsonFormat`). Quando as telas pedirem visões diferentes, as anotações vão brigar entre si. A solução é dar à resposta uma classe própria para cada visão, o **DTO** (Data Transfer Object), assunto da trilha de arquitetura em camadas. O [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/) volta a esse ponto.

## Exemplo guiado

- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): ganhou `custo` (`WRITE_ONLY`), `dataCadastro` (`READ_ONLY` e `@JsonFormat`) e `getMargem()` (`@JsonIgnore`); o `id` ficou `READ_ONLY`.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): o mesmo do módulo 06, sem o `setId(null)`. O custo ainda não é validado: um custo negativo passa. O [módulo 11 — Validação de entrada](../modulo-11-validacao-de-entrada/) resolve isso sem mais um `if`.
- [data.sql](exemplo/src/main/resources/data.sql): os INSERTs agora informam `custo` e `data_cadastro`.
- [requisicoes.http](exemplo/requisicoes.http): o que entra e o que sai, campo por campo.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra o `Produto` e, para cada atributo e getter, preveja se ele aparece no JSON. Anote a sua previsão.
2. Rode `GET /produtos/1` e compare: `{"dataCadastro": "22/09/2026 18:35", "id": 1, "nome": "Teclado", "preco": 150.0, "precoPix": 135.0}` (a data será a do momento em que você subiu a API). Sem `custo`, sem `margem`, em ordem alfabética.
3. Rode o `POST` com custo. O custo foi gravado (ele entrou), mas não aparece na resposta (ele não sai).
4. Rode o `POST` que tenta escolher a `dataCadastro`: a resposta mostra a data de agora, e não `01/01/2020`. Depois, o `POST` que manda `"id": 1`: ele cria um produto novo, e o Teclado continua intacto.
5. Leia o comentário do `data.sql`. Os produtos inseridos por ele não passam pelo `LocalDateTime.now()` do Java, então a data precisa vir no próprio INSERT (`CURRENT_TIMESTAMP` é "agora" para o banco).
6. Abra o console do H2 (`http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:loja`, usuário `sa`, senha vazia) e rode `SELECT * FROM PRODUTO`. O custo está lá: esconder da resposta não é o mesmo que não guardar.

Experimente: duas mudanças no `Produto`, uma de cada vez. (1) Troque o `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)` do `custo` por `@JsonIgnore`, cadastre um produto com custo e confira no console do H2 o que foi gravado. (2) Volte ao original e apague a linha do `READ_ONLY` da `dataCadastro`; rode de novo o `POST` que manda `"dataCadastro": "01/01/2020 10:00"`. Descubra o motivo de cada resultado antes de ler "Erros comuns".

## Exercícios

1. [EXERCICIO-01-prevendo-o-json.md](exercicios/EXERCICIO-01-prevendo-o-json.md) (fixação): escrever o JSON que sairá de classes dadas.
2. [EXERCICIO-02-usuario-sem-senha.md](exercicios/EXERCICIO-02-usuario-sem-senha.md) (aplicação): uma entidade de usuário cuja senha entra, mas nunca sai.
3. [EXERCICIO-03-duas-visoes.md](exercicios/EXERCICIO-03-duas-visoes.md) (desafio): tentar atender a listagem resumida e o detalhe completo com a mesma entidade, e registrar o conflito.

## Auto-avaliação

- [ ] Sei prever o JSON de uma classe olhando só para os getters e as anotações
- [ ] Sei explicar por que o `precoPix` aparece na resposta sem ser atributo
- [ ] Sei escolher entre `@JsonIgnore`, `WRITE_ONLY` e `READ_ONLY` para um campo novo
- [ ] Formatei uma data com `@JsonFormat` e sei a diferença entre `MM` e `mm`
- [ ] Sei dar um exemplo de dado que nunca deve sair numa resposta
- [ ] Sei explicar por que uma entidade só consegue ter uma View

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| Um campo apareceu na resposta sem ninguém pedir | Alguém criou um getter público (`getSenha()`, `getMargem()`). Todo getter vira campo, a menos que tenha `@JsonIgnore` |
| O valor foi enviado no `POST`, mas foi gravado `null` | O campo tem `@JsonIgnore`, que bloqueia também a entrada. Para "entra, mas não sai", use `WRITE_ONLY` |
| O cliente conseguiu mudar um campo que devia ser só do servidor | Faltou `READ_ONLY`. Não ter setter não basta: o Jackson preenche o atributo mesmo assim |
| A data sai como `"2026-09-22T18:35:30.123456"` | Faltou `@JsonFormat(pattern = ...)` no atributo |
| A data sai como `"22/35/2026 18:35"` | O padrão usa `mm` (minutos) onde deveria ser `MM` (mês) |
| `"dataCadastro": null` nos produtos do `data.sql` | O INSERT não informou `data_cadastro`. O `data.sql` não passa pelo `LocalDateTime.now()` do Java |

Este módulo fecha o bloco As três partes (03 a 07). Antes de seguir, vale fazer a [revisão do bloco](../revisoes/README.md), que mistura o que ele ensinou.

---

Anterior: [Módulo 06](../modulo-06-controller-request-response/) | Próximo: [Módulo 08 — Create e Read](../modulo-08-create-e-read/)
