package com.trilhamvc.playlist.exception;

// Lançada quando o cliente pede algo que não existe. O GlobalExceptionHandler a transforma em 404.
public class RecursoNaoEncontradoException extends RuntimeException {

    // Ex.: new RecursoNaoEncontradoException("categoria", 9L) -> "categoria com id 9 nao existe"
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " com id " + id + " nao existe");
    }
}
