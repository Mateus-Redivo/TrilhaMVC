package com.trilhamvc.playlist.exception;

// Lançada quando o pedido é bem formado, mas fere uma regra do negócio
// (nome repetido, categoria com produtos...). O GlobalExceptionHandler a transforma em 409.
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
