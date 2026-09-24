# De → para das rotas da agenda

| Rota antiga | Rota nova | Convenções que a rota antiga violava |
| --- | --- | --- |
| `GET /getContatos` | `GET /contatos` | Verbo no caminho (`get`), camelCase |
| `GET /contato/{id}` | `GET /contatos/{id}` | Recurso no singular |
| `POST /cadastrarContato` | `POST /contatos` | Verbo no caminho, singular, camelCase |
| `GET /contato/deletar/{id}` | `DELETE /contatos/{id}` | `GET` alterando dados, verbo no caminho, singular. Também respondia `200` para id inexistente; agora é `404` |
| `GET /Contatos/Favoritos` | `GET /contatos/favoritos` | Letras maiúsculas |
| `GET /contatos/total_de_contatos` | `GET /contatos/quantidade` | `_` em vez de hífen, nome longo que repetia "contatos" |
| `POST /contatos/favoritar/{id}` | `PUT /contatos/{id}/favorito` | Verbo no caminho; hierarquia invertida (o favorito é do contato, então vem depois do id) |
| (não existia) | `DELETE /contatos/{id}/favorito` | Rota nova: desmarca o favorito |

O par `PUT`/`DELETE` em `/contatos/{id}/favorito` segue a ideia de APIs conhecidas, como a do GitHub para "dar estrela" num repositório: o favorito é um pequeno recurso que pode ser colocado ou tirado. Repetir o `PUT` não muda nada (o contato continua favorito), o que combina com o verbo. `PATCH /contatos/{id}` com `{"favorito": true}` no corpo também é uma resposta aceitável; o `PATCH` é assunto do módulo 09.

## Para pensar

Uma API de verdade não troca rotas de uma vez. O caminho comum é publicar as rotas novas, manter as antigas funcionando por um tempo avisando que vão sair, e só então removê-las. Outra saída é versionar a API (`/v1/...`, `/v2/...`).
