package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException;
import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

class CadastroContaInternaExceptionHandlerTest {

    private final CadastroContaInternaExceptionHandler handler = new CadastroContaInternaExceptionHandler();

    @Test
    void deveRetornarProblemDetailComStatusMensagemEEndpoint() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/interna/cadastros");

        var resposta = handler.tratarCadastroContaInterna(
                new CadastroContaInternaException(
                        CadastroContaInternaException.Tipo.SOLICITACAO_INVALIDA,
                        "O cadastroId é obrigatório."
                ),
                request
        );

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(resposta.getBody().getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(resposta.getBody().getDetail()).isEqualTo("O cadastroId é obrigatório.");
        assertThat(resposta.getBody().getInstance()).hasToString("/api/interna/cadastros");
    }

    @Test
    void deveMapearFalhaInternaCompensadaParaErroInternoSemPerderACausa() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/interna/cadastros");
        IllegalStateException causa = new IllegalStateException("falha no envio");
        CadastroContaInternaException falha = new CadastroContaInternaException(
                CadastroContaInternaException.Tipo.FALHA_INTERNA,
                "Não foi possível concluir o cadastro.",
                causa
        );

        var resposta = handler.tratarCadastroContaInterna(falha, request);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().getDetail()).isEqualTo("Não foi possível concluir o cadastro.");
        assertThat(falha.getCause()).isSameAs(causa);
    }

    @Test
    void deveConverterFalhaDePoliticaDeSenhaEmProblemDetail() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/interna/cadastros");

        var resposta = handler.tratarRecuperacaoSenha(
                new RecuperacaoSenhaException(
                        RecuperacaoSenhaException.Tipo.DADO_INVALIDO,
                        "A senha informada não atende à política."),
                request
        );

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().getDetail()).isEqualTo("A senha informada não atende à política.");
    }
}
