# Respostas — Exercício 01 do módulo 11

## Parte 1

| # | Atributo | Anotação(ões) |
| --- | --- | --- |
| 1 | `nome` | `@NotBlank(message = "o nome e obrigatorio")` |
| 2 | `nome` | `@Size(min = 3, max = 80, message = "o nome deve ter entre 3 e 80 caracteres")` |
| 3 | `email` | `@NotBlank(message = "o email e obrigatorio")` e `@Email(message = "o email e invalido")` |
| 4 | `idade` | `@NotNull(message = "a idade e obrigatoria")`, `@Min(value = 14, message = "a idade minima e 14")` e `@Max(value = 99, message = "a idade maxima e 99")` |
| 5 | `dataNascimento` | `@Past(message = "a data de nascimento deve estar no passado")` |
| 6 | `cep` | `@Pattern(regexp = "\d{5}-\d{3}", message = "o cep deve estar no formato 00000-000")` |
| 7 | `mensalidade` | `@NotNull(message = "a mensalidade e obrigatoria")` e `@Positive(message = "a mensalidade deve ser maior que zero")` |
| 8 | `desconto` | `@PositiveOrZero(message = "o desconto nao pode ser negativo")` |
| 9 | `apelido` | `@Size(max = 20, message = "o apelido deve ter no maximo 20 caracteres")` |
| 10 | `email` | Não dá. Saber se o e-mail já existe exige consultar o banco, e a anotação só enxerga o próprio objeto. Vira uma checagem com o Repository (algo como `existsByEmail`), assunto do módulo 12 |
| 11 | as duas datas | Não dá com anotação de **atributo**, porque a regra depende de dois campos. Dá com um método `boolean` anotado com `@AssertTrue`, como no exercício 03 |

Detalhes que costumam escapar:

- Linha 3: o `@Email` sozinho **aceita** `null` e também `""`. Sem o `@NotBlank`, um aluno sem e-mail passaria.
- Linha 5: a regra não diz que a data é obrigatória, então `@Past` sozinho está certo. Se fosse obrigatória, entraria também o `@NotNull`.
- Linhas 4 e 7: `@Min`, `@Max` e `@Positive` aceitam `null`. O `@NotNull` é o que torna o campo obrigatório.

## Parte 2

| Valor | `@NotNull` | `@NotEmpty` | `@NotBlank` | `@Size(min = 3)` |
| --- | --- | --- | --- | --- |
| `null` | recusa | recusa | recusa | aceita |
| `""` | aceita | recusa | recusa | recusa |
| `"   "` | aceita | aceita | recusa | **aceita** (são 3 caracteres) |
| `"Al"` | aceita | aceita | aceita | recusa |
| `"Ana"` | aceita | aceita | aceita | aceita |

A linha dos três espaços é a pegadinha: para o `@Size`, espaço é caractere como outro qualquer. Por isso nome costuma levar `@NotBlank` **e** `@Size`.

## Perguntas

**a)** Porque o `@Pattern`, como quase todas as anotações, considera `null` válido. Se o `cep` não vier, nada é conferido; se vier, precisa bater com o formato.

**b)** Não. O `@Min(14)` só confere o valor **quando ele existe**. Um JSON sem `idade` chega com `null`, e o `@Min` deixa passar. Para ser obrigatória, falta o `@NotNull`.

**c)** A coluna do `@Size`. Faz sentido porque "tamanho" e "presença" são perguntas diferentes: assim dá para ter um campo opcional com limite de tamanho (como o `apelido`) e, quando o campo for obrigatório, basta juntar uma `@Not...`.

**d)** O app pode validar para dar resposta rápida a quem digita, mas a API não sabe se a requisição veio do app. Qualquer pessoa manda uma requisição direto (com Postman, curl ou um `requisicoes.http`), e um app antigo ou com bug também passa por cima da regra. A validação na API é a única que não dá para pular, então ela não pode sair.
