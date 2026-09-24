package com.trilhamvc.filmes.exception;

import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- Erros do domínio (lançados pelo nosso código) ----------

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErroResposta> tratarRegraDeNegocio(RegraDeNegocioException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(CampoInvalidoException.class)
    public ResponseEntity<ErroResposta> tratarCampoInvalido(CampoInvalidoException e) {
        Map<String, String> campos = new TreeMap<>();
        campos.put(e.getCampo(), e.getMessage());
        return responder(HttpStatus.BAD_REQUEST, "dados invalidos", campos);
    }

    // ---------- Erros de entrada (o Spring lança antes de o método rodar) ----------

    // TreeMap: campos em ordem alfabética, como o resto do JSON
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new TreeMap<>();
        for (FieldError erro : e.getBindingResult().getFieldErrors()) {
            campos.put(erro.getField(), erro.getDefaultMessage());
        }
        return responder(HttpStatus.BAD_REQUEST, "dados invalidos", campos);
    }

    // JSON malformado, ou um campo com tipo errado ("anoLancamento": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarCorpoInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "corpo da requisicao invalido", null);
    }

    // /filmes/abc, ou ?inicio=abc: o texto não virou número
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> tratarTipoErrado(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "valor invalido para o parametro " + e.getName(), null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResposta> tratarParametroAusente(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "parametro obrigatorio ausente: " + e.getParameterName(), null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarTipoDeConteudo(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "tipo de conteudo nao suportado, envie application/json", null);
    }

    // ---------- Erros de rota ----------

    // Sem este handler, a rota inexistente cairia no de Exception e viraria 500
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> tratarRotaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "rota nao encontrada", null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarMetodoNaoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "metodo " + e.getMethod() + " nao permitido nesta rota", null);
    }

    // ---------- O inesperado ----------

    // O detalhe vai para o log; o cliente recebe só a mensagem genérica
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarInesperado(Exception e) {
        log.error("Erro inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno, tente novamente mais tarde", null);
    }

    private ResponseEntity<ErroResposta> responder(HttpStatus status, String mensagem, Map<String, String> campos) {
        ErroResposta erro = new ErroResposta();
        erro.setStatus(status.value());
        erro.setMensagem(mensagem);
        erro.setCampos(campos);
        return ResponseEntity.status(status).body(erro);
    }
}
