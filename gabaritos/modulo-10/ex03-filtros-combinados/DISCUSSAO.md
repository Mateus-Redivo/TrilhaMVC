# Discussão — filtros combinados

**a)** Oito. Cada filtro tem duas possibilidades (veio ou não veio), e são três filtros: 2 × 2 × 2 = 8. Uma delas é "nenhum filtro", resolvida com `findAllByOrderByTituloAsc`; as outras sete precisam de um query method cada.

**b)** Com quatro filtros, 2 × 2 × 2 × 2 = 16 métodos. Com cinco, 32. Cada filtro novo **dobra** a quantidade de métodos e de `if`s no Controller.

**c)** `findByGeneroIgnoreCaseAndDiretorContainingIgnoreCaseAndAnoLancamentoGreaterThanEqualOrderByTituloAsc`, com 100 caracteres. Não passa na regra de ouro: ninguém fala isso numa frase. Ele funciona, mas já passou do ponto em que o nome ajuda a ler.

**d)** Ganha-se simplicidade: poucos métodos no Repository e um código curto. Perde-se eficiência, porque o banco devolve linhas que o Java vai descartar (com um filtro pouco seletivo, quase a tabela inteira), e perde-se clareza sobre quem filtra: parte no banco, parte no Controller. Com 8 filmes não faz diferença; com milhares de filmes e muitos acessos, faz. Nomes derivados resolvem bem poucos filtros; para muitos filtros opcionais, o Spring Data tem ferramentas próprias (como `@Query` e consultas montadas por partes) que ficam fora desta trilha.
