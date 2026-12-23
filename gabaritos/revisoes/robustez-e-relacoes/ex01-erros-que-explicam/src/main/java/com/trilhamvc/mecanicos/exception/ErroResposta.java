package com.trilhamvc.mecanicos.exception;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResposta {

    private int status;
    private String mensagem;
    private Map<String, String> campos;

    public ErroResposta(int status, String mensagem, Map<String, String> campos) {
        this.status = status;
        this.mensagem = mensagem;
        this.campos = campos;
    }

    public int getStatus() { return status; }
    public String getMensagem() { return mensagem; }
    public Map<String, String> getCampos() { return campos; }
}
