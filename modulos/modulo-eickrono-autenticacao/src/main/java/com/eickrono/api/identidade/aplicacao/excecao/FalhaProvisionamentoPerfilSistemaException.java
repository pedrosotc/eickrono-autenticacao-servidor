package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Objects;

/** Falha recebida do serviço de provisionamento de perfil. */
public final class FalhaProvisionamentoPerfilSistemaException extends RuntimeException {

    public enum Tipo {
        TRANSITORIA,
        DEFINITIVA
    }

    private final Tipo tipo;
    private final int codigoResposta;

    public FalhaProvisionamentoPerfilSistemaException(final Tipo tipo,
                                                       final int codigoResposta,
                                                       final String mensagem,
                                                       final Throwable causa) {
        super(mensagem, causa);
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
        this.codigoResposta = codigoResposta;
    }

    public Tipo tipo() {
        return tipo;
    }

    public int codigoResposta() {
        return codigoResposta;
    }
}
