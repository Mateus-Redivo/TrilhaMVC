# Módulo 01 — Por que arquitetura importa?

Antes de aprender **como** organizar uma API em MVC, você merece saber **por que** alguém se dá esse trabalho. Este módulo apresenta a mesma API escrita de dois jeitos e deixa você tirar as conclusões.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Explicar o que dá errado quando uma única classe faz tudo numa API
- [ ] Definir "responsabilidade" e reconhecer quando duas estão misturadas
- [ ] Nomear os três papéis do MVC e dizer, em uma frase, o que cada um faz
- [ ] Apontar, num código dado, qual trecho pertence a qual papel

## Pré-requisitos

[Módulo 00](../modulo-00-preparacao/) concluído: você sobe uma API e faz requisições sem sofrimento.

## O experimento: uma API, duas organizações

Na pasta [exemplo/](exemplo/) há duas versões de uma API de loja. As duas fazem **exatamente a mesma coisa**: cadastrar, listar e buscar produtos, recusando nome vazio e preço negativo, e mostrando o preço com desconto no Pix.

| Pasta | Organização | Característica |
| --- | --- | --- |
| `versao-tudo-junto/` | Uma classe só | `LojaController` guarda os dados, valida, monta a resposta e atende as rotas |
| `versao-mvc/` | Três papéis separados | `Produto`, `ProdutoRepository` e `ProdutoController`, cada um no seu pacote |

Rode as duas (uma de cada vez, lembra do módulo 00?) e use o mesmo `requisicoes.http` em ambas:

```bash
cd exemplo/versao-tudo-junto
mvn spring-boot:run
# Ctrl + C para parar, depois:
cd ../versao-mvc
mvn spring-boot:run
```

As respostas são iguais. Para quem usa a API, não há diferença nenhuma. A diferença é toda para **quem mantém** a API.

### Lendo a versão tudo junto

Abra [LojaController.java](exemplo/versao-tudo-junto/src/main/java/com/trilhamvc/loja/LojaController.java). Repare:

- Não existe uma classe `Produto`. Um produto é um `Map` com as chaves `"id"`, `"nome"` e `"preco"` digitadas como texto.
- A lista que guarda os dados, a validação, o cálculo do Pix e as rotas estão todos no mesmo arquivo.
- Funciona bem! Com três rotas, dá para ler tudo de uma vez.

Agora os testes mentais que mudam tudo:

1. **O professor pede para guardar os produtos num banco de dados em vez da lista.** Quantos métodos você precisa mexer? (Resposta: todos. Cada um mexe na lista diretamente.)
2. **Um colega digita `p.get("prço")` num método novo.** O compilador avisa? (Não. O erro só aparece quando alguém fizer a requisição.)
3. **A loja ganha categorias, clientes e pedidos.** Vão para a mesma classe? Com 30 rotas, onde fica a regra do Pix?

### Lendo a versão MVC

Abra os três arquivos de [versao-mvc/](exemplo/versao-mvc/src/main/java/com/trilhamvc/loja/). A mudança de mentalidade:

- [Produto.java](exemplo/versao-mvc/src/main/java/com/trilhamvc/loja/model/Produto.java) diz **o que é** um produto. O Pix virou um método do próprio produto.
- [ProdutoRepository.java](exemplo/versao-mvc/src/main/java/com/trilhamvc/loja/repository/ProdutoRepository.java) é o **único** lugar que sabe onde os produtos ficam guardados.
- [ProdutoController.java](exemplo/versao-mvc/src/main/java/com/trilhamvc/loja/controller/ProdutoController.java) só **recebe** a requisição, **pede** ao Repository e **devolve** a resposta.

Refaça os testes mentais. Trocar a lista por um banco? Só o `ProdutoRepository` muda, e o Controller nem fica sabendo. Erro de digitação em `getPreço()`? O compilador recusa na hora.

Experimente: prove o teste mental 2 de verdade. Na versão tudo junto, no método que calcula o Pix, troque `p.get("preco")` por `p.get("prco")`, suba a API e cadastre um produto. O projeto compilou? Que status a requisição devolveu, e o que o terminal mostra? Depois faça o mesmo erro na versão MVC: no `Produto`, troque `preco * 0.9` por `prco * 0.9` e tente subir. Em qual das duas versões você descobriu o erro antes de algum cliente descobrir?

```mermaid
flowchart TD
    subgraph ANTES ["Tudo junto"]
        direction LR
        R1["Requisição"] --> L["LojaController<br>rotas + validação +<br>lista + formato + Pix"]
        L --> S1["Resposta"]
    end
    subgraph DEPOIS ["MVC"]
        direction LR
        R2["Requisição"] --> C["Controller<br>recebe e responde"]
        C --> RP["Repository<br>guarda e busca"]
        RP --> P["Produto<br>o que é um produto"]
        C --> S2["Resposta<br>(o JSON é a View)"]
    end
    ANTES ~~~ DEPOIS
```

## Responsabilidade: a palavra central da trilha

**Responsabilidade** é aquilo que uma parte do sistema faz e que só ela deveria fazer. A pergunta que guia toda arquitetura é simples:

> Se isto precisar mudar, quantos lugares eu tenho que abrir?

Na versão tudo junto, a resposta é quase sempre "a classe inteira". Na versão MVC, a resposta é quase sempre "um arquivo".

## Os três papéis do MVC numa API

| Papel | Pergunta que responde | Na versão MVC |
| --- | --- | --- |
| **Model** | Quais são os dados e onde eles ficam? | `Produto` e `ProdutoRepository` |
| **View** | Em que formato os dados chegam a quem pediu? | O JSON que o Spring monta a partir do `Produto` |
| **Controller** | Qual pedido chegou e o que responder? | `ProdutoController` |

Se você já viu MVC em sites com páginas HTML, pode estranhar a View "invisível". Numa API não existe tela: quem pede os dados é outro programa (um app, um site em React), e **a tela é problema dele**. A View da API é o formato da resposta. O [módulo 07](../modulo-07-a-view-numa-api/) é todo sobre ela.

Repare também no que a versão MVC **ainda** não resolveu: a validação continua dentro do Controller. Isso é de propósito. Cada módulo move uma responsabilidade para o lugar certo, e o [módulo 14](../modulo-14-limites-do-controller/) mostra o que sobra quando o MVC já não dá conta sozinho.

## Exercícios

1. [EXERCICIO-01-onde-mexer.md](exercicios/EXERCICIO-01-onde-mexer.md) (fixação): localizar onde cada mudança acontece nas duas versões.
2. [EXERCICIO-02-classificando-linhas.md](exercicios/EXERCICIO-02-classificando-linhas.md) (aplicação): classificar trechos de código em Model, View ou Controller.
3. [EXERCICIO-03-separando-a-playlist.md](exercicios/EXERCICIO-03-separando-a-playlist.md) (desafio): transformar uma API tudo junto em MVC.

## Auto-avaliação

- [ ] Rodei as duas versões e confirmei que as respostas são iguais
- [ ] Sei explicar por que a versão tudo junto "funciona, mas"
- [ ] Sei dizer o que é responsabilidade usando a pergunta "quantos lugares eu abro?"
- [ ] Sei dizer qual é a View numa API, e por que ela não é uma tela
- [ ] Sei apontar em qual classe mora cada papel na versão MVC

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| Achar que a versão tudo junto está "errada" | Ela funciona. O problema aparece quando o sistema cresce ou muda, não no primeiro dia |
| Achar que MVC é "ter três pastas" | As pastas são só a consequência. MVC é cada classe ter uma responsabilidade clara |
| Procurar o arquivo da View | Numa API, a View é o JSON montado a partir do Model. Não há um arquivo para ela |
| Rodar as duas versões ao mesmo tempo | As duas usam a porta 8080. Pare uma antes de subir a outra |
| `Map` com chave digitada errado e nenhum erro de compilação | É exatamente o problema que uma classe de Model resolve |

---

Anterior: [Módulo 00](../modulo-00-preparacao/) | Próximo: [Módulo 02 — Separação de responsabilidades](../modulo-02-separacao-de-responsabilidades/)
