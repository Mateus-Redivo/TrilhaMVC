package com.trilhamvc.chamados.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

// O formato ÚNICO de erro da API (módulo 12). Todo erro, de qualquer rota, sai assim:
// { "campos": {...}, "mensagem": "...", "momento": "...", "status": 400 }
public class ErroResposta {

    private final int status;
    private final String mensagem;

    // Só aparece nos erros de validação. Nos outros fica nulo e some do JSON.
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final Map<String, String> campos;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private final LocalDateTime momento = LocalDateTime.now();

    public ErroResposta(int status, String mensagem) {
        this(status, mensagem, null);
    }

    public ErroResposta(int status, String mensagem, Map<String, String> campos) {
        this.status = status;
        this.mensagem = mensagem;
        this.campos = campos;
    }

    public int getStatus() { return status; }
    public String getMensagem() { return mensagem; }
    public Map<String, String> getCampos() { return campos; }
    public LocalDateTime getMomento() { return momento; }
}
