package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialNativaException;
import org.springframework.http.HttpStatus;

/** Converte falhas de credenciais sociais nativas nos status HTTP da API. */
public final class MapeadorStatusCredencialSocialNativa {

    private MapeadorStatusCredencialSocialNativa() {
    }

    public static HttpStatus paraStatus(final CredencialSocialNativaException exception) {
        return switch (exception.tipo()) {
            case SOLICITACAO_INVALIDA -> HttpStatus.BAD_REQUEST;
            case CREDENCIAL_INVALIDA -> HttpStatus.UNAUTHORIZED;
            case FALHA_INTERNA -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
