# Glossário de MVC e APIs

Termos usados nos módulos, explicados em linguagem simples e com um exemplo mínimo. Use este arquivo como consulta rápida sempre que um nome aparecer e você não lembrar o que significa.

> Glossário em construção: os verbetes entram junto com o módulo que os apresenta.

## Arquitetura

A forma como um sistema é dividido em partes e como essas partes conversam. Não é sobre qual linguagem usar, e sim sobre **quem é responsável pelo quê**.

## Responsabilidade

Aquilo que uma parte do sistema faz, e que só ela deveria fazer. Quando duas classes fazem a mesma coisa, ou uma classe faz tudo, as responsabilidades estão misturadas.

## MVC (Model-View-Controller)

Arquitetura que divide o sistema em três papéis:

- **Model**: os dados e o acesso a eles.
- **View**: a forma como os dados são apresentados a quem pediu.
- **Controller**: recebe o pedido, aciona o Model e devolve a View.

## API

Um programa feito para ser usado por outros programas, não por pessoas diretamente. Um aplicativo de celular, um site em React ou outro sistema mandam pedidos para a API e recebem dados de volta.

## REST

Um estilo de API que organiza tudo em torno de **recursos** (produtos, músicas, alunos), cada um com seu endereço, e usa os verbos do HTTP para dizer o que fazer com eles.

## Recurso

A "coisa" que a API gerencia. Em `/produtos/3`, o recurso é o produto de id 3.

## Endpoint (ou rota)

A combinação de um verbo HTTP com um endereço. `GET /produtos` e `POST /produtos` são dois endpoints diferentes no mesmo endereço.

## Requisição (request)

O pedido que o cliente manda para a API: verbo, endereço, cabeçalhos e, às vezes, um corpo em JSON.

## Resposta (response)

O que a API devolve: um código de status e, quase sempre, um corpo em JSON.

## Verbos HTTP

| Verbo | Uso nesta trilha |
| --- | --- |
| `GET` | Buscar dados, sem alterar nada |
| `POST` | Criar um recurso novo |
| `PUT` | Substituir um recurso inteiro |
| `PATCH` | Alterar parte de um recurso |
| `DELETE` | Remover um recurso |

## Código de status

O número que resume como foi a requisição. Os que mais aparecem na trilha:

| Código | Significado |
| --- | --- |
| `200 OK` | Deu certo, e tem dados na resposta |
| `201 Created` | Criou um recurso novo |
| `204 No Content` | Deu certo, e não há nada para devolver |
| `400 Bad Request` | O cliente mandou algo errado |
| `404 Not Found` | O recurso pedido não existe |
| `500 Internal Server Error` | O erro foi da API, não do cliente |

## JSON

O formato de texto usado para trocar dados entre cliente e API.

```json
{
  "id": 1,
  "nome": "Teclado",
  "preco": 150.0
}
```

## Serialização

Transformar um objeto Java em JSON (na resposta). O caminho contrário, JSON para objeto (na requisição), é a **desserialização**. O Spring faz as duas automaticamente.

## Spring Boot

Framework que monta uma aplicação Java já pronta para rodar como servidor web. Você escreve as classes com as anotações certas, e ele cuida de receber as requisições e chamar o método correto.

## Anotação

A marcação com `@` em cima de uma classe, método ou atributo. Ela não executa nada sozinha: é uma etiqueta que o Spring lê para saber o que fazer com aquela parte do código.

```java
@RestController   // "esta classe responde requisições"
public class ProdutoController { }
```
