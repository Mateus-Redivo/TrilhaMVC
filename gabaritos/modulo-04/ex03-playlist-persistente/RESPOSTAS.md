# Respostas — Exercício 03 do módulo 04

O projeto desta pasta é a solução da parte de código. Aqui ficam só as respostas das perguntas.

**a)** No banco, a coluna `ARTISTA` da Vinheta é `NULL`. No JSON, aparece `"Desconhecido"`. A diferença vem de quem lê o quê: o Jackson monta o JSON chamando os getters, e o `getArtista()` troca o vazio por "Desconhecido". O Hibernate, ao contrário, lê e grava os **atributos** diretamente (porque o `@Id` está em cima de um atributo, ele trabalha pelos atributos, sem passar pelos getters e setters). Resultado: o banco guarda o fato ("artista não informado") e a resposta mostra a apresentação ("Desconhecido"). É um bom arranjo: se um dia o texto mudar para "Artista desconhecido", nenhuma linha do banco precisa ser alterada.

**b)** Foi para o `setTitulo` da `Musica`, no Model. Motivos: é uma regra sobre o dado em si ("título não tem espaço nas pontas"), e o setter é o caminho por onde o JSON do `POST` preenche o título, então nenhuma rota nova consegue esquecê-la. Lugares onde ela **não** deveria ir: no `MusicaRepository` (é uma interface, não tem onde escrever código, e mesmo que tivesse, Repository guarda e busca, não arruma dados) e no `data.sql` (ele só roda na inicialização). No Controller funcionaria, mas cada rota que gravasse músicas precisaria repetir o `trim`.

**c)** Voltam só as três do `data.sql`: Aquarela, Vinheta e Trem-Bala, com os ids 1, 2 e 3. A Epitafio sumiu, porque o H2 está em memória e perde tudo quando a API para. O `data.sql` roda de novo a cada inicialização, por isso as três de sempre reaparecem.
