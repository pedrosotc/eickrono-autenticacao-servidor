package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Objects;

/** Falhas do fluxo de registro de dispositivo, independentes do protocolo HTTP. */
public final class RegistroDispositivoException extends RuntimeException {

    public enum Tipo {
        SOLICITACAO_INVALIDA,
        REGISTRO_NAO_ENCONTRADO,
        REGISTRO_EM_CONFLITO,
        REGISTRO_EXPIRADO,
        FALHA_INTERNA,
        LIMITE_REENVIO_ATINGIDO,
        CODIGO_BLOQUEADO,
        CODIGO_INVALIDO,
        USO_OFFLINE_DESABILITADO,
        RECONCILIACAO_OFFLINE_BLOQUEADA,
        DISPOSITIVO_NAO_LIBERADO
    }

    private final Tipo tipo;

    public RegistroDispositivoException(final Tipo tipo, final String mensagem) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"));
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
    }

    public Tipo tipo() {
        return tipo;
    }
}
