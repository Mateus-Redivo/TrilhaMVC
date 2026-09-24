package com.trilhamvc.loja.exception;

// NOVO no módulo 12: exceção do domínio para "procurei e não achei".
// Estende RuntimeException (unchecked): quem lança não precisa declarar "throws"
// e quem chama não é obrigado a escrever try/catch. Quem trata é o GlobalExceptionHandler.
public class RecursoNaoEncontradoException extends RuntimeException {

    // new RecursoNaoEncontradoException("produto", 99) -> "produto 99 nao encontrado"
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " nao encontrado");
    }
}
