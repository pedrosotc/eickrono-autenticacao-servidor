package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import org.springframework.http.HttpStatus;

/** Converte as falhas do caso de uso nos status HTTP já usados pela API. */
public final class MapeadorStatusRegistroDispositivo {

    private MapeadorStatusRegistroDispositivo() {
    }

    public static HttpStatus paraStatus(final RegistroDispositivoException exception) {
        return switch (exception.tipo()) {
            case SOLICITACAO_INVALIDA -> HttpStatus.BAD_REQUEST;
            case REGISTRO_NAO_ENCONTRADO -> HttpStatus.NOT_FOUND;
            case REGISTRO_EM_CONFLITO -> HttpStatus.CONFLICT;
            case REGISTRO_EXPIRADO -> HttpStatus.GONE;
            case FALHA_INTERNA -> HttpStatus.INTERNAL_SERVER_ERROR;
            case LIMITE_REENVIO_ATINGIDO -> HttpStatus.TOO_MANY_REQUESTS;
            case CODIGO_BLOQUEADO -> HttpStatus.LOCKED;
            case CODIGO_INVALIDO -> HttpStatus.UNAUTHORIZED;
            case USO_OFFLINE_DESABILITADO -> HttpStatus.FORBIDDEN;
            case RECONCILIACAO_OFFLINE_BLOQUEADA, DISPOSITIVO_NAO_LIBERADO -> HttpStatus.LOCKED;
        };
    }
}
