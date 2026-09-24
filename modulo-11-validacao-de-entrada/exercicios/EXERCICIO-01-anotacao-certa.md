# Exercício 01 — Anotação certa (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 30 min | anotações de Bean Validation, `@NotNull` × `@NotEmpty` × `@NotBlank`, `null` nas regras |

## Objetivo

Treinar a tradução de uma regra escrita em português para a anotação (ou as anotações) que a garante. É o que você vai fazer em toda entidade daqui para frente.

## Parte 1: da regra para a anotação

Uma escola vai cadastrar alunos por uma API. A classe `Aluno` tem os atributos da tabela. Para cada regra, escreva a anotação (ou as anotações) que você colocaria no atributo, já com a `message` (sem acento). Se achar que a regra **não** dá para escrever com uma anotação de atributo, escreva "não dá" e diga por quê.

| # | Atributo (tipo) | Regra | Anotação(ões) |
| --- | --- | --- | --- |
| 1 | `nome` (String) | Obrigatório, não pode ser só espaços | |
| 2 | `nome` (String) | Entre 3 e 80 caracteres | |
| 3 | `email` (String) | Obrigatório e com formato de e-mail | |
| 4 | `idade` (Integer) | Obrigatória, de 14 a 99 | |
| 5 | `dataNascimento` (LocalDate) | Precisa estar no passado | |
| 6 | `cep` (String) | Opcional, mas, se vier, no formato `00000-000` | |
| 7 | `mensalidade` (Double) | Obrigatória e maior que zero | |
| 8 | `desconto` (Double) | Opcional, mas, se vier, não pode ser negativo | |
| 9 | `apelido` (String) | Opcional, no máximo 20 caracteres | |
| 10 | `email` (String) | Não pode haver dois alunos com o mesmo e-mail | |
| 11 | `dataMatricula` e `dataFormatura` | A formatura precisa ser depois da matrícula | |

## Parte 2: aceita ou recusa?

Preencha com **aceita** ou **recusa**.

| Valor enviado no campo `nome` | `@NotNull` | `@NotEmpty` | `@NotBlank` | `@Size(min = 3)` |
| --- | --- | --- | --- | --- |
| campo ausente (`null`) | | | | |
| `""` | | | | |
| `"   "` | | | | |
| `"Al"` | | | | |
| `"Ana"` | | | | |

## Perguntas

**a)** Na linha 6 da Parte 1, por que não é preciso nada especial para o campo ser opcional?

**b)** Um colega escreveu só `@Min(14)` na idade da linha 4 e comemorou: "a idade agora é obrigatória". Ele está certo? O que acontece com um JSON sem o campo `idade`?

**c)** A tabela da Parte 2 tem uma coluna em que `null` é **aceito** mesmo sendo um valor "vazio". Qual, e por que isso faz sentido?

**d)** O app da escola já confere o formato do e-mail antes de enviar. Um colega propõe tirar o `@Email` da API "para não validar duas vezes". Responda a ele em até três frases.

## Critérios de aceitação

- [ ] As 11 linhas da Parte 1 preenchidas, com mensagens sem acento
- [ ] As linhas "não dá" têm uma justificativa de uma frase
- [ ] A tabela da Parte 2 preenchida inteira
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Para cada regra, faça duas perguntas separadas: "o campo precisa vir?" e "se veio, o valor faz sentido?". Cada pergunta costuma virar uma anotação diferente.

## Para pensar (traga para a aula)

As linhas 10 e 11 não cabem numa anotação de atributo. A linha 11 é o assunto do exercício 03. E a linha 10: onde ela deveria morar, se a entidade não sabe o que está gravado no banco? O [módulo 12 — Tratamento de erros](../../modulo-12-tratamento-de-erros/) mostra uma regra parecida (nome repetido) e a resposta que ela merece.
