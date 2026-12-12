package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Objects;

/** Falhas do caso de uso de exclusão, independentes do protocolo HTTP. */
public final class ExclusaoCadastroProdutoException extends RuntimeException {

    public enum Tipo {
        SOLICITACAO_INVALIDA,
        PLANO_INVALIDO,
        PLANO_DIVERGENTE
    }

    private final Tipo tipo;

    public ExclusaoCadastroProdutoException(final Tipo tipo, final String mensagem) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"));
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
    }

    public ExclusaoCadastroProdutoException(final Tipo tipo, final String mensagem, final Throwable causa) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"), causa);
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
    }

    public Tipo tipo() {
        return tipo;
    }
}
