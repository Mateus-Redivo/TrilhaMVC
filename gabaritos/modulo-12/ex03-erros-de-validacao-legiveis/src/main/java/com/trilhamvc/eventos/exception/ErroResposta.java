package com.trilhamvc.eventos.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResposta {

    private int status;
    private String mensagem;

    // Uma LISTA por campo: um mesmo campo pode falhar em mais de uma regra ao mesmo tempo.
    // Com Map<String, String>, a segunda mensagem apagaria a primeira.
    private Map<String, List<String>> campos;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime momento = LocalDateTime.now();

    public ErroResposta() {
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public Map<String, List<String>> getCampos() { return campos; }
    public void setCampos(Map<String, List<String>> campos) { this.campos = campos; }

    public LocalDateTime getMomento() { return momento; }
}
