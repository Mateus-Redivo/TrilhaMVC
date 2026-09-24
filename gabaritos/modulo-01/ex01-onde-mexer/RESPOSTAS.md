# Respostas — Exercício 01 do módulo 01

| # | Pedido | Tudo junto: métodos | MVC: classes |
| --- | --- | --- | --- |
| 1 | Pix de 10% para 15% | `montarResposta` | `Produto` (`getPrecoPix`) |
| 2 | Guardar num banco | `listar`, `buscar`, `cadastrar` e os atributos da classe | `ProdutoRepository` |
| 3 | Nome com menos de 3 letras | `cadastrar` | `ProdutoController` |
| 4 | Atributo `estoque` | `cadastrar` (ler, validar e guardar o campo) | `Produto` (e `ProdutoController`, se houver validação) |
| 5 | `/produtos` vira `/itens` | as três anotações `@GetMapping`/`@PostMapping` | `ProdutoController`, uma linha só (`@RequestMapping`) |

**a)** O pedido 2. Na versão tudo junto, cada método mexe na lista diretamente, então a troca espalha pela classe inteira. Na versão MVC, o Controller só conversa com o Repository e nem sabe que a lista existe.

**b)** O pedido 3. A validação continua no Controller na versão MVC, então o trabalho é o mesmo nas duas: mexer em um método. Separar Model e Controller não resolveu a validação porque ela ainda não tem um lugar próprio. Isso muda no módulo 11.
