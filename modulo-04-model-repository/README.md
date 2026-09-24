# Módulo 04 — Model: Repository e Spring Data

No módulo 03 a tabela nasceu, mas a API continuou gravando numa lista. Falta a outra metade do Model: um Repository que fale com o banco. Escrever isso à mão, com SQL e conversão de linha para objeto, daria muito trabalho para cada entidade. O Spring Data faz esse trabalho por você, a partir de uma interface de uma linha.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Criar um Repository estendendo `JpaRepository`
- [ ] Usar `findAll`, `findById`, `save`, `deleteById`, `existsById` e `count`
- [ ] Explicar por que uma interface sem implementação funciona
- [ ] Comparar o Repository escrito à mão com o gerado pelo Spring Data
- [ ] Carregar dados iniciais com `data.sql` e explicar a ordem da inicialização

## Pré-requisitos

[Módulo 03](../modulo-03-model-entidade/) concluído: o `Produto` já é uma entidade e você sabe abrir a tabela no console do H2.

## Conceito

### O Repository do módulo 03 lado a lado com o `JpaRepository`

Quanto código custa guardar produtos? No módulo 03, o `ProdutoRepository` tinha umas 30 linhas, e só sabia guardar numa lista. Para gravar no banco, cada método ganharia SQL e a conversão de cada linha em objeto. E tudo isso se repetiria para `Cliente`, `Pedido`, `Categoria`...

Compare as duas versões:

```java
// Módulo 03: escrito à mão, grava numa lista
@Repository
public class ProdutoRepository {
    private final List<Produto> produtos = new ArrayList<>();
    private long proximoId = 1;

    public List<Produto> listarTodos() { return produtos; }

    public Produto buscarPorId(long id) {
        for (Produto p : produtos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public Produto salvar(Produto produto) {
        produto.setId(proximoId++);
        produtos.add(produto);
        return produto;
    }
}
```

```java
// Módulo 04: grava no banco
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
```

A segunda versão faz **mais** que a primeira: busca, salva, conta, apaga, verifica se existe, e tudo no banco de verdade.

### Interface sem implementação: quem escreve o código?

Uma interface só declara métodos; alguém precisa implementá-los. Quem? O Spring, na inicialização. Pense num restaurante com cardápio fixo: você não entrega a receita, só pede "o prato 3", e a cozinha já sabe fazer. O `JpaRepository` é o cardápio, e o Spring Data é a cozinha.

O diagrama mostra o que acontece quando a API sobe:

```mermaid
sequenceDiagram
    participant SD as Spring Data
    participant I as ProdutoRepository (interface)
    participant PC as ProdutoController
    SD->>I: encontra a interface que estende JpaRepository
    SD->>SD: gera uma classe que implementa a interface
    SD->>PC: entrega um objeto dessa classe no construtor
    PC->>SD: repository.findAll()
    SD-->>PC: List com os produtos lidos do banco
```

O Controller nunca sabe que a classe foi gerada: ele só conhece a interface. É a regra das setas do [módulo 02 — Separação de responsabilidades](../modulo-02-separacao-de-responsabilidades/) funcionando, porque trocar a lista pelo banco não exigiu mudar nada além do Repository e dos nomes dos métodos.

Repare também que a interface **não tem `@Repository`**. O Spring Data reconhece sozinho qualquer interface que estenda `JpaRepository`. Colocar a anotação não quebra nada, só é desnecessário.

### Os métodos que já vêm prontos

| Método | O que faz | SQL aproximado | Devolve |
| --- | --- | --- | --- |
| `findAll()` | Busca todos | `select ... from produto` | `List<Produto>` (vazia se não houver nenhum) |
| `findById(id)` | Busca pelo id | `select ... where id = ?` | `Optional<Produto>` |
| `save(produto)` | Insere ou atualiza | `insert ...` ou `update ...` | o produto salvo, **com o id** preenchido |
| `deleteById(id)` | Apaga pelo id | `delete from produto where id = ?` | nada (`void`) |
| `existsById(id)` | Verifica se existe | uma consulta que conta ou testa a existência | `boolean` |
| `count()` | Conta as linhas | `select count(*) from produto` | `long` |

Com o `show-sql` ligado, o SQL real de cada chamada aparece no log. Vale olhar.

**Regra de ouro: `save` insere quando o id é `null` e atualiza quando o id já existe no banco.**

É por isso que o `cadastrar` do exemplo faz `produto.setId(null)` antes de salvar. Sem essa linha, um cliente que mandasse `"id": 1` no JSON sobrescreveria o Teclado em vez de cadastrar um produto novo.

O `findById` devolve um `Optional`, algo novo. Pense nele como uma **caixa que pode estar vazia**: se o produto existe, ele está dentro; se não existe, a caixa vem vazia, em vez de vir `null`. O [módulo 08 — Create e Read](../modulo-08-create-e-read/) mostra tudo o que dá para fazer com essa caixa. Por enquanto, basta um método dela:

```java
Produto produto = repository.findById(id).orElse(null);   // o produto, ou null se a caixa estiver vazia
```

### Os tipos genéricos `<Produto, Long>`

Você já usa um tipo genérico toda vez que escreve `List<Produto>`: o que vai entre `< >` diz ao Java com qual tipo a lista trabalha. O `JpaRepository` recebe dois:

| Posição | Valor no exemplo | Significado |
| --- | --- | --- |
| 1º | `Produto` | a entidade que este Repository guarda |
| 2º | `Long` | o tipo do atributo marcado com `@Id` |

Com isso, o `findAll()` devolve `List<Produto>`, e o `findById` só aceita um `Long`. Por essa razão o `@PathVariable` do Controller virou `Long id` (com maiúscula): o mesmo tipo do id. Se os genéricos não baterem com a entidade, o compilador avisa antes de a API subir.

### Carga inicial de dados para testar

Com o banco em memória, a API sempre sobe vazia. Para ter produtos logo de cara, o arquivo `src/main/resources/data.sql` guarda comandos SQL que o Spring roda na inicialização:

```sql
INSERT INTO produto (nome, preco) VALUES ('Teclado', 150.0);
INSERT INTO produto (nome, preco) VALUES ('Mouse', 80.0);
INSERT INTO produto (nome, preco) VALUES ('Monitor', 900.0);
```

Existe só um problema de ordem. Por padrão, o Spring roda o `data.sql` **antes** de o Hibernate criar as tabelas, e o `INSERT` falha porque a tabela `produto` ainda não existe. A linha nova do `application.properties` inverte a ordem:

```properties
spring.jpa.defer-datasource-initialization=true
```

"Defer" quer dizer adiar: o `data.sql` espera o Hibernate terminar. A sequência fica assim:

```mermaid
flowchart LR
    A["API sobe"] --> B["Hibernate cria a tabela produto"]
    B --> C["Spring roda o data.sql"]
    C --> D["API pronta, com os ids 1, 2 e 3"]
```

Os `INSERT` não informam o `id`: o banco numera sozinho, e o próximo `POST` recebe o 4.

## Exemplo guiado

O [exemplo/](exemplo/) é a loja do módulo 03 com o Repository ligado ao banco:

- [ProdutoRepository.java](exemplo/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java): a interface de uma linha.
- [ProdutoController.java](exemplo/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java): usa `findAll`, `findById`, `save` e `count`, e ganhou a rota `GET /produtos/quantidade`.
- [Produto.java](exemplo/src/main/java/com/trilhamvc/loja/model/Produto.java): a mesma entidade do módulo 03.
- [data.sql](exemplo/src/main/resources/data.sql): os três produtos iniciais.
- [application.properties](exemplo/src/main/resources/application.properties): ganhou a linha do `defer`.
- [requisicoes.http](exemplo/requisicoes.http): as requisições para testar.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Abra o `ProdutoRepository` e confira: não sobrou nenhuma lista, nenhum laço, nenhum `@Repository`.
2. Abra o `ProdutoController` e compare com o do módulo 03. Mudaram os nomes dos métodos, o `Long id` e a linha `produto.setId(null)`.
3. Suba a API. No log, procure o `create table produto`. Os `INSERT` do `data.sql` não aparecem ali (quem roda o arquivo é o Spring, não o Hibernate), mas o resultado aparece no primeiro `GET`.
4. Rode o `requisicoes.http` de cima para baixo. A lista já começa com três produtos, e o primeiro `POST` recebe o id 4.
5. No console do H2 (`jdbc:h2:mem:loja`), rode `SELECT * FROM PRODUTO;`. Agora a tabela tem tudo o que a API cadastrou: as duas metades do Model estão ligadas.

> **Cheiro de código.** O `buscar` desembrulha o `Optional` com `orElse(null)` e depois testa o `null` com um `if`. Funciona, mas volta a usar justamente o `null` que o `Optional` existe para evitar. O [módulo 08 — Create e Read](../modulo-08-create-e-read/) mostra a forma idiomática.

Experimente: cadastre dois produtos, pare a API e suba de novo. Faça `GET /produtos`: o que sobrou, e por quê? Depois troque `JpaRepository<Produto, Long>` por `JpaRepository<Produto, String>` e tente subir a API. Leia a mensagem de erro e descubra o motivo antes de ler "Erros comuns". Por último, desfaça a troca e, no `Produto`, substitua o construtor vazio por um `Produto(String nome, Double preco)`. A API sobe e o `POST` até funciona, mas o `GET /produtos` responde `500`. Procure no terminal a linha que explica, e lembre da seção do construtor vazio no módulo 03.

## Exercícios

1. [EXERCICIO-01-trocando-o-repository.md](exercicios/EXERCICIO-01-trocando-o-repository.md) (fixação): substituir o Repository em memória da biblioteca do módulo 02 pelo Spring Data.
2. [EXERCICIO-02-explorando-metodos.md](exercicios/EXERCICIO-02-explorando-metodos.md) (aplicação): usar cada método pronto numa rota e ler o SQL que ele gera.
3. [EXERCICIO-03-playlist-persistente.md](exercicios/EXERCICIO-03-playlist-persistente.md) (desafio): levar a playlist do módulo 01 para o banco, com `data.sql`.

## Auto-avaliação

- [ ] Sei explicar quem implementa uma interface que estende `JpaRepository`
- [ ] Sei dizer o que cada método pronto faz e o que ele devolve
- [ ] Sei explicar quando o `save` insere e quando ele atualiza
- [ ] Sei o que significa cada tipo em `JpaRepository<Produto, Long>`
- [ ] Sei explicar por que o `data.sql` precisa do `defer-datasource-initialization`
- [ ] Vi os produtos cadastrados pela API no console do H2

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| `Failed to execute SQL script statement #1 of class path resource [data.sql]` ... `Table "PRODUTO" not found (this database is empty)` | O `data.sql` rodou antes de a tabela existir. Falta `spring.jpa.defer-datasource-initialization=true` |
| `Not a managed type: class com.trilhamvc.loja.model.Produto` | O `Produto` perdeu o `@Entity`. O Spring Data não gera Repository para uma classe que não é entidade |
| `incompatible types: java.lang.Long cannot be converted to java.lang.String` | O segundo tipo do `JpaRepository` não é o tipo do `@Id`. O compilador pegou o erro na chamada `findById(id)` |
| `GET` responde `500` e o terminal mostra `No default constructor for entity 'com.trilhamvc.loja.model.Produto'` | A entidade ficou sem o construtor vazio. Agora que o Hibernate lê do banco, ele precisa criar o objeto vazio antes de preenchê-lo. O `POST` pode até funcionar, porque o Jackson consegue usar o outro construtor |
| Os produtos cadastrados pela API sumiram ao reiniciar | O H2 está em memória: tudo se perde quando a API para. Só voltam os do `data.sql`, que roda a cada inicialização |
| `Unique index or primary key violation` no primeiro `POST` | O `data.sql` informou os ids à mão (`INSERT INTO produto (id, ...) VALUES (1, ...)`). O banco não avança a própria numeração e tenta dar o id 1 de novo. Deixe o id de fora dos `INSERT` |

---

Anterior: [Módulo 03](../modulo-03-model-entidade/) | Próximo: [Módulo 05 — Controller: rotas e verbos HTTP](../modulo-05-controller-rotas/)
