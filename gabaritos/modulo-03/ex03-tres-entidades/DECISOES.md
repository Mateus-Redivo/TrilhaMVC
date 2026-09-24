# Respostas — Exercício 03 do módulo 03

Solução do `DECISOES.md` pedido no enunciado. Tamanhos diferentes dos daqui são aceitáveis quando a justificativa faz sentido; tipos e obrigatoriedade, não: eles vêm direto do que o bibliotecário disse.

## Parte 1: tabela de decisões

| Entidade | Atributo | Tipo Java | Obrigatório? | Único? | Tamanho | Por quê |
| --- | --- | --- | --- | --- | --- | --- |
| Livro | id | Long | sim | sim | | chave primária gerada pelo banco |
| Livro | titulo | String | sim | não | 150 | "todo livro tem título", "nunca passa de 150" |
| Livro | isbn | String | sim | sim | 13 | não se faz conta com ele e pode começar com zero; um `Long` perderia o zero |
| Livro | anoPublicacao | Integer | não | não | | "às vezes a gente não sabe": precisa aceitar `null` |
| Livro | numeroPaginas | Integer | não | não | | mesmo motivo do ano |
| Autor | id | Long | sim | sim | | chave primária |
| Autor | nome | String | sim | não | 100 | dois autores diferentes podem ter o mesmo nome |
| Autor | nacionalidade | String | não | não | 50 | "nem sempre" se sabe |
| Autor | anoNascimento | Integer | não | não | | desconhecido precisa ser `null`, não zero |
| Editora | id | Long | sim | sim | | chave primária |
| Editora | nome | String | sim | sim | 100 | "não existem duas editoras com o mesmo nome" |
| Editora | cidade | String | não | não | 60 | "às vezes está faltando" |

## Parte 3: e o autor do livro?

**a)** Com a proposta A, "Machado de Asis" vira, para o banco, um autor diferente de "Machado de Assis". Uma busca pelos livros do Machado deixaria esse livro de fora, e nada avisaria o erro. Se o autor mudar de nome artístico, é preciso alterar todos os livros dele, um por um, e basta esquecer um para o acervo ficar inconsistente. O nome também fica repetido em cada livro, em vez de existir uma vez só na tabela `autor`.

**b)** Nada impede. Para o banco, `autor_id` é só uma coluna de número como outra qualquer: aceita 99 mesmo sem existir o autor 99. E se o autor 1 for apagado, os livros continuam com `autor_id = 1`, apontando para ninguém. A ligação existe só na cabeça de quem escreveu o código, não no banco. É o problema que a chave estrangeira do módulo 13 resolve.
