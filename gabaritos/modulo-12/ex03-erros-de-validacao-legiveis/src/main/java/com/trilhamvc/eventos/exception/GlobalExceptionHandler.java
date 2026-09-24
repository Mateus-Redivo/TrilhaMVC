package com.trilhamvc.eventos.exception;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException e) {
        Map<String, List<String>> campos = new TreeMap<>();
        for (FieldError erro : e.getBindingResult().getFieldErrors()) {
            adicionar(campos, erro.getField(), erro.getDefaultMessage());
        }
        // A ordem dos FieldError não é garantida: ordenar as mensagens deixa a resposta previsível
        for (List<String> mensagens : campos.values()) {
            Collections.sort(mensagens);
        }
        return responder(HttpStatus.BAD_REQUEST, "dados invalidos", campos);
    }

    // Duas situações chegam aqui. JSON malformado: não há campo a apontar.
    // Valor que não virou o tipo do atributo ("vagas": "muitas", data fora do formato):
    // a causa é uma MismatchedInputException, e o caminho dela diz qual campo era.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarCorpoInvalido(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof MismatchedInputException) {
            MismatchedInputException causa = (MismatchedInputException) e.getCause();
            List<JacksonException.Reference> caminho = causa.getPath();
            if (!caminho.isEmpty()) {
                String campo = caminho.get(caminho.size() - 1).getPropertyName();
                String mensagem = "valor em formato invalido";
                if (causa.getTargetType() == LocalDate.class) {
                    mensagem = "data invalida, use o formato dd/MM/yyyy";
                }
                Map<String, List<String>> campos = new TreeMap<>();
                adicionar(campos, campo, mensagem);
                return responder(HttpStatus.BAD_REQUEST, "dados invalidos", campos);
            }
        }
        return responder(HttpStatus.BAD_REQUEST, "corpo da requisicao invalido", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> tratarTipoErrado(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "valor invalido para o parametro " + e.getName(), null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarTipoDeConteudo(HttpMediaTypeNotSupportedException e) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "tipo de conteudo nao suportado, envie application/json", null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> tratarRotaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "rota nao encontrada", null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResposta> tratarMetodoNaoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "metodo " + e.getMethod() + " nao permitido nesta rota", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarInesperado(Exception e) {
        log.error("Erro inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno, tente novamente mais tarde", null);
    }

    // Cria a lista do campo na primeira mensagem e acrescenta nas seguintes
    private void adicionar(Map<String, List<String>> campos, String campo, String mensagem) {
        if (!campos.containsKey(campo)) {
            campos.put(campo, new ArrayList<>());
        }
        campos.get(campo).add(mensagem);
    }

    private ResponseEntity<ErroResposta> responder(HttpStatus status, String mensagem, Map<String, List<String>> campos) {
        ErroResposta erro = new ErroResposta();
        erro.setStatus(status.value());
        erro.setMensagem(mensagem);
        erro.setCampos(campos);
        return ResponseEntity.status(status).body(erro);
    }
}
