package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.RecuperacaoSenhaException;
import org.springframework.http.HttpStatus;

/** Converte falhas da recuperação de senha nos status HTTP já usados pela API. */
public final class MapeadorStatusRecuperacaoSenha {

    private MapeadorStatusRecuperacaoSenha() {
    }

    public static HttpStatus paraStatus(final RecuperacaoSenhaException exception) {
        return switch (exception.tipo()) {
            case SOLICITACAO_INVALIDA -> HttpStatus.BAD_REQUEST;
            case FLUXO_NAO_ENCONTRADO -> HttpStatus.NOT_FOUND;
            case CONFLITO -> HttpStatus.CONFLICT;
            case CODIGO_EXPIRADO -> HttpStatus.GONE;
            case LIMITE_ATINGIDO -> HttpStatus.TOO_MANY_REQUESTS;
            case DADO_INVALIDO -> HttpStatus.UNPROCESSABLE_ENTITY;
        };
    }
}
