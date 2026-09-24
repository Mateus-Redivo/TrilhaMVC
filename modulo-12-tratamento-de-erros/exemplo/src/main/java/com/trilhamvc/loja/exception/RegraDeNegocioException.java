package com.trilhamvc.loja.exception;

// NOVO no módulo 12: o pedido é bem formado e os campos são válidos,
// mas a loja não permite a operação (ex.: dois produtos com o mesmo nome).
// O GlobalExceptionHandler responde 409 Conflict.
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
