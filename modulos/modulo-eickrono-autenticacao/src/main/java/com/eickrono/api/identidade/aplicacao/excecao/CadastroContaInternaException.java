package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Objects;

/** Falhas do caso de uso de cadastro, independentes do protocolo HTTP. */
public final class CadastroContaInternaException extends RuntimeException {

    public enum Tipo {
        SOLICITACAO_INVALIDA,
        CADASTRO_NAO_ENCONTRADO,
        LIMITE_ATINGIDO,
        CODIGO_EXPIRADO,
        CODIGO_INVALIDO,
        FALHA_INTERNA
    }

    private final Tipo tipo;

    public CadastroContaInternaException(final Tipo tipo, final String mensagem) {
        this(tipo, mensagem, null);
    }

    public CadastroContaInternaException(final Tipo tipo, final String mensagem, final Throwable causa) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"), causa);
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
    }

    public Tipo tipo() {
        return tipo;
    }
}
