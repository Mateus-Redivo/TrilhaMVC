# Respostas — Exercício 01 do módulo 04

O projeto desta pasta é a solução. Aqui ficam só as respostas do "Para pensar", para comparar depois da discussão em aula.

**Como provar que os dois Controllers recebem o mesmo Repository?** Pelos dados: cadastre livros pelo `LivroController` e peça o total ao `EstatisticaController`. Ele conta os livros cadastrados. Agora isso prova ainda menos do que no módulo 02, porque os dois leem a mesma **tabela**: mesmo que houvesse dois objetos Repository, os dados estariam no banco, e não dentro de um deles. O "mesmo objeto" deixou de ser o que garante os dados compartilhados.

**Por que não contar num laço dentro do `EstatisticaController`?** Por dois motivos. Custo: o `findAll()` traria todos os livros do banco para a memória só para contar alguns; com um milhão de livros, a API trava. Responsabilidade: "quais livros atendem a uma condição" é uma pergunta aos dados guardados, e isso é trabalho do Repository (e, por trás dele, do banco, que sabe contar sem trazer nada). O módulo 10 mostra como declarar essa consulta no `LivroRepository` com uma linha.
