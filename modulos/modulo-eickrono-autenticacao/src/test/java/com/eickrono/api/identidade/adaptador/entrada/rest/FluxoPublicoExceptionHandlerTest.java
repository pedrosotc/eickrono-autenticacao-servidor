package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException;
import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException;
import com.eickrono.api.identidade.aplicacao.excecao.FalhaProvisionamentoPerfilSistemaException;
import com.eickrono.api.identidade.aplicacao.excecao.FornecedorEnvioSmsNaoConfiguradoException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException;
import com.eickrono.api.identidade.aplicacao.excecao.SegurancaAplicativoReprovadaException;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.ErroFluxoPublicoApiResposta;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class FluxoPublicoExceptionHandlerTest {

    private final FluxoPublicoExceptionHandler handler = new FluxoPublicoExceptionHandler();

    @Test
    void devePreservarCodigoMensagemEDetalhesDoFluxoPublico() {
        FluxoPublicoException exception = new FluxoPublicoException(
                HttpStatus.CONFLICT.value(),
                "social_sem_conta_local",
                "A rede social autenticou, mas ainda nao existe conta local pronta.",
                Map.of("acaoSugerida", "ENTRAR_E_VINCULAR")
        );

        var resposta = handler.tratarFluxoPublico(exception);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        ErroFluxoPublicoApiResposta corpo = resposta.getBody();
        assertThat(corpo).isNotNull();
        ErroFluxoPublicoApiResposta corpoNaoNulo = Objects.requireNonNull(corpo);
        assertThat(corpoNaoNulo.codigo()).isEqualTo("social_sem_conta_local");
        assertThat(corpoNaoNulo.mensagem()).isEqualTo("A rede social autenticou, mas ainda nao existe conta local pronta.");
        assertThat(corpoNaoNulo.detalhes()).containsEntry("acaoSugerida", "ENTRAR_E_VINCULAR");
    }

    @Test
    void deveMapearReprovacaoDeSegurancaDoAplicativoComoForbidden() {
        var resposta = handler.tratarSegurancaAplicativoReprovada(
                new SegurancaAplicativoReprovadaException(
                        "Não foi possível validar a segurança do aplicativo nesta operação.",
                        Map.of("aplicacaoId", "thimisu", "scoreRisco", 85)
                ));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().codigo()).isEqualTo("seguranca_aplicativo_reprovada");
        assertThat(resposta.getBody().detalhes()).containsEntry("scoreRisco", 85);
    }

    @Test
    void deveMapearResponseStatusParaErroPublicoGenerico() {
        ResponseStatusException exception = new ResponseStatusException(
                HttpStatus.LOCKED,
                "Este dispositivo nao esta liberado para uso com a conta."
        );

        var resposta = handler.tratarResponseStatus(exception);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.LOCKED);
        ErroFluxoPublicoApiResposta corpo = resposta.getBody();
        assertThat(corpo).isNotNull();
        ErroFluxoPublicoApiResposta corpoNaoNulo = Objects.requireNonNull(corpo);
        assertThat(corpoNaoNulo.codigo()).isEqualTo("fluxo_publico_erro");
        assertThat(corpoNaoNulo.mensagem()).isEqualTo("Este dispositivo nao esta liberado para uso com a conta.");
        assertThat(corpoNaoNulo.detalhes()).isNull();
    }

    @Test
    void deveMapearFalhaDeCredencialSocialNativaParaUnauthorized() {
        var resposta = handler.tratarCredencialSocialNativa(new CredencialSocialNativaException(
                CredencialSocialNativaException.Tipo.CREDENCIAL_INVALIDA,
                "Credencial Apple inválida."));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().codigo()).isEqualTo("fluxo_publico_erro");
        assertThat(resposta.getBody().mensagem()).isEqualTo("Credencial Apple inválida.");
    }

    @Test
    void devePreservarStatusDoFluxoDeRecuperacaoDeSenha() {
        assertThat(handler.tratarRecuperacaoSenha(new RecuperacaoSenhaException(
                RecuperacaoSenhaException.Tipo.CODIGO_EXPIRADO,
                "O código de recuperação expirou.")).getStatusCode())
                .isEqualTo(HttpStatus.GONE);
        assertThat(handler.tratarRecuperacaoSenha(new RecuperacaoSenhaException(
                RecuperacaoSenhaException.Tipo.FLUXO_NAO_ENCONTRADO,
                "Fluxo de recuperação não encontrado.")).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(handler.tratarRecuperacaoSenha(new RecuperacaoSenhaException(
                RecuperacaoSenhaException.Tipo.LIMITE_ATINGIDO,
                "Limite de reenvios atingido.")).getStatusCode())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(handler.tratarRecuperacaoSenha(new RecuperacaoSenhaException(
                RecuperacaoSenhaException.Tipo.DADO_INVALIDO,
                "Código inválido.")).getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    void deveMapearFornecedorSmsNaoConfiguradoComoErroPublicoInterno() {
        FornecedorEnvioSmsNaoConfiguradoException exception =
                new FornecedorEnvioSmsNaoConfiguradoException("inexistente");

        var resposta = handler.tratarFornecedorSmsNaoConfigurado(exception);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        ErroFluxoPublicoApiResposta corpo = resposta.getBody();
        assertThat(corpo).isNotNull();
        ErroFluxoPublicoApiResposta corpoNaoNulo = Objects.requireNonNull(corpo);
        assertThat(corpoNaoNulo.codigo()).isEqualTo("fluxo_publico_erro");
        assertThat(corpoNaoNulo.mensagem()).isEqualTo("Fornecedor de SMS não configurado: inexistente");
        assertThat(corpoNaoNulo.detalhes()).isNull();
    }

    @Test
    void deveMapearRegistroExpiradoComoGone() {
        var resposta = handler.tratarRegistroDispositivo(new RegistroDispositivoException(
                RegistroDispositivoException.Tipo.REGISTRO_EXPIRADO,
                "Registro expirado"));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.GONE);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().codigo()).isEqualTo("fluxo_publico_erro");
        assertThat(resposta.getBody().mensagem()).isEqualTo("Registro expirado");
    }

    @Test
    void deveMapearCodigoDeVerificacaoInvalidoComoUnauthorized() {
        var resposta = handler.tratarRegistroDispositivo(new RegistroDispositivoException(
                RegistroDispositivoException.Tipo.CODIGO_INVALIDO,
                "Código inválido"));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().mensagem()).isEqualTo("Código inválido");
    }

    @Test
    void deveMapearUsoOfflineDesabilitadoComoForbidden() {
        var resposta = handler.tratarRegistroDispositivo(new RegistroDispositivoException(
                RegistroDispositivoException.Tipo.USO_OFFLINE_DESABILITADO,
                "Uso offline desabilitado pela politica do servidor"));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().mensagem()).isEqualTo("Uso offline desabilitado pela politica do servidor");
    }

    @Test
    void deveMapearReconciliacaoOfflineBloqueadaComoLocked() {
        var resposta = handler.tratarRegistroDispositivo(new RegistroDispositivoException(
                RegistroDispositivoException.Tipo.RECONCILIACAO_OFFLINE_BLOQUEADA,
                "Token de dispositivo inválido para reconciliação offline"));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.LOCKED);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().mensagem())
                .isEqualTo("Token de dispositivo inválido para reconciliação offline");
    }

    @Test
    void devePreservarCodigoPublicoAoBloquearDispositivoNaoLiberado() {
        var resposta = handler.tratarRegistroDispositivo(new RegistroDispositivoException(
                RegistroDispositivoException.Tipo.DISPOSITIVO_NAO_LIBERADO,
                "Este dispositivo não está liberado para uso com a conta."));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.LOCKED);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().codigo()).isEqualTo("dispositivo_nao_liberado");
        assertThat(resposta.getBody().mensagem())
                .isEqualTo("Este dispositivo não está liberado para uso com a conta.");
    }

    @Test
    void deveMapearLimiteDoCadastroComoTooManyRequests() {
        var resposta = handler.tratarCadastroContaInterna(new CadastroContaInternaException(
                CadastroContaInternaException.Tipo.LIMITE_ATINGIDO,
                "O limite de tentativas de confirmação foi atingido."
        ));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().mensagem()).isEqualTo("O limite de tentativas de confirmação foi atingido.");
    }

    @Test
    void devePreservarStatusDeFalhaDeProvisionamentoDoProduto() {
        var resposta = handler.tratarFalhaProvisionamentoPerfilSistema(
                new FalhaProvisionamentoPerfilSistemaException(
                        FalhaProvisionamentoPerfilSistemaException.Tipo.DEFINITIVA,
                        HttpStatus.CONFLICT.value(),
                        "O perfil local do produto entrou em conflito.",
                        null
                )
        );

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().mensagem()).isEqualTo("O perfil local do produto entrou em conflito.");
    }
}
