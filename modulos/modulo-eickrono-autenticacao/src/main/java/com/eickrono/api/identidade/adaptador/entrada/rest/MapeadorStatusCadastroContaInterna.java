package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException;
import com.eickrono.api.identidade.aplicacao.excecao.FalhaProvisionamentoPerfilSistemaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/** Converte falhas do cadastro nos status HTTP preservados pela API. */
public final class MapeadorStatusCadastroContaInterna {

    private MapeadorStatusCadastroContaInterna() {
    }

    public static HttpStatus paraStatus(final CadastroContaInternaException exception) {
        return switch (exception.tipo()) {
            case SOLICITACAO_INVALIDA -> HttpStatus.BAD_REQUEST;
            case CADASTRO_NAO_ENCONTRADO -> HttpStatus.NOT_FOUND;
            case LIMITE_ATINGIDO -> HttpStatus.TOO_MANY_REQUESTS;
            case CODIGO_EXPIRADO -> HttpStatus.GONE;
            case CODIGO_INVALIDO -> HttpStatus.UNPROCESSABLE_ENTITY;
            case FALHA_INTERNA -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    public static HttpStatusCode paraStatus(final FalhaProvisionamentoPerfilSistemaException exception) {
        return HttpStatusCode.valueOf(exception.codigoResposta());
    }
}
