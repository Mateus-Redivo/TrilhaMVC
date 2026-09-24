package com.trilhamvc.loja.exception;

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

// NOVO no módulo 12: o único lugar da API que transforma exceção em resposta de erro.
// @RestControllerAdvice: "estes métodos valem para todos os controllers".
// @ExceptionHandler(X.class): "quando um controller lançar X, chame este método".
// O Spring escolhe sempre o handler da exceção MAIS ESPECÍFICA; o de Exception é o último recurso.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger: o jeito profissional de escrever no terminal (em vez de System.out.println)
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

    // @Valid reprovou: monta "campo -> mensagem" a partir das anotações da entidade.
    // TreeMap mantém os campos em ordem alfabética, como o resto do JSON.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new TreeMap<>();
        for (FieldError erro : e.getBindingResult().getFieldErrors()) {
            campos.put(erro.getField(), erro.getDefaultMessage());
        }
        return responder(HttpStatus.BAD_REQUEST, "dados invalidos", campos);
    }

    // JSON malformado, ou um campo com tipo errado ("preco": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarCorpoInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "corpo da requisicao invalido", null);
    }

    // /produtos/abc, ou ?minimo=abc: o texto não virou número
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> tratarTipoErrado(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "valor invalido para o parametro " + e.getName(), null);
    }

    // Faltou um @RequestParam obrigatório
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResposta> tratarParametroAusente(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "parametro obrigatorio ausente: " + e.getParameterName(), null);
    }

    // Corpo sem "Content-Type: application/json"
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarTipoDeConteudo(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "tipo de conteudo nao suportado, envie application/json", null);
    }

    // ---------- Erros de rota ----------

    // Sem este handler, uma rota inexistente cairia no handler de Exception e viraria 500
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> tratarRotaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "rota nao encontrada", null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarMetodoNaoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "metodo " + e.getMethod() + " nao permitido nesta rota", null);
    }

    // ---------- O inesperado ----------

    // Tudo que nenhum handler acima pegou. O detalhe técnico (a pilha de chamadas) vai para
    // o terminal, onde quem mantém a API consegue ler; o cliente recebe só uma mensagem genérica.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarInesperado(Exception e) {
        log.error("Erro inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno, tente novamente mais tarde", null);
    }

    // Um só lugar monta o corpo de erro: é isso que garante o formato único
    private ResponseEntity<ErroResposta> responder(HttpStatus status, String mensagem, Map<String, String> campos) {
        ErroResposta erro = new ErroResposta();
        erro.setStatus(status.value());
        erro.setMensagem(mensagem);
        erro.setCampos(campos);
        return ResponseEntity.status(status).body(erro);
    }
}
