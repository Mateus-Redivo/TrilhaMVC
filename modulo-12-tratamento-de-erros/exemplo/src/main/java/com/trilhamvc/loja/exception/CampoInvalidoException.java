package com.trilhamvc.loja.exception;

// NOVO no módulo 12: um campo inválido detectado à mão (no PATCH ou num parâmetro da URL),
// onde o @Valid não alcança. Guarda o nome do campo para a resposta sair no mesmo
// formato de um erro de @Valid: 400 com "campos": { "preco": "..." }.
public class CampoInvalidoException extends RuntimeException {

    private final String campo;

    public CampoInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
