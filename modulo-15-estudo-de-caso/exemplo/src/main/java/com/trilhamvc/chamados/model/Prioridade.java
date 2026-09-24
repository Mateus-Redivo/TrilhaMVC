package com.trilhamvc.chamados.model;

// NOVO no módulo 15: enum. Um tipo com uma lista FECHADA de valores possíveis.
// Uma variável do tipo Prioridade só pode valer BAIXA, MEDIA ou ALTA: nada de
// "alta", "Alta" ou "urgente". O compilador e o Jackson recusam qualquer outra coisa.
public enum Prioridade {
    BAIXA,
    MEDIA,
    ALTA
}
