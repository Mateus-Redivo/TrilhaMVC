# Decisão: duas visões do mesmo curso

## 1. O que foi tentado só com anotações

- **`@JsonIgnore` na `descricao`, no `professor` e nas `vagas`.** A lista ficou certa, mas a página do curso também perdeu os três campos. As anotações valem para toda resposta que devolve um `Curso`, em qualquer rota.
- **`WRITE_ONLY` nos mesmos campos.** Mesmo problema: `WRITE_ONLY` também vale para todas as respostas.

Não existe anotação do módulo que diga "esconda na rota A e mostre na rota B". A entidade tem uma View só.

## 2. A solução e o custo

A entidade `Curso` ficou sem nenhuma anotação do Jackson e é devolvida inteira no detalhe. Para a lista, foi criada a classe `CursoResumo`, com só os três campos, e o Controller copia cada `Curso` para um `CursoResumo` antes de devolver.

Custos:

- Uma classe a mais e um laço a mais no Controller.
- Os três campos aparecem em dois lugares. Se `cargaHoraria` mudar de nome no `Curso`, o `CursoResumo` precisa ser lembrado.

Outra saída possível seria montar a lista como `Map<String, Object>`, com `put("id", ...)`. Funciona, mas volta ao problema do módulo 01: uma chave digitada errado (`"cargaHorária"`) só aparece quando alguém faz a requisição, e o compilador não ajuda.

## 3. E uma terceira tela?

Com a solução de classe separada, uma terceira tela ganha a sua própria classe (`CursoParaMatricula`, por exemplo), sem mexer nas outras duas visões nem na entidade. O custo cresce uma classe por tela, mas cada visão fica isolada e verificada pelo compilador.

Com a abordagem de anotações na entidade, a terceira tela seria impossível, pelo mesmo motivo da Parte 1.

## Para pensar

A `CursoResumo` não é Model (não é dado do sistema nem vira tabela) e não é Controller (não recebe requisição). Ela existe para dar forma a uma resposta: é **View**. Na trilha de arquitetura em camadas, classes assim se chamam **DTO** (Data Transfer Object) e ganham um pacote próprio, como o `dto` deste gabarito.
