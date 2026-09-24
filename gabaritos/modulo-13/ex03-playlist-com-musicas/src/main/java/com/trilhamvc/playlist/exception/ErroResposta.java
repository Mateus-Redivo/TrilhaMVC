package com.trilhamvc.playlist.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

// O formato único de erro da API. Todo erro sai assim:
// {"campos": {...}, "mensagem": "...", "momento": "...", "status": 400}
// NON_NULL: quando não há campos, a chave "campos" nem aparece.
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResposta {

    private int status;
    private String mensagem;
    private Map<String, String> campos;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime momento;

    public ErroResposta(int status, String mensagem) {
        this(status, mensagem, null);
    }

    public ErroResposta(int status, String mensagem, Map<String, String> campos) {
        this.status = status;
        this.mensagem = mensagem;
        this.campos = campos;
        this.momento = LocalDateTime.now();
    }

    public int getStatus() { return status; }
    public String getMensagem() { return mensagem; }
    public Map<String, String> getCampos() { return campos; }
    public LocalDateTime getMomento() { return momento; }
}
