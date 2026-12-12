package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Objects;

/** Falhas do fluxo de recuperação de senha, independentes do protocolo HTTP. */
public final class RecuperacaoSenhaException extends RuntimeException {

    public enum Tipo {
        SOLICITACAO_INVALIDA,
        FLUXO_NAO_ENCONTRADO,
        CONFLITO,
        CODIGO_EXPIRADO,
        LIMITE_ATINGIDO,
        DADO_INVALIDO
    }

    private final Tipo tipo;

    public RecuperacaoSenhaException(final Tipo tipo, final String mensagem) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"));
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
    }

    public Tipo tipo() {
        return tipo;
    }
}
