# Módulo 14 — Limites do Controller

> 🚧 Em construção. Este README é o roteiro do módulo; teoria, exemplo e exercícios entram na próxima etapa.

A API está completa e funciona. Mas releia o Controller: ele cresceu. Este módulo mostra o que ele anda fazendo que não deveria, e fecha a trilha apontando para a próxima.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Reconhecer regra de negócio escondida no Controller
- [ ] Explicar por que o Controller não é o lugar de cálculos e decisões
- [ ] Identificar os sintomas que pedem uma camada nova
- [ ] Descrever, sem implementar, o que seria uma camada de serviço

## Pré-requisitos

[Módulo 13](../modulo-13-relacionamentos/) concluído.

## Conceito

Roteiro das seções:

1. O Controller do módulo 13 contado linha a linha
2. A `duracao-total` do módulo 01, de volta
3. Sintomas: Controller gordo, regra duplicada entre rotas, entidade decidindo a própria View
4. O que o MVC resolve e o que ele não resolve
5. Prévia da trilha de Camadas: Service e DTO

## Exemplo guiado

A escrever: projeto em `exemplo/`, comando para rodar, `requisicoes.http` e um "Experimente:".

## Exercícios

1. EXERCICIO-01-controller-gordo.md (fixação): marcar o que não é responsabilidade do Controller.
2. EXERCICIO-02-regra-duplicada.md (aplicação): achar a mesma regra em duas rotas.
3. EXERCICIO-03-proposta-de-camada.md (desafio): propor, no papel, para onde cada trecho iria.

## Auto-avaliação

A escrever.

## Erros comuns

A escrever.

---

Anterior: [Módulo 13](../modulo-13-relacionamentos/) | Próximo: [Módulo 15 — Estudo de caso](../modulo-15-estudo-de-caso/)
