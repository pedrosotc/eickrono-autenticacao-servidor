package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.ApiAutenticadaException;
import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException;
import com.eickrono.api.identidade.aplicacao.excecao.FornecedorEnvioSmsNaoConfiguradoException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.excecao.VinculoSocialException;
import com.eickrono.api.identidade.adaptador.entrada.rest.RegistroDispositivoController;
import com.eickrono.api.identidade.adaptador.entrada.rest.MapeadorStatusRegistroDispositivo;
import com.eickrono.api.identidade.adaptador.entrada.rest.MapeadorStatusCredencialSocialNativa;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.ErroApiAutenticadaResposta;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(assignableTypes = {
        AvatarPreferidoController.class,
        RegistroDispositivoController.class,
        VinculosSociaisController.class
})
public class ApiAutenticadaExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiAutenticadaExceptionHandler.class);

    @ExceptionHandler(ApiAutenticadaException.class)
    public ResponseEntity<ErroApiAutenticadaResposta> tratarApiAutenticada(final ApiAutenticadaException exception,
                                                                           final HttpServletRequest request) {
        LOGGER.warn(
                "api_autenticada_exception method={} codigo={} status={}",
                request.getMethod(),
                exception.getCodigo(),
                exception.getStatusCode()
        );
        return ResponseEntity.status(exception.getStatusCode())
                .body(new ErroApiAutenticadaResposta(
                        exception.getCodigo(),
                        exception.getMessage(),
                        exception.getDetalhes()
                ));
    }

    @ExceptionHandler(VinculoSocialException.class)
    public ResponseEntity<ErroApiAutenticadaResposta> tratarVinculoSocial(
            final VinculoSocialException exception,
            final HttpServletRequest request) {
        HttpStatus status = switch (exception.tipo()) {
            case SOLICITACAO_INVALIDA -> HttpStatus.BAD_REQUEST;
            case CONFLITO -> HttpStatus.CONFLICT;
            case CREDENCIAL_INVALIDA -> HttpStatus.UNAUTHORIZED;
            case SERVICO_EXTERNO_INDISPONIVEL -> HttpStatus.BAD_GATEWAY;
        };
        LOGGER.warn(
                "api_autenticada_vinculo_social method={} codigo={} status={}",
                request.getMethod(),
                exception.codigo(),
                status.value()
        );
        return ResponseEntity.status(status)
                .body(new ErroApiAutenticadaResposta(
                        exception.codigo(),
                        exception.getMessage(),
                        exception.detalhes()
                ));
    }

    @ExceptionHandler(RegistroDispositivoException.class)
    public ResponseEntity<ErroApiAutenticadaResposta> tratarRegistroDispositivo(
            final RegistroDispositivoException exception) {
        return ResponseEntity.status(MapeadorStatusRegistroDispositivo.paraStatus(exception))
                .body(new ErroApiAutenticadaResposta(
                        "api_autenticada_erro",
                        exception.getMessage(),
                        null));
    }

    @ExceptionHandler(CredencialSocialNativaException.class)
    public ResponseEntity<ErroApiAutenticadaResposta> tratarCredencialSocialNativa(
            final CredencialSocialNativaException exception,
            final HttpServletRequest request) {
        HttpStatus status = MapeadorStatusCredencialSocialNativa.paraStatus(exception);
        LOGGER.warn("api_autenticada_response_status method={} status={}", request.getMethod(), status.value());
        return ResponseEntity.status(status)
                .body(new ErroApiAutenticadaResposta("api_autenticada_erro", exception.getMessage(), null));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroApiAutenticadaResposta> tratarResponseStatus(final ResponseStatusException exception,
                                                                           final HttpServletRequest request) {
        String mensagem = Objects.requireNonNullElse(
                exception.getReason(),
                "Não foi possível concluir a solicitação autenticada."
        );
        LOGGER.warn(
                "api_autenticada_response_status method={} status={}",
                request.getMethod(),
                exception.getStatusCode().value()
        );
        return ResponseEntity.status(exception.getStatusCode())
                .body(new ErroApiAutenticadaResposta("api_autenticada_erro", mensagem, null));
    }

    @ExceptionHandler(FornecedorEnvioSmsNaoConfiguradoException.class)
    public ResponseEntity<ErroApiAutenticadaResposta> tratarFornecedorSmsNaoConfigurado(
            final FornecedorEnvioSmsNaoConfiguradoException exception,
            final HttpServletRequest request) {
        LOGGER.warn(
                "api_autenticada_response_status method={} status={}",
                request.getMethod(),
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroApiAutenticadaResposta("api_autenticada_erro", exception.getMessage(), null));
    }
}
