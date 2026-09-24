package com.trilhamvc.chamados.exception;

// Lançada quando o pedido é bem formado, mas fere uma regra do sistema
// (pular etapa de status, técnico inativo, e-mail repetido...).
// O GlobalExceptionHandler transforma em 409 Conflict.
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
