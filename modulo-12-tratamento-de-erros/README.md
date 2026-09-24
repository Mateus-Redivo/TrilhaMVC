# Módulo 12 — Tratamento de erros

> 🚧 Em construção. Este README é o roteiro do módulo; teoria, exemplo e exercícios entram na próxima etapa.

A API já recusa dados inválidos, mas cada erro sai num formato diferente e alguns viram `500`. Este módulo padroniza todas as respostas de erro num lugar só.

## Objetivos de aprendizagem

Ao final deste módulo você será capaz de:

- [ ] Criar exceções personalizadas para o domínio
- [ ] Centralizar o tratamento com `@RestControllerAdvice` e `@ExceptionHandler`
- [ ] Padronizar o corpo de erro
- [ ] Garantir que nenhum erro previsível vire `500`

## Pré-requisitos

[Módulo 11](../modulo-11-validacao-de-entrada/) concluído.

## Conceito

Roteiro das seções:

1. Os erros que a API já devolve, lado a lado
2. Exceção personalizada: `RecursoNaoEncontradoException`
3. `@RestControllerAdvice`: um lugar para todos os erros
4. Um formato único de erro (status, mensagem, campos, momento)
5. Erro de validação × erro de negócio × erro inesperado

## Exemplo guiado

A escrever: projeto em `exemplo/`, comando para rodar, `requisicoes.http` e um "Experimente:".

## Exercícios

1. EXERCICIO-01-mapa-de-erros.md (fixação): listar todos os erros possíveis de uma API e o status de cada.
2. EXERCICIO-02-handler-global.md (aplicação): centralizar os erros do catálogo.
3. EXERCICIO-03-erros-de-validacao-legiveis.md (desafio): devolver a lista de campos inválidos num formato limpo.

## Auto-avaliação

A escrever.

## Erros comuns

A escrever.

---

Anterior: [Módulo 11](../modulo-11-validacao-de-entrada/) | Próximo: [Módulo 13 — Relacionamentos entre entidades](../modulo-13-relacionamentos/)
