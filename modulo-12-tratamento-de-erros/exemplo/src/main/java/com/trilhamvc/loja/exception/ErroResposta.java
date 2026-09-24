package com.trilhamvc.loja.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

// NOVO no módulo 12: o formato ÚNICO de todo erro da API. Qualquer que seja o problema,
// o cliente recebe os mesmos campos: status, mensagem, momento e, quando houver, campos.
// NON_NULL: atributo nulo não sai no JSON. Sem erro de campo, "campos" some da resposta.
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErroResposta {

    private int status;
    private String mensagem;
    private Map<String, String> campos;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime momento = LocalDateTime.now();

    // Só o construtor vazio, como nas entidades: assim o Jackson escreve os campos em ordem alfabética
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
