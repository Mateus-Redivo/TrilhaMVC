package com.trilhamvc.filmes.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

// Sem erro de campo, "campos" fica nulo e não aparece no JSON
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResposta {

    private int status;
    private String mensagem;
    private Map<String, String> campos;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime momento = LocalDateTime.now();

    public ErroResposta() {
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public Map<String, String> getCampos() { return campos; }
    public void setCampos(Map<String, String> campos) { this.campos = campos; }

    public LocalDateTime getMomento() { return momento; }
}
