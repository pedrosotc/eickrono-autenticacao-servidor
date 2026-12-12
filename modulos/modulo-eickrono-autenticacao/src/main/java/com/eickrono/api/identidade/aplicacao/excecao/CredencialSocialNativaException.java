package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Objects;

/** Falhas de validação de credenciais sociais nativas, independentes do protocolo HTTP. */
public final class CredencialSocialNativaException extends RuntimeException {

    public enum Tipo {
        SOLICITACAO_INVALIDA,
        CREDENCIAL_INVALIDA,
        FALHA_INTERNA
    }

    private final Tipo tipo;

    public CredencialSocialNativaException(final Tipo tipo, final String mensagem) {
        this(tipo, mensagem, null);
    }

    public CredencialSocialNativaException(final Tipo tipo, final String mensagem, final Throwable causa) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"), causa);
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
    }

    public Tipo tipo() {
        return tipo;
    }
}
