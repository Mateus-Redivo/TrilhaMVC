# Revisão 2 — Cada coisa no seu pacote (aplicação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 2 de 3 | 1h | separação de responsabilidades, regra das setas, dois Controllers e um Repository |

## Objetivo

Separar uma classe que faz tudo, sem mudar nenhuma resposta da API.

## Requisitos

Gere um projeto no Initializr com `Group = com.trilhamvc`, `Artifact = agenda` e as dependências **Spring Web**.

Parta do [Tudo.java](Tudo.java). Rode, anote as respostas e separe em:

- `model/Horario`;
- `repository/HorarioRepository`, com `listarTodos`, `diaOcupado(String dia)`, `salvar` e `contar`;
- `controller/HorarioController`, com `GET` e `POST /horarios`;
- `controller/ResumoController`, com `GET /resumo`.

Os dois Controllers recebem o mesmo Repository pelo construtor.

## Estrutura de pastas

```text
minhas-solucoes/revisoes/fundamentos/ex02/
  requisicoes.http
  src/main/java/com/trilhamvc/agenda/
    controller/
      HorarioController.java
      ResumoController.java
    model/
      Horario.java
    repository/
      HorarioRepository.java
```

## Exemplo de requisições e respostas

```text
POST /horarios
{"cliente": "Ana", "dia": "segunda"}
-> 200
{"cliente": "Ana", "dia": "segunda"}

POST /horarios
{"cliente": "Bia", "dia": "segunda"}
-> 400
Erro: dia ocupado

GET /horarios
-> 200
[{"cliente": "Ana", "dia": "segunda"}]

GET /resumo
-> 200
Horarios marcados: 1
```

## Critérios de aceitação

- [ ] As respostas são as mesmas do código original
- [ ] Só o Repository toca na lista
- [ ] O `/resumo` conta o que foi marcado por `/horarios`
- [ ] Nenhum Controller chama o outro

## Dica

Mova primeiro a classe `Horario`, depois a lista. Os Controllers ficam com o que sobrar.

---

Gabarito: [ex02-setas-no-lugar](../../gabaritos/revisoes/fundamentos/ex02-setas-no-lugar/), depois de tentar, não antes.

Pré-requisito: [Módulo 02 — Separação de responsabilidades](../../modulo-02-separacao-de-responsabilidades/).
