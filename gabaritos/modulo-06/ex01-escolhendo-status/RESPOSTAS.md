# Respostas — Exercício 01 do módulo 06

| # | Situação | Status | Atalho (ou "Spring") |
| --- | --- | --- | --- |
| 1 | `GET /livros/3`, existe | `200 OK` | `ResponseEntity.ok(livro)` |
| 2 | `GET /livros/30`, não existe | `404 Not Found` | `ResponseEntity.notFound().build()` |
| 3 | `POST /livros` válido | `201 Created` + `Location` | `ResponseEntity.created(uri).body(salvo)` |
| 4 | `POST /livros` com título vazio | `400 Bad Request` | `ResponseEntity.badRequest().body("Erro: ...")` |
| 5 | `DELETE /livros/3`, existe | `204 No Content` | `ResponseEntity.noContent().build()` |
| 6 | O mesmo `DELETE` de novo | `404 Not Found` | `ResponseEntity.notFound().build()` |
| 7 | `GET /livros` sem nenhum livro | `200 OK` com `[]` | devolver a lista direto (ou `ResponseEntity.ok(lista)`) |
| 8 | `POST` sem `Content-Type` | `415 Unsupported Media Type` | Spring |
| 9 | `DELETE /livros`, sem id | `405 Method Not Allowed` | Spring |
| 10 | `GET /livros/abc` | `400 Bad Request` | Spring |
| 11 | `"paginas": "muitas"` | `400 Bad Request` | Spring |
| 12 | Banco fora do ar | `500 Internal Server Error` | Spring |

**a)** Não. Nas situações 8 a 11, o Spring recusa a requisição antes de chamar o método: ele não conseguiu escolher o método (9), ler o corpo (8, 11) ou converter o valor do caminho (10). Na 12, o método é chamado, mas a exceção do banco sobe sem ninguém tratar. Em todas, a explicação está no terminal da API, não no seu código.

**b)** Porque o recurso pedido é a coleção `/livros`, e ela existe: só está vazia. Uma lista vazia é uma resposta válida ("não há livros"), e o cliente consegue tratá-la sem nenhum caso especial. `404` diria que o endereço `/livros` não existe.

**c)** Não está errado: `200` com uma mensagem também diz "deu certo". O `204` é mais preciso, porque depois de apagar não existe mais nada para mostrar, e a mensagem "Livro removido" não acrescenta informação que o status já não tenha dado.

**d)** O aplicativo confia no status para decidir o que fazer. Com `200`, ele vai tentar ler um livro no corpo, não vai achar os campos esperados (`titulo`, `paginas`) e vai mostrar uma tela vazia ou quebrar. Para descobrir o erro, ele teria que abrir o corpo de toda resposta e procurar um campo `"erro"`, uma convenção que só essa API tem.
