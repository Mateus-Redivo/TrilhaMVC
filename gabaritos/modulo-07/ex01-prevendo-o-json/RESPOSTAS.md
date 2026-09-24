# Respostas — Exercício 01 do módulo 07

## Parte 1

**Classe A**

```json
{"id": 7, "idade": 17, "maiorDeIdade": false, "nome": "Ana", "nomeCompleto": "Ana Souza", "sobrenome": "Souza"}
```

- `senha` não sai porque não tem getter; `calcularApelido()` não sai porque não começa com `get` nem `is`.
- `isMaiorDeIdade()` vira `"maiorDeIdade"`, e `getNomeCompleto()` vira `"nomeCompleto"`, mesmo sem atributo com esse nome.

**Classe B**

```json
{"numero": 1234, "saldo": 500.0, "saldo_disponivel": 1500.0, "titular": "Bruno Lima"}
```

- `senha` tem getter, mas `WRITE_ONLY` impede a saída; `limite` tem `@JsonIgnore`.
- A ordem alfabética usa o nome **do JSON**: `saldo` vem antes de `saldo_disponivel` (é o começo dele), que vem antes de `titular`.

**Classe C**

```json
{"data": "20/11/2026 19:30", "titulo": "Feira de Ciencias", "vagasRestantes": 0}
```

## Parte 2

**a)** Não está protegida: está escondida por acaso, porque ninguém escreveu um getter. No dia em que alguém criar `getSenha()`, a senha passa a sair em toda resposta que devolver um `Aluno`, sem nenhum aviso. A proteção de verdade é explícita: `@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)` (se a senha precisar entrar) ou `@JsonIgnore` (se não).

**b)** Pode ser. Esconder o campo `limite` não esconde a informação: quem recebe `saldo` e `saldo_disponivel` calcula o limite com uma subtração (1500 − 500). Ao decidir o que esconder, olhe também os campos calculados a partir dele.

**c)** `numero`, `titular` e `senha` são preenchidos (`WRITE_ONLY` deixa entrar). O `limite` é ignorado por causa do `@JsonIgnore`, que bloqueia os dois sentidos: o objeto fica com o valor inicial do atributo (`1000.0` nesta classe; seria `null` se o atributo não tivesse valor inicial). A classe B não tem setters, mas o Jackson consegue preencher os atributos mesmo assim, como o módulo mostrou com o `dataCadastro`.

**d)** `vagas` e `inscritos` são privados e não têm getter, então ficam fora da "vitrine"; só o resultado da conta sai, pelo `getVagasRestantes()`. Sem o `@JsonIgnore`, o `isLotado()` apareceria como `"lotado": true`.
