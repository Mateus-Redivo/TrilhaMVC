package com.trilhamvc.chamados.exception;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// O lugar único onde exceções viram respostas HTTP (módulo 12).
// Os Controllers só LANÇAM; ninguém ali tem try/catch.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // --- Erros do domínio (lançados pelos nossos Controllers) ---

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> naoEncontrado(RecursoNaoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErroResposta> regraDeNegocio(RegraDeNegocioException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    // --- Erros do cliente (lançados pelo Spring antes de chegar ao Controller) ---

    // @Valid reprovou: devolve cada campo com a sua mensagem.
    // TreeMap mantém os campos em ordem alfabética, como o resto do JSON.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new TreeMap<>();
        for (FieldError erro : e.getBindingResult().getFieldErrors()) {
            campos.put(erro.getField(), erro.getDefaultMessage());
        }
        ErroResposta corpo = new ErroResposta(400, "dados invalidos", campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    // JSON malformado, tipo errado ou valor de enum que não existe ("prioridade": "URGENTE")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> corpoInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "corpo da requisicao invalido");
    }

    // /chamados/abc ou ?status=FECHADO: o texto não converte para Long ou para o enum
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "valor invalido para o parametro " + e.getName());
    }

    // Sem este handler, o de Exception pegaria a rota inexistente e responderia 500
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> rotaNaoEncontrada(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "rota nao encontrada");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResposta> metodoNaoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "metodo " + e.getMethod() + " nao permitido nesta rota");
    }

    // Corpo enviado sem "Content-Type: application/json". Pelo mesmo motivo da rota
    // inexistente, precisa de um handler próprio para não virar 500.
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResposta> tipoNaoSuportado(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "envie o corpo como application/json");
    }

    // --- Qualquer outra coisa: erro nosso, não do cliente ---

    // O detalhe técnico vai para o terminal do servidor (printStackTrace), onde quem mantém
    // a API consegue ler. O cliente recebe só uma frase genérica: mostrar a exceção a ele
    // não ajuda e ainda revela como o sistema é por dentro.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> inesperado(Exception e) {
        e.printStackTrace();
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno, tente novamente mais tarde");
    }

    private ResponseEntity<ErroResposta> responder(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroResposta(status.value(), mensagem));
    }
}
