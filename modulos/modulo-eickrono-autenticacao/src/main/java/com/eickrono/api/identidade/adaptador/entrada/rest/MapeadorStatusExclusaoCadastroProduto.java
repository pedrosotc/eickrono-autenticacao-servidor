package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException;
import org.springframework.http.HttpStatus;

/** Converte falhas do caso de uso nos status HTTP já usados pela API. */
public final class MapeadorStatusExclusaoCadastroProduto {

    private MapeadorStatusExclusaoCadastroProduto() {
    }

    public static HttpStatus paraStatus(final ExclusaoCadastroProdutoException exception) {
        return switch (exception.tipo()) {
            case SOLICITACAO_INVALIDA -> HttpStatus.BAD_REQUEST;
            case PLANO_INVALIDO -> HttpStatus.UNPROCESSABLE_ENTITY;
            case PLANO_DIVERGENTE -> HttpStatus.CONFLICT;
        };
    }
}
