# Módulo 16 — Projeto integrador

Todos os módulos anteriores foram treino. Agora é o jogo: você vai projetar e construir uma API completa, do zero, aplicando tudo o que aprendeu. Este é o trabalho final da trilha.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Partir de um domínio livre e chegar a um conjunto de entidades e rotas coerente
- [ ] Distribuir responsabilidades entre `model`, `repository`, `controller` e `exception` sem receita pronta
- [ ] Escolher o status HTTP de cada resposta com critério
- [ ] Justificar cada decisão de arquitetura ("por que este código está nesta classe?")
- [ ] Entregar uma API que funciona E que outra pessoa consegue usar só lendo o README

## Pré-requisitos

Todos os módulos, do [00](../modulo-00-preparacao/) ao [15](../modulo-15-estudo-de-caso/), concluídos e com os exercícios feitos. Este módulo não ensina conteúdo novo: ele cobra o que já foi ensinado.

## O desafio

Construa uma API REST para um domínio à sua escolha. Sugestões (ou proponha o seu ao professor):

- Locadora de jogos
- Clínica veterinária
- Academia (alunos e treinos)
- Delivery (cardápio e pedidos)
- Biblioteca
- Agenda de eventos

O domínio é livre; os requisitos técnicos, não.

## Requisitos obrigatórios

Sua API deve conter, no mínimo (**marque cada linha antes de entregar**):

| Feito | # | Requisito | Módulo |
| --- | --- | --- | --- |
| [ ] | 1 | Pelo menos 3 entidades JPA no pacote `model` | 03 |
| [ ] | 2 | Um Repository Spring Data por entidade, sem acesso a dados fora deles | 04 |
| [ ] | 3 | CRUD completo (POST, GET lista, GET por id, PUT ou PATCH, DELETE) de pelo menos 2 entidades | 05, 08, 09 |
| [ ] | 4 | Status HTTP adequados: 201 no cadastro, 204 na remoção, 404 para id inexistente | 06 |
| [ ] | 5 | Nenhum dado sensível ou interno na resposta JSON | 07 |
| [ ] | 6 | Pelo menos 2 buscas com filtro via query method e `@RequestParam` | 10 |
| [ ] | 7 | Validação com Bean Validation em todas as entradas | 11 |
| [ ] | 8 | Tratamento centralizado de erros com formato único e pelo menos 1 exceção personalizada | 12 |
| [ ] | 9 | Pelo menos 1 relacionamento entre entidades, sem JSON infinito | 13 |
| [ ] | 10 | Um `requisicoes.http` cobrindo todos os endpoints, inclusive os casos de erro | todos |

Atenção ao requisito 5: "dado sensível" não é só senha. Qualquer campo que o cliente não precisa ver (datas internas, flags de controle) conta.

## Roteiro sugerido de desenvolvimento

Não comece pelo código. Siga as fases:

```mermaid
flowchart TD
    subgraph L1 [" "]
        direction LR
        A["1. Escolher o domínio e escrever<br>em 5 linhas o que a API faz"] --> B["2. Listar entidades e relacionamentos<br>(diagrama no papel ou Mermaid)"] --> C["3. Listar os endpoints<br>(verbo, rota, status de sucesso e de erro)"]
    end
    subgraph L2 [" "]
        direction LR
        D["4. Validar o plano com o professor"] --> E["5. Model e Repository,<br>entidade por entidade"] --> F["6. Controllers, testando cada rota<br>no requisicoes.http"]
    end
    subgraph L3 [" "]
        direction LR
        G["7. Validação e tratamento de erros"] --> H["8. Revisar o JSON e o Controller<br>(módulos 07 e 14)"]
    end
    L1 --> L2 --> L3
```

Dica de quem já corrigiu muitos projetos: a tabela de endpoints da fase 3 é o documento mais útil que você vai escrever. Com ela pronta, o Controller quase se escreve sozinho.

## Entrega

- Repositório com a estrutura de pacotes da trilha.
- Um `README.md` do SEU projeto contendo: o que a API faz, o diagrama das entidades (Mermaid), a tabela de endpoints e onde está cada requisito (ex.: "Req. 8: `exception/GlobalExceptionHandler.java`").
- O `requisicoes.http` na raiz do projeto.
- Data e formato de entrega: definidos em aula.

## Auto-avaliação

Antes de entregar, responda com honestidade:

- [ ] Todas as 10 linhas da tabela de requisitos estão marcadas
- [ ] Rodei o `requisicoes.http` inteiro, do começo ao fim, com a API recém-iniciada
- [ ] Nenhuma requisição do roteiro devolve `500`
- [ ] Consigo explicar, em uma frase por classe, por que cada uma existe
- [ ] Nenhum Controller acessa dados sem passar pelo Repository
- [ ] Um colega conseguiria usar minha API só com o README

## Erros comuns

| Erro | O que está acontecendo |
| --- | --- |
| Começar pelo código, sem a tabela de endpoints | Rotas inconsistentes e status aleatórios. Faça a fase 3 |
| Tudo devolvendo `200` | Funciona, mas a API está mentindo para o cliente. Revise o módulo 06 |
| JSON infinito ao buscar uma entidade relacionada | Referência circular. Revise o módulo 13 |
| `try/catch` espalhado pelos Controllers | O tratamento centralizado do módulo 12 existe para isso |
| Controller com 200 linhas | Releia o módulo 14 e veja o que não deveria estar ali |
| Testar só o caminho feliz | Os casos de erro valem tanto quanto os de sucesso na rubrica |

## Avaliação

A correção segue a [rubrica de avaliação](../material-apoio/rubrica-avaliacao.md): leia antes de começar e use como checklist final. Funcionar é o mínimo; a separação de responsabilidades é o que diferencia as notas altas.

---

Anterior: [Módulo 15](../modulo-15-estudo-de-caso/) | Fim da trilha. A próxima é a trilha de arquitetura em Camadas.
