package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException;
import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException;
import com.eickrono.api.identidade.aplicacao.excecao.FalhaProvisionamentoPerfilSistemaException;
import com.eickrono.api.identidade.aplicacao.excecao.FornecedorEnvioSmsNaoConfiguradoException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException;
import com.eickrono.api.identidade.aplicacao.excecao.SegurancaAplicativoReprovadaException;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.ErroFluxoPublicoApiResposta;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(assignableTypes = {FluxoPublicoController.class, RegistroDispositivoController.class})
public class FluxoPublicoExceptionHandler {

    @ExceptionHandler(FluxoPublicoException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarFluxoPublico(final FluxoPublicoException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(new ErroFluxoPublicoApiResposta(
                        exception.getCodigo(),
                        exception.getMessage(),
                        exception.getDetalhes()
                ));
    }

    @ExceptionHandler(SegurancaAplicativoReprovadaException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarSegurancaAplicativoReprovada(
            final SegurancaAplicativoReprovadaException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErroFluxoPublicoApiResposta(
                        "seguranca_aplicativo_reprovada",
                        exception.getMessage(),
                        exception.detalhes()
                ));
    }

    @ExceptionHandler(CadastroContaInternaException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarCadastroContaInterna(
            final CadastroContaInternaException exception) {
        return ResponseEntity.status(MapeadorStatusCadastroContaInterna.paraStatus(exception))
                .body(new ErroFluxoPublicoApiResposta(
                        "fluxo_publico_erro",
                        Objects.requireNonNullElse(exception.getMessage(), "Não foi possível concluir a solicitação."),
                        null));
    }

    @ExceptionHandler(FalhaProvisionamentoPerfilSistemaException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarFalhaProvisionamentoPerfilSistema(
            final FalhaProvisionamentoPerfilSistemaException exception) {
        return ResponseEntity.status(MapeadorStatusCadastroContaInterna.paraStatus(exception))
                .body(new ErroFluxoPublicoApiResposta(
                        "fluxo_publico_erro",
                        Objects.requireNonNullElse(exception.getMessage(), "Não foi possível concluir a solicitação."),
                        null));
    }

    @ExceptionHandler(RegistroDispositivoException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarRegistroDispositivo(
            final RegistroDispositivoException exception) {
        String codigo = exception.tipo() == RegistroDispositivoException.Tipo.DISPOSITIVO_NAO_LIBERADO
                ? "dispositivo_nao_liberado"
                : "fluxo_publico_erro";
        return ResponseEntity.status(MapeadorStatusRegistroDispositivo.paraStatus(exception))
                .body(new ErroFluxoPublicoApiResposta(
                        codigo,
                        exception.getMessage(),
                        null));
    }

    @ExceptionHandler(CredencialSocialNativaException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarCredencialSocialNativa(
            final CredencialSocialNativaException exception) {
        return ResponseEntity.status(MapeadorStatusCredencialSocialNativa.paraStatus(exception))
                .body(new ErroFluxoPublicoApiResposta("fluxo_publico_erro", exception.getMessage(), null));
    }

    @ExceptionHandler(RecuperacaoSenhaException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarRecuperacaoSenha(
            final RecuperacaoSenhaException exception) {
        return ResponseEntity.status(MapeadorStatusRecuperacaoSenha.paraStatus(exception))
                .body(new ErroFluxoPublicoApiResposta("fluxo_publico_erro", exception.getMessage(), null));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarResponseStatus(final ResponseStatusException exception) {
        String mensagem = Objects.requireNonNullElse(exception.getReason(), "Não foi possível concluir a solicitação.");
        return ResponseEntity.status(exception.getStatusCode())
                .body(new ErroFluxoPublicoApiResposta("fluxo_publico_erro", mensagem, null));
    }

    @ExceptionHandler(FornecedorEnvioSmsNaoConfiguradoException.class)
    public ResponseEntity<ErroFluxoPublicoApiResposta> tratarFornecedorSmsNaoConfigurado(
            final FornecedorEnvioSmsNaoConfiguradoException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroFluxoPublicoApiResposta("fluxo_publico_erro", exception.getMessage(), null));
    }
}
