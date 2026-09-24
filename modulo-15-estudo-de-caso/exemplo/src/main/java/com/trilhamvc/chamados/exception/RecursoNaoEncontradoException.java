package com.trilhamvc.chamados.exception;

// Lançada quando o id pedido não existe. O GlobalExceptionHandler transforma em 404.
// Uma classe só serve para setor, técnico e chamado: o nome do recurso vem no construtor.
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " " + id + " nao encontrado");
    }
}
