package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException;
import com.eickrono.api.identidade.aplicacao.excecao.FalhaProvisionamentoPerfilSistemaException;
import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException;
import java.net.URI;
import java.util.Objects;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {
        CadastroInternoController.class,
        PerfisSistemaInternoController.class
})
public class CadastroContaInternaExceptionHandler {

    @ExceptionHandler(CadastroContaInternaException.class)
    public ResponseEntity<ProblemDetail> tratarCadastroContaInterna(
            final CadastroContaInternaException exception,
            final HttpServletRequest request) {
        return problem(
                MapeadorStatusCadastroContaInterna.paraStatus(exception),
                exception.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(FalhaProvisionamentoPerfilSistemaException.class)
    public ResponseEntity<ProblemDetail> tratarFalhaProvisionamentoPerfilSistema(
            final FalhaProvisionamentoPerfilSistemaException exception,
            final HttpServletRequest request) {
        return problem(
                MapeadorStatusCadastroContaInterna.paraStatus(exception),
                exception.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(RecuperacaoSenhaException.class)
    public ResponseEntity<ProblemDetail> tratarRecuperacaoSenha(
            final RecuperacaoSenhaException exception,
            final HttpServletRequest request) {
        return problem(
                MapeadorStatusRecuperacaoSenha.paraStatus(exception),
                exception.getMessage(),
                request.getRequestURI()
        );
    }

    private ResponseEntity<ProblemDetail> problem(final HttpStatusCode status,
                                                   final String mensagem,
                                                   final String requestUri) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, mensagem);
        HttpStatus httpStatus = HttpStatus.resolve(status.value());
        if (httpStatus != null) {
            detail.setTitle(httpStatus.getReasonPhrase());
        }
        detail.setDetail(Objects.requireNonNullElse(mensagem, "Não foi possível concluir a solicitação."));
        detail.setInstance(URI.create(requestUri));
        return ResponseEntity.status(status).body(detail);
    }
}
