# Introdução — A trilha em linguagem simples

API, HTTP, JSON, status, Controller, Repository, JPA: a trilha usa muitas palavras técnicas, e cada módulo explica as suas na hora certa. Mas é mais fácil aprender uma palavra nova quando você já sabe, por alto, o que ela quer dizer. Esta introdução conta a trilha inteira como uma história do dia a dia, com uma analogia para cada ideia, antes de qualquer código. Não precisa instalar nada. Leia com calma e volte aqui sempre que um termo dos módulos parecer estranho.

## Objetivos de aprendizagem

Ao final desta introdução você será capaz de:

- [ ] Explicar com suas palavras o que é uma API, uma requisição e uma resposta
- [ ] Associar cada verbo HTTP e cada status principal a uma situação do dia a dia
- [ ] Dizer o papel do Model, da View e do Controller usando uma analogia
- [ ] Reconhecer, pelo nome, as peças que a trilha usa (Spring Boot, banco de dados, Repository)

## Pré-requisitos

Nenhum além da vontade de ler. Programação orientada a objetos em Java (classes, objetos, métodos) ajuda a entender as comparações, mas não é obrigatória para esta parte.

## Conceito

### A história inteira num restaurante

Imagine um restaurante. Você senta, olha o cardápio e faz um pedido ao garçom. O garçom leva o pedido à cozinha. A cozinha segue a receita, pega os ingredientes na despensa, prepara o prato, e o garçom traz o prato arrumado até a sua mesa. Se o prato acabou, o garçom volta e avisa.

Guarde essa cena: quase tudo o que a trilha ensina cabe nela. O diagrama liga cada personagem do restaurante à peça de software que ele representa.

```mermaid
flowchart LR
    Cliente["Você, na mesa<br>(o CLIENTE: um app, um site, o Postman)"] -- "pedido" --> Garcom["Garçom<br>(o CONTROLLER)"]
    Garcom -- "busca e guarda" --> Despensa["Despensa e estoquista<br>(o REPOSITORY e o BANCO DE DADOS)"]
    Despensa -- "ingredientes seguindo a receita" --> Garcom
    Garcom -- "prato arrumado na bandeja<br>(a VIEW: o JSON)" --> Cliente
```

Repare que cada personagem tem **uma** função: você não entra na despensa, o estoquista não atende mesa, o garçom não guarda ingredientes no bolso. Essa divisão de funções é a ideia central da trilha, e ela tem nome: **arquitetura**.

| No restaurante | Na trilha | Onde você aprende |
| --- | --- | --- |
| Você, que faz o pedido | O **cliente**: quem usa a API (um app de celular, um site, você testando) | Módulo 00 |
| O cardápio | A **API**: a lista do que pode ser pedido e como pedir | Módulo 00 |
| O pedido anotado no bloquinho | A **requisição** | Módulo 06 |
| O prato que volta, ou o aviso "acabou" | A **resposta**, com um **status** | Módulo 06 |
| A ficha técnica de cada prato | A **entidade**: o que é um produto, um aluno, um chamado | Módulo 03 |
| O estoquista, que sabe onde cada coisa está | O **Repository** | Módulo 04 |
| A despensa | O **banco de dados** | Módulos 03 e 04 |
| O garçom | O **Controller** | Módulos 05 e 06 |
| A arrumação do prato na bandeja | A **View**: a forma como os dados saem (o JSON) | Módulo 07 |
| O restaurante inteiro montado e funcionando | O **Spring Boot** | Módulo 00 |

### Cliente e servidor: quem pede e quem atende

Todo sistema desta trilha tem dois lados. Pense num aplicativo de delivery: o app no seu celular pede, e um computador da empresa, em algum lugar, recebe o pedido e responde. O lado que pede é o **cliente**; o lado que atende é o **servidor**.

| | Cliente | Servidor |
| --- | --- | --- |
| No restaurante | Você, na mesa | A equipe do restaurante |
| O que faz | Pede e mostra o resultado | Recebe, processa e responde |
| Exemplos | Um app, um site, o Postman, o arquivo `requisicoes.http` | A API que você vai construir |
| Quem começa a conversa | Sempre ele | Nunca: só responde |

Nesta trilha você constrói o **servidor**. O cliente, nos testes, é você mesmo, mandando pedidos pelo `requisicoes.http`.

### API: o cardápio do sistema

Você não entra na cozinha para pegar a comida: pede pelo cardápio, e o cardápio diz o que existe e como pedir. Uma **API** (*Application Programming Interface*, interface de programação de aplicações) é o cardápio de um sistema: a lista de pedidos que ele aceita e o formato de cada um. Quem usa a API não precisa saber como o sistema funciona por dentro, do mesmo jeito que você não precisa saber como o fogão da cozinha funciona.

| | Site | API |
| --- | --- | --- |
| Quem usa | Uma pessoa, olhando a tela | Um programa (outro sistema, um app) |
| O que devolve | Uma página pronta, com cores e botões | Só os dados, sem aparência |
| Analogia | O prato servido na mesa, decorado | A marmita: a comida, sem a louça bonita |

Muitos sites que você usa são, por trás, um app ou uma página que conversa com uma API. A trilha constrói só a API.

### HTTP: a língua dos pedidos

Para o garçom entender o pedido, os dois precisam falar a mesma língua. Na internet, essa língua se chama **HTTP**. Um pedido HTTP é como uma carta com envelope:

| Na carta | No HTTP | Exemplo |
| --- | --- | --- |
| O endereço no envelope | A **URL** (o endereço do recurso) | `http://localhost:8080/produtos/3` |
| O tipo de pedido ("quero consultar", "quero cadastrar") | O **verbo** (ou método) | `GET`, `POST` |
| Etiquetas no envelope ("frágil", "urgente") | Os **cabeçalhos** | `Content-Type: application/json` |
| A carta dentro do envelope | O **corpo** (*body*): os dados enviados | `{ "nome": "Teclado" }` |

Nem todo pedido tem carta dentro. "Me mostre o produto 3" só precisa do envelope (endereço e verbo). "Cadastre este produto" precisa da carta, com os dados do produto.

### Os verbos: o que você quer fazer

Pense na agenda de contatos do seu celular. Você pode olhar um contato, criar um novo, reescrever a ficha inteira, corrigir só o telefone ou apagar. O HTTP tem um verbo para cada uma dessas ações:

| Verbo | Na agenda do celular | Na API | Módulo |
| --- | --- | --- | --- |
| `GET` | Abrir e olhar um contato (ou a lista) | Consultar | 05, 08 |
| `POST` | Criar um contato novo | Cadastrar | 06, 08 |
| `PUT` | Apagar a ficha e escrever tudo de novo | Substituir o recurso inteiro | 09 |
| `PATCH` | Corrigir só o telefone | Alterar uma parte | 09 |
| `DELETE` | Apagar o contato | Remover | 06, 09 |

O verbo diz **o que** fazer; a URL diz **com quem**. Por isso as rotas da trilha não têm verbo no nome: é `DELETE /produtos/3`, e nunca `GET /apagarProduto/3`.

### Status: a resposta do garçom em um número

Quando o garçom volta, a primeira coisa que ele diz já resume o que aconteceu: "aqui está", "acabou", "não entendi". No HTTP, essa primeira frase é um número de três dígitos, o **status**. O primeiro dígito diz de quem é a vez: `2` deu certo, `4` o cliente precisa mudar algo no pedido, `5` o problema foi do servidor.

| Status | O garçom diria | Na API |
| --- | --- | --- |
| `200` | "Aqui está o seu pedido." | Deu certo e há algo para entregar |
| `201` | "Anotado! Seu pedido é o número 9." | Um recurso novo foi criado |
| `204` | "Pronto, já tirei o prato da mesa." | Deu certo e não há nada para entregar |
| `400` | "Não entendi o seu pedido, está faltando o ponto da carne." | A requisição veio errada ou incompleta |
| `404` | "Esse prato não existe no cardápio." | O recurso pedido não existe |
| `405` | "Isso aqui não se pede desse jeito." | A rota existe, mas não aceita esse verbo |
| `409` | "Essa mesa já está reservada em outro nome." | O pedido conflita com algo que já existe |
| `500` | "A cozinha pegou fogo, desculpe." | Um erro inesperado do lado do servidor |

Uma lista vazia não é erro: "hoje não temos sobremesas" é uma resposta `200` com a lista vazia, e não `404`.

### JSON: o formulário preenchido

O garçom não traz o pedido em frases soltas: ele usa um formulário com campos. Na API, os dados viajam num formato de formulário chamado **JSON** (*JavaScript Object Notation*): nomes de campos entre aspas, dois-pontos e o valor.

```json
{ "id": 3, "nome": "Teclado", "preco": 150.0 }
```

Se você já conhece objetos em Java, o JSON é o mesmo objeto escrito em texto, para poder viajar pela rede:

| Em Java | Em JSON |
| --- | --- |
| Um objeto `Produto` | Um par de chaves `{ }` |
| O atributo `nome` com o valor `"Teclado"` | `"nome": "Teclado"` |
| Uma `List<Produto>` | Colchetes com vários objetos: `[ {...}, {...} ]` |
| `null` | `null` |

Quem faz a conversão de objeto para JSON e de volta é uma biblioteca chamada **Jackson**. Você quase nunca a chama diretamente: ela trabalha sozinha, e o módulo 07 mostra como controlar o que ela mostra.

### MVC: três funções, três pacotes

Agora a ideia que dá nome à trilha. Imagine o mesmo restaurante sem divisão de funções: o garçom anota o pedido, cozinha, lava a louça e guarda os ingredientes no bolso do avental. Funciona no primeiro dia. No terceiro, ninguém sabe onde está o sal. O módulo 01 mostra esse problema em código.

O **MVC** (*Model-View-Controller*) divide o sistema em três funções:

| Parte | Em uma frase | No restaurante | Pacote no projeto |
| --- | --- | --- | --- |
| **Model** | Os dados do sistema e o acesso a eles | As fichas técnicas dos pratos, o estoquista e a despensa | `model` e `repository` |
| **View** | A forma como os dados chegam a quem pediu | A arrumação do prato na bandeja | numa API, o próprio JSON |
| **Controller** | Recebe o pedido, aciona o Model e devolve a resposta | O garçom | `controller` |

Separar tem um motivo prático: quando algo muda, você sabe onde mexer. O preço mudou? É dado (Model). A forma de mostrar o preço mudou? É View. Surgiu um pedido novo no cardápio? É uma rota nova no Controller.

**Regra de ouro: cada parte do sistema tem uma função, e cada função mora numa parte só.**

### Spring Boot: o restaurante já montado

Abrir um restaurante do zero exige construir a cozinha, instalar o gás, comprar geladeira e fogão. Com o **Spring Boot**, você recebe o restaurante montado: a cozinha, o balcão e a porta de entrada já estão lá, e você só decide o cardápio e as receitas. Algumas peças que você vai ver:

| Peça | Analogia | Onde aparece |
| --- | --- | --- |
| **Java** | O idioma em que as receitas são escritas | Todo o código |
| **Spring Boot** | O restaurante já montado e funcionando | O projeto inteiro |
| **Maven** e o `pom.xml` | A lista de compras entregue ao fornecedor: você escreve o que precisa, ele traz | Módulo 00 |
| **Anotações** (`@RestController`, `@Entity`) | Crachás nas classes: "sou garçom", "sou uma ficha técnica" | Todos os módulos |
| **Injeção de dependência** | O gerente entrega a cada funcionário as ferramentas dele, em vez de cada um comprar a sua | Módulo 02 |
| **`application.properties`** | O painel de ajustes do restaurante (endereço, horário) | Módulo 03 |

### Banco de dados: o caderno que não se apaga

Guardar dados só na memória do programa é como escrever num quadro branco: prático, mas alguém apaga no fim da aula (quando a API para). Um **banco de dados** é o caderno: os dados ficam guardados, organizados em **tabelas**, parecidas com planilhas. Cada **linha** é um registro (um produto), e cada **coluna** é uma informação (o nome, o preço).

| No caderno | No banco | No Java |
| --- | --- | --- |
| Uma página com colunas | Uma tabela `produto` | A classe `Produto` (a entidade) |
| Uma linha da página | Um registro | Um objeto `Produto` |
| O título de uma coluna | Uma coluna `nome` | O atributo `nome` |

O banco fala uma língua própria, o **SQL**. Para você não precisar escrever SQL, entra um tradutor: o **Hibernate** (seguindo as regras de uma especificação chamada **JPA**). E, para você não precisar nem chamar o tradutor, o **Repository** faz o papel do estoquista: você pede "me traga o produto 3", e ele sabe buscar. A trilha usa um banco pequeno chamado **H2**, que roda dentro da própria API, sem instalação.

### Validação e erros: o porteiro e o balcão de reclamações

Dois personagens completam o restaurante. O **porteiro** confere quem entra: pedido sem nome, preço negativo, e-mail sem arroba ficam na porta. Na trilha, isso é a **validação** (módulo 11). E o **balcão de reclamações** recebe todo problema, de qualquer mesa, e responde sempre no mesmo formulário. Na trilha, isso é o **tratamento de erros** centralizado (módulo 12).

| Personagem | Pergunta que ele faz | Na trilha |
| --- | --- | --- |
| Porteiro | "Este pedido está completo e faz sentido?" | Validação com `@Valid` e anotações (módulo 11) |
| Balcão de reclamações | "Deu problema? Explico no formulário padrão." | O `GlobalExceptionHandler` (módulo 12) |

### Relacionamentos: as etiquetas que ligam as coisas

Numa loja, cada produto pertence a uma categoria ("Teclados e mouses", "Cabos"). Pense em pastas e documentos: cada documento está dentro de uma pasta, e uma pasta tem vários documentos. No banco, essa ligação se chama **relacionamento**, e é o assunto do módulo 13.

### Os limites: quando o garçom começa a cozinhar

Por fim, um aviso do que vem no fim da trilha. Com o tempo, o sistema recebe pedidos novos ("dê desconto em tal caso", "calcule o parcelamento"), e é tentador colocar tudo no Controller, como um garçom que começa a temperar os pratos no caminho até a mesa. O módulo 14 mostra por que isso vira um problema e aponta a solução, que é o assunto da próxima trilha.

## Exemplo guiado

Esta introdução não tem projeto para rodar, mas dá para ver uma API de verdade agora, só com o navegador. O **ViaCEP** é uma API pública e gratuita que devolve o endereço de um CEP.

1. Abra no navegador: `https://viacep.com.br/ws/01001000/json/`
2. O que apareceu é um **JSON**: a resposta da API. Ache os campos `logradouro`, `bairro` e `localidade`.
3. Olhe a URL que você digitou: `viacep.com.br` é o servidor, `/ws/01001000/json/` é a rota, e o `01001000` é o CEP pedido, dentro do caminho. O navegador fez um pedido `GET`.
4. Troque o CEP pelo da sua casa ou da sua escola e peça de novo.

Experimente: peça o CEP `99999999`, que não existe, e depois `abc`, que nem é um CEP. Compare as duas respostas. Uma delas volta como JSON e a outra como uma página de erro. Se você souber abrir as ferramentas de desenvolvedor do navegador (tecla F12, aba "Rede"), veja o **status** de cada uma. Uma delas responde `200` com `{"erro": "true"}`. Pela tabela de status desta introdução, qual status você esperaria para "esse CEP não existe"? Guarde a sua resposta: no módulo 12 você vai decidir isso na sua própria API.

## Exercícios

1. [EXERCICIO-01-o-restaurante.md](exercicios/EXERCICIO-01-o-restaurante.md) (fixação): ligar cada personagem do restaurante à peça do sistema.
2. [EXERCICIO-02-traduzindo-pedidos.md](exercicios/EXERCICIO-02-traduzindo-pedidos.md) (aplicação): transformar pedidos do dia a dia em verbo, rota e status.
3. [EXERCICIO-03-sua-propria-analogia.md](exercicios/EXERCICIO-03-sua-propria-analogia.md) (desafio): explicar o MVC para alguém de fora, com uma analogia sua.

## Auto-avaliação

- [ ] Sei explicar a diferença entre cliente e servidor com um exemplo que não seja o restaurante
- [ ] Sei dizer o que são a URL, o verbo, os cabeçalhos e o corpo de uma requisição
- [ ] Sei o que os status `200`, `201`, `400`, `404` e `500` querem dizer
- [ ] Sei ler um JSON simples e dizer quais são os campos e os valores
- [ ] Sei dizer, em uma frase cada, o papel do Model, da View e do Controller
- [ ] Abri a API do ViaCEP no navegador e reconheci a URL, a rota e o JSON

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| "API é um programa que eu instalo" | A API é o cardápio, não o restaurante: é o conjunto de pedidos que um sistema aceita. O programa que atende esses pedidos é o servidor |
| "Se deu erro, a API está quebrada" | Nem todo erro é defeito. Um `404` para um produto que não existe é a API funcionando certo e avisando o cliente. Só o `500` indica falha do servidor |
| "O JSON é uma linguagem de programação" | O JSON é só um formato de texto para dados, como um formulário. Ele não executa nada |
| "View é a tela do sistema" | Em sites, sim. Numa API, que não tem tela, a View é a forma dos dados na resposta: o JSON |
| "MVC é uma biblioteca que eu baixo" | O MVC é um jeito de organizar o código, uma decisão de arquitetura. O Spring ajuda a seguir esse jeito, mas quem organiza é você |

---

Próximo: [Módulo 00 — Preparação do ambiente](../modulo-00-preparacao/)
