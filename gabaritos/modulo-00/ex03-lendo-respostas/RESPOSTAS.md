# Respostas — Exercício 03 do módulo 00

**a)**

| # | Status | Problema de quem? |
| --- | --- | --- |
| 1 | 200 | Nenhum problema |
| 2 | 404 | Cliente: pediu um livro que não existe |
| 3 | 201 | Nenhum problema |
| 4 | 400 | Cliente: mandou um corpo inválido |
| 5 | 204 | Nenhum problema |
| 6 | 404 | Cliente, mas esperado: o livro foi removido na 5 |
| 7 | 500 | API |

**b)** Quem gera o `id` é a API, no momento de guardar. O cliente não tem como saber qual número está livre. Devolver o recurso criado com o `id` é o jeito de contar ao cliente como encontrar aquele livro depois.

**c)** A requisição 5 removeu o livro 4. A 6 pediu algo que não existe mais. O `404` não diz "nunca existiu", diz "não existe agora".

**d)** Qualquer causa do lado da API: o banco de dados fora do ar, um bug introduzido numa atualização, falta de memória no servidor. Quem precisa agir é quem mantém a API; o cliente não fez nada de errado, tanto que a mesma requisição funcionou antes.

**e)** Não. `204 No Content` significa justamente "deu certo, e não há nada para devolver". Depois de apagar, não existe livro para mostrar.
