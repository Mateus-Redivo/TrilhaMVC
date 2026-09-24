# Diagnóstico da API de partida

| Requisição | Status atual | Corpo atual | Status certo |
| --- | --- | --- | --- |
| `GET /pets/1` | `200` | o Rex | `200` |
| `GET /pets/99` | `200` | vazio | `404` |
| `POST /pets` com um pet válido | `200` | o pet salvo | `201` + `Location` |
| `POST /pets` sem nome | `200` | `Erro: o nome e obrigatorio` | `400` |
| `POST /pets` com idade `-1` | `200` | `Erro: a idade nao pode ser negativa` | `400` |
| `DELETE /pets/1` | `200` | `Pet removido` | `204` |
| `DELETE /pets/99` | `200` | `Pet removido` (nada foi removido) | `404` |

Só uma das sete respostas estava certa. O `GET /pets/99` é o caso mais traiçoeiro: devolver `null` num método de `@RestController` gera um `200` com corpo vazio, e o cliente não tem como saber se o pet não existe ou se veio um pet "em branco".

## Para pensar

O `deleteById` do Spring Data só apaga se encontrar o registro; se não encontrar, não faz nada e não avisa. Quem usa a API recebia "Pet removido" para um id digitado errado e achava que tinha apagado o pet certo. O `existsById` antes do `deleteById` é o que torna o `404` possível.
