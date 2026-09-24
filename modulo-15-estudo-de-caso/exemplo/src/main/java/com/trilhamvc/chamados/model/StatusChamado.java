package com.trilhamvc.chamados.model;

// As etapas da vida de um chamado, na ordem em que acontecem.
// O enum só lista os valores possíveis. A regra de quem pode ir para quem
// (ABERTO -> EM_ATENDIMENTO -> RESOLVIDO) está no ChamadoController: veja
// "Pontos para discussão" no README.
public enum StatusChamado {
    ABERTO,
    EM_ATENDIMENTO,
    RESOLVIDO
}
