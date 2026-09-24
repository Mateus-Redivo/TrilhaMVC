package com.trilhamvc.filmes.exception;

// Para os campos que o @Valid não alcança (PATCH e parâmetros da URL).
// Guarda o nome do campo para a resposta sair igual à de um erro de @Valid.
public class CampoInvalidoException extends RuntimeException {

    private final String campo;

    public CampoInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
