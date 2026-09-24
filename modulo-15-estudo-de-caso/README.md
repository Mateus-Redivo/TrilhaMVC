# Módulo 15 — Estudo de caso

Até aqui cada módulo mostrou uma peça por vez, sempre na mesma loja. No trabalho real é diferente: você chega num projeto que outra pessoa escreveu, com todas as peças ao mesmo tempo, e precisa entender antes de mexer. Este módulo treina exatamente isso com uma API completa de outro domínio, uma central de chamados de escola. É o maior exemplo da trilha e o último degrau antes do [módulo 16 — Projeto integrador](../modulo-16-projeto-integrador/), onde a API é sua.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Ler uma API completa e dizer o papel de cada classe
- [ ] Rastrear uma requisição de ponta a ponta, da URL até o JSON (ou o erro)
- [ ] Localizar no código onde cada módulo da trilha aparece
- [ ] Usar `enum` para atributos que só podem assumir valores de uma lista fechada
- [ ] Estender o sistema com um recurso novo sem quebrar a arquitetura

## Pré-requisitos

[Módulo 14](../modulo-14-limites-do-controller/) concluído: você reconhece regra de negócio dentro do Controller e sabe dizer o que o MVC resolve e o que ele não resolve.

## Conceito

### Como se lê um sistema que você não escreveu?

Não linha por linha, do primeiro arquivo ao último. Pense em chegar numa escola nova: você não abre cada gaveta de cada sala, primeiro olha a planta do prédio, depois visita as salas que importam. Num sistema, a "planta" é a lista de endpoints e o diagrama das entidades. Só depois vêm as classes, numa ordem que faz sentido: Model, Repository, Controller, erros.

### O sistema: uma central de chamados

Numa escola, quando a impressora da Secretaria para ou o Wi-Fi da Biblioteca cai, alguém abre um **chamado**. A equipe de TI tem **técnicos**, e cada chamado nasce ligado a um **setor**. Um técnico é atribuído ao chamado, atende e resolve. Técnico inativo (de férias, desligado) não recebe chamados.

O diagrama abaixo mostra as três entidades, os dois `enum` (explicados logo adiante) e como tudo se liga:

```mermaid
classDiagram
    class Setor {
        -Long id
        -String nome
        -List~Chamado~ chamados
    }
    class Tecnico {
        -Long id
        -String nome
        -String email
        -String senha
        -boolean ativo
    }
    class Chamado {
        -Long id
        -String titulo
        -String descricao
        -Prioridade prioridade
        -StatusChamado status
        -LocalDateTime dataAbertura
    }
    class Prioridade {
        <<enumeration>>
        BAIXA
        MEDIA
        ALTA
    }
    class StatusChamado {
        <<enumeration>>
        ABERTO
        EM_ATENDIMENTO
        RESOLVIDO
    }
    Chamado "*" --> "1" Setor : setor
    Chamado "*" --> "0..1" Tecnico : tecnico
    Chamado ..> Prioridade
    Chamado ..> StatusChamado
```

Repare nas setas: as duas associações saem de `Chamado`, porque é na tabela `chamado` que ficam as colunas `setor_id` e `tecnico_id`. O `Setor` tem a lista espelho (`@OneToMany(mappedBy)`); o `Tecnico` não tem, e mesmo assim a rota `/tecnicos/{id}/chamados` funciona. Os dois jeitos estão no código de propósito.

### A planta: os endpoints

Esta tabela é o contrato da API: o que cada rota faz quando dá certo e cada erro que ela pode devolver. Todo erro sai no formato único do `GlobalExceptionHandler` (`mensagem`, `momento`, `status` e, na validação, `campos`).

| Verbo | Rota | Sucesso | Erros |
| --- | --- | --- | --- |
| `GET` | `/setores` | 200 | |
| `GET` | `/setores/{id}` | 200 | 400 id não numérico, 404 |
| `POST` | `/setores` | 201 + `Location` | 400 |
| `PUT` | `/setores/{id}` | 200 | 400, 404 |
| `DELETE` | `/setores/{id}` | 204 | 404, 409 setor com chamados |
| `GET` | `/setores/{id}/chamados` | 200 | 404 |
| `GET` | `/tecnicos` | 200 | |
| `GET` | `/tecnicos/{id}` | 200 | 404 |
| `POST` | `/tecnicos` | 201 + `Location` | 400, 409 e-mail já usado |
| `GET` | `/tecnicos/{id}/chamados` | 200 | 404 |
| `GET` | `/chamados?status=&prioridade=` | 200 | 400 valor fora do enum |
| `GET` | `/chamados/resumo` | 200 | |
| `GET` | `/chamados/{id}` | 200 | 404 |
| `POST` | `/chamados` | 201 + `Location` | 400 (validação, enum inválido, JSON quebrado), 404 setor, 415 |
| `PATCH` | `/chamados/{id}/status` | 200 | 400, 404, 409 transição proibida ou chamado sem técnico |
| `PATCH` | `/chamados/{id}/tecnico` | 200 | 400, 404 chamado ou técnico, 409 chamado resolvido ou técnico inativo |
| `DELETE` | `/chamados/{id}` | 204 | 404, 409 chamado que não está `ABERTO` |

Em qualquer rota: 404 para caminho inexistente, 405 para verbo não aceito, 500 para erro inesperado.

### `enum`: uma lista fechada de valores

Como guardar a prioridade de um chamado? Com `String`, alguém manda `"alta"`, outro `"Alta"`, outro `"urgente"`, e o filtro `?prioridade=ALTA` deixa metade de fora. Um `if` em cada rota conferindo o texto resolve, até alguém esquecer um. Pense nos botões de um elevador: você não digita o andar, escolhe entre os que existem. Um **`enum`** (de *enumeração*) é isso em Java: um tipo cujos valores possíveis são listados, um por um, na própria declaração.

```java
public enum Prioridade {
    BAIXA,
    MEDIA,
    ALTA
}
```

`Prioridade` passa a ser um tipo, como `String` ou `Long`, e ganha seu próprio arquivo (`Prioridade.java`). Uma variável desse tipo só aceita um dos três valores, escritos com o nome do tipo na frente:

```java
Prioridade p = Prioridade.ALTA;                              // compila
Prioridade q = "ALTA";                                       // NÃO compila: texto não é Prioridade
if (chamado.getStatus() == StatusChamado.ABERTO) { ... }     // compare com ==

for (StatusChamado s : StatusChamado.values()) {   // values(): todos, na ordem declarada
    System.out.println(s.name());                  // name(): o nome como texto, "ABERTO"
}
```

Três coisas para guardar. Os valores se escrevem em maiúsculas, por convenção, porque são constantes. Enum se compara com `==`: cada valor existe uma vez só na memória, então não há risco de dois `ABERTO` diferentes. E, ao virar texto (concatenado numa `String` ou com `name()`), ele vira exatamente o nome declarado.

| | `String prioridade` | `Prioridade prioridade` |
| --- | --- | --- |
| Aceita `"urgente"` | Sim, e o erro aparece lá na frente | Não: o compilador ou o Jackson recusam |
| Maiúsculas e minúsculas | `"Alta"` e `"ALTA"` são valores diferentes | Só existe `ALTA` |
| Saber os valores possíveis | Procurando pelo código | Abrindo o arquivo do enum |
| Comparação | `equals` | `==` |

Nas outras partes do sistema o enum também funciona sem esforço:

- **No JSON**: o Jackson converte `"prioridade": "ALTA"` para `Prioridade.ALTA` e, na resposta, escreve o nome de volta. Um valor fora da lista (`"URGENTE"`) nem chega ao Controller: vira `400`.
- **Na URL**: `@RequestParam(required = false) StatusChamado status` recebe `?status=ABERTO` já convertido. `?status=aberto` responde `400`, porque a conversão diferencia maiúsculas de minúsculas.
- **No banco**: `@Enumerated(EnumType.STRING)` grava o nome (`'ALTA'`). Sem essa anotação, o JPA grava a **posição** (0, 1, 2), e quem reordenar o enum um dia embaralha todos os dados antigos.

**Regra de ouro: se um atributo só pode valer um entre poucos valores conhecidos, ele é um `enum`, não uma `String`.**

### O ciclo de vida de um chamado

A regra mais importante do sistema é a ordem dos status. O fluxo abaixo mostra por onde um chamado pode passar:

```mermaid
flowchart LR
    N(["POST /chamados"]) --> A["ABERTO"]
    A -- "PATCH status<br>(exige técnico)" --> E["EM_ATENDIMENTO"]
    E -- "PATCH status" --> R["RESOLVIDO"]
    A -. "DELETE só aqui" .-> X(["removido"])
```

Não há seta de volta nem seta que pule etapa: qualquer outro pedido responde `409`. Repare que o status nem está no corpo do `POST`: ele é `READ_ONLY` e todo chamado nasce `ABERTO`.

### Rastreando uma requisição

Ler o código fica mais fácil quando você segue um pedido concreto. Este diagrama acompanha a tentativa de dar o chamado 7 à técnica Carla, que está inativa:

```mermaid
sequenceDiagram
    participant C as Cliente
    participant S as Spring (Jackson + @Valid)
    participant CC as ChamadoController
    participant R as Repositories
    participant H as GlobalExceptionHandler
    C->>S: PATCH /chamados/7/tecnico {"tecnicoId": 3}
    S->>CC: atribuirTecnico(7, pedido)
    CC->>R: repository.findById(7)
    R-->>CC: chamado 7 (ABERTO)
    CC->>R: tecnicoRepository.findById(3)
    R-->>CC: Carla (ativo = false)
    CC->>H: throw RegraDeNegocioException
    H-->>C: 409 {"mensagem": "o tecnico 3 esta inativo...", ...}
```

O Controller não monta a resposta de erro: ele só lança. Quem transforma a exceção em `409` é o handler, o mesmo para todas as rotas.

### Roteiro de estudo guiado

Leia os arquivos nesta ordem, respondendo cada pergunta antes de passar para o próximo. Anote as respostas: elas ajudam no exercício 01.

| # | Arquivo | Pergunta para responder durante a leitura |
| --- | --- | --- |
| 1 | `requisicoes.http` (rodando) | Quais rotas mudam o estado do servidor e quais só consultam? |
| 2 | `data.sql` | Por que os INSERTs informam `status`, `data_abertura` e `ativo`, se a entidade já tem valor inicial para eles? |
| 3 | `Prioridade`, `StatusChamado` | O que aconteceria com os dados se alguém tirasse o `@Enumerated` e depois trocasse a ordem dos valores? |
| 4 | `Setor`, `Tecnico`, `Chamado` | Quais campos são `READ_ONLY`, qual é `WRITE_ONLY`, e por que o `id` de `Setor` não é `READ_ONLY`? |
| 5 | Os três Repositories | Qual SQL cada query method gera? Qual devolve número e qual devolve `boolean`? |
| 6 | `SetorController`, `TecnicoController` | Por que os dois recebem o `ChamadoRepository` no construtor? |
| 7 | `ChamadoController` | Quais linhas são HTTP e quais são regra de negócio? Onde está a regra de transição? |
| 8 | `AlteracaoDeStatus`, `AtribuicaoDeTecnico` | Se elas não são entidades, o que elas são? |
| 9 | Pacote `exception` | Que status recebe um `POST /chamados` sem `Content-Type`, e qual handler decide isso? |

### Onde cada módulo aparece

Nada neste sistema é novo, exceto o `enum`. A tabela liga cada módulo a um trecho real do exemplo:

| Módulo | Onde olhar | O que procurar |
| --- | --- | --- |
| [00](../modulo-00-preparacao/) | `pom.xml`, `ChamadosApplication` | O projeto sobe com `mvn spring-boot:run` |
| [01](../modulo-01-por-que-arquitetura/) | Pastas `model`, `repository`, `controller` | Cada classe com uma responsabilidade |
| [02](../modulo-02-separacao-de-responsabilidades/) | Construtor do `ChamadoController` | Três repositories injetados pelo Spring |
| [03](../modulo-03-model-entidade/) | `Tecnico` | `@Entity`, `@Column(unique = true)` no e-mail, construtor vazio |
| [04](../modulo-04-model-repository/) | `SetorRepository`, `data.sql` | Interface vazia que já faz tudo; dados iniciais |
| [05](../modulo-05-controller-rotas/) | `ChamadoController` | `@PatchMapping("/{id}/status")`; `/resumo` ganha de `/{id}` |
| [06](../modulo-06-controller-request-response/) | `cadastrar` nos três Controllers | `201` com `Location`; `204` no DELETE |
| [07](../modulo-07-a-view-numa-api/) | `Tecnico.senha`, `Chamado.status` | `WRITE_ONLY`, `READ_ONLY`, `@JsonFormat`, JSON em ordem alfabética |
| [08](../modulo-08-create-e-read/) | `chamadoExistente` | `findById(...).orElseThrow(...)` com lambda |
| [09](../modulo-09-update-e-delete/) | `SetorController.atualizar` e `remover` | Vale o id da URL; DELETE repetido dá 404 |
| [10](../modulo-10-consultas-derivadas/) | `ChamadoRepository`, `listar` | `findByStatusAndPrioridade`, `countByStatus`, filtros opcionais |
| [11](../modulo-11-validacao-de-entrada/) | `Chamado`, `Tecnico` | `@NotBlank`, `@Size`, `@Email`, `@NotNull` e `@Valid` |
| [12](../modulo-12-tratamento-de-erros/) | Pacote `exception` | Duas exceções do domínio, formato único, nenhum `try/catch` nos Controllers |
| [13](../modulo-13-relacionamentos/) | `Chamado.setor`, `Setor.chamados` | `@ManyToOne`, `mappedBy`, `@JsonIgnore`, rotas aninhadas, 409 ao apagar o pai |
| [14](../modulo-14-limites-do-controller/) | `alterarStatus`, `resumir` | Regra de negócio morando no Controller |

### Pontos para discussão

Este sistema funciona, e o `requisicoes.http` prova. Mas várias decisões foram tomadas de propósito para serem discutidas em aula. Nenhuma tem resposta única.

1. **A regra de transição mora no Controller.** Ela é do chamado, não do HTTP. Se amanhã uma rotina noturna precisar resolver chamados automaticamente, ela vai copiar o `if`? Candidatos: um método no próprio `StatusChamado` (`podeIrPara(novo)`), no `Chamado`, ou numa camada nova.
2. **O chamado devolve o setor e o técnico inteiros.** Toda listagem de chamados mostra o e-mail do técnico. Quem abre um chamado precisa ver isso? É o conflito "lista resumida × detalhe completo" do [módulo 07 — A View numa API](../modulo-07-a-view-numa-api/).
3. **O resumo monta um `Map` no Controller.** Contar por status é consulta (Repository) ou relatório (outra coisa)? E se aparecer um quarto status, o que muda no código?
4. **O PATCH de status recebe uma classe pequena, não um `Map`.** A alternativa seria esta:

    ```java
    public Chamado alterarStatus(@PathVariable Long id, @RequestBody Map<String, String> corpo) {
        StatusChamado novo = StatusChamado.valueOf(corpo.get("status"));   // e se não vier? e se vier "FECHADO"?
    ```

    Com o `Map`, sem `@Valid`, os dois casos do comentário viram exceções sem handler próprio, ou seja, `500`. Com a classe, o `@NotNull` e o Jackson resolvem. Em troca, apareceu uma classe que não é entidade nem Controller. Ela é o quê?
5. **O mesmo PATCH, repetido, responde `409`.** `EM_ATENDIMENTO` para `EM_ATENDIMENTO` é proibido. Isso contraria a idempotência do [módulo 09 — Update e Delete](../modulo-09-update-e-delete/)? Deveria responder `200` sem mudar nada?
6. **Não há dinheiro no sistema, então `Double` nunca aparece.** Se a escola quisesse registrar o custo das peças trocadas, você usaria `double` ou `Double`? O que significaria um custo `null`?
7. **A senha é guardada como texto puro no banco.** O `WRITE_ONLY` esconde a senha do JSON, mas quem abre o H2 Console lê todas. Guardar senha com segurança (hash) é assunto de segurança, fora desta trilha.

> **Cheiro de código.** `setorInformado` no `ChamadoController` e `setorExistente` no `SetorController` fazem quase a mesma busca. A regra "técnico inativo não recebe chamados" só existe na rota de atribuição. Conforme o sistema cresce, regras assim se espalham e divergem, como você viu no [módulo 14 — Limites do Controller](../modulo-14-limites-do-controller/). A próxima trilha, de arquitetura em Camadas, dá a elas um lugar próprio.

## Exemplo guiado

- [ChamadosApplication.java](exemplo/src/main/java/com/trilhamvc/chamados/ChamadosApplication.java): a classe que sobe a API.
- [model/](exemplo/src/main/java/com/trilhamvc/chamados/model/): as entidades [Setor](exemplo/src/main/java/com/trilhamvc/chamados/model/Setor.java), [Tecnico](exemplo/src/main/java/com/trilhamvc/chamados/model/Tecnico.java) e [Chamado](exemplo/src/main/java/com/trilhamvc/chamados/model/Chamado.java), e os enums [Prioridade](exemplo/src/main/java/com/trilhamvc/chamados/model/Prioridade.java) e [StatusChamado](exemplo/src/main/java/com/trilhamvc/chamados/model/StatusChamado.java).
- [repository/](exemplo/src/main/java/com/trilhamvc/chamados/repository/): três interfaces; o [ChamadoRepository](exemplo/src/main/java/com/trilhamvc/chamados/repository/ChamadoRepository.java) concentra os query methods.
- [controller/](exemplo/src/main/java/com/trilhamvc/chamados/controller/): [SetorController](exemplo/src/main/java/com/trilhamvc/chamados/controller/SetorController.java), [TecnicoController](exemplo/src/main/java/com/trilhamvc/chamados/controller/TecnicoController.java), [ChamadoController](exemplo/src/main/java/com/trilhamvc/chamados/controller/ChamadoController.java) e as classes de entrada dos PATCH, [AlteracaoDeStatus](exemplo/src/main/java/com/trilhamvc/chamados/controller/AlteracaoDeStatus.java) e [AtribuicaoDeTecnico](exemplo/src/main/java/com/trilhamvc/chamados/controller/AtribuicaoDeTecnico.java).
- [exception/](exemplo/src/main/java/com/trilhamvc/chamados/exception/): as duas exceções do domínio, o [ErroResposta](exemplo/src/main/java/com/trilhamvc/chamados/exception/ErroResposta.java) e o [GlobalExceptionHandler](exemplo/src/main/java/com/trilhamvc/chamados/exception/GlobalExceptionHandler.java).
- [data.sql](exemplo/src/main/resources/data.sql): 3 setores, 3 técnicos (a Carla, inativa) e 6 chamados em status variados.
- [requisicoes.http](exemplo/requisicoes.http): todas as rotas e todos os erros da tabela de endpoints, em 62 requisições.

```bash
cd exemplo
mvn spring-boot:run
```

Roteiro de leitura:

1. Antes de abrir qualquer classe, rode o `requisicoes.http` inteiro, de cima para baixo, e compare cada resposta com o comentário do bloco.
2. Abra o H2 Console (`http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:chamados`, usuário `sa`, senha vazia) e rode `SELECT * FROM CHAMADO`. Veja as colunas `setor_id` e `tecnico_id` e o status gravado como texto.
3. Leia os arquivos na ordem do roteiro de estudo guiado, respondendo as nove perguntas.
4. Refaça no código o caminho do diagrama "Rastreando uma requisição", método por método.
5. Escolha dois pontos para discussão e escreva sua opinião em duas ou três frases cada, para levar à aula.

Experimente: em `Chamado.java`, apague a linha `@Enumerated(EnumType.STRING)` que está acima de `prioridade` (só essa) e suba a API de novo. Ela não sobe. Procure no terminal a linha `create table chamado` e compare o tipo da coluna `prioridade` com o da coluna `status`. Descubra por que o `data.sql` falhou antes de ler "Erros comuns". Depois desfaça, suba de novo e rode o `requisicoes.http` **duas vezes seguidas** sem reiniciar: quais respostas mudaram na segunda vez, e por quê?

## Exercícios

1. [EXERCICIO-01-mapeando-o-sistema.md](exercicios/EXERCICIO-01-mapeando-o-sistema.md) (fixação): usar, mapear e rastrear a API sem alterar nada.
2. [EXERCICIO-02-nova-funcionalidade.md](exercicios/EXERCICIO-02-nova-funcionalidade.md) (aplicação): acrescentar comentários aos chamados, seguindo o padrão do sistema.
3. [EXERCICIO-03-revisao-de-arquitetura.md](exercicios/EXERCICIO-03-revisao-de-arquitetura.md) (desafio): encontrar, classificar e corrigir violações plantadas no código de um colega.

## Auto-avaliação

- [ ] Rodei o `requisicoes.http` inteiro com a API recém-iniciada e todas as respostas bateram com os comentários
- [ ] Sei dizer, para cada classe do exemplo, o papel dela em uma frase
- [ ] Sei explicar o que é um `enum`, por que ele é melhor que `String` para a prioridade e o que o `@Enumerated(EnumType.STRING)` faz
- [ ] Consigo seguir um `PATCH /chamados/{id}/tecnico` do Controller ao handler e dizer o status de cada caminho
- [ ] Sei apontar no código onde aparece cada módulo, do 02 ao 14
- [ ] Tenho uma opinião justificada sobre pelo menos dois pontos para discussão

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| A API não sobe: `Failed to execute SQL script statement #7 of file [...data.sql]` | Sem `@Enumerated(EnumType.STRING)`, a coluna `prioridade` vira `tinyint` (guarda a posição do valor) e o `INSERT` com `'MEDIA'` não cabe nela |
| `400` com `"valor invalido para o parametro status"` em `?status=aberto` | A conversão para enum diferencia maiúsculas de minúsculas. Use `ABERTO` |
| `400` com `"corpo da requisicao invalido"` num POST que parece certo | Algum enum veio com valor fora da lista (`"Alta"`, `"URGENTE"`). O Jackson recusa antes do Controller |
| `409` e `404` inesperados ao rodar o `requisicoes.http` pela segunda vez | Os ids e os status dependem da ordem. Reinicie a API para o `data.sql` voltar ao estado inicial |
| `POST /chamados` com `"status": "RESOLVIDO"` devolve `ABERTO` | Não é bug: `status`, `dataAbertura` e `tecnico` são `READ_ONLY`, e o que o cliente manda neles é ignorado |

---

Anterior: [Módulo 14](../modulo-14-limites-do-controller/) | Próximo: [Módulo 16 — Projeto integrador](../modulo-16-projeto-integrador/)
