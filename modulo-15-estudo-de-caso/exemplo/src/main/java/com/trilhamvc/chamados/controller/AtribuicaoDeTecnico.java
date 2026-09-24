package com.trilhamvc.chamados.controller;

import jakarta.validation.constraints.NotNull;

// O formato do corpo do PATCH /chamados/{id}/tecnico: { "tecnicoId": 2 }
// Mesma ideia de AlteracaoDeStatus: descreve a entrada de uma rota, não é entidade.
public class AtribuicaoDeTecnico {

    @NotNull(message = "o tecnicoId e obrigatorio")
    private Long tecnicoId;

    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
}
