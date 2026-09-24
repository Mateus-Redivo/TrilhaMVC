package com.trilhamvc.chamados.controller;

import jakarta.validation.constraints.NotNull;

import com.trilhamvc.chamados.model.StatusChamado;

// O formato do corpo do PATCH /chamados/{id}/status: { "status": "EM_ATENDIMENTO" }
// Não é entidade (não vira tabela) e não é regra: só descreve o JSON que UMA rota aceita.
// Por isso mora junto do Controller. Na próxima trilha, classes assim ganham nome (DTO)
// e pacote próprio. A alternativa seria receber um Map<String, String>: veja
// "Pontos para discussão" no README.
public class AlteracaoDeStatus {

    // Por ser do tipo enum, "status": "FECHADO" nem chega aqui: o Jackson recusa (400).
    @NotNull(message = "o status e obrigatorio")
    private StatusChamado status;

    public StatusChamado getStatus() { return status; }
    public void setStatus(StatusChamado status) { this.status = status; }
}
