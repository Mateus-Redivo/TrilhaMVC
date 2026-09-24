package com.trilhamvc.filmes.exception;

public class RecursoNaoEncontradoException extends RuntimeException {

    // new RecursoNaoEncontradoException("filme", 99) -> "filme 99 nao encontrado"
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " nao encontrado");
    }
}
