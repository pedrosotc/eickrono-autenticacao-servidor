package com.eickrono.api.identidade.aplicacao.excecao;

import java.util.Map;
import java.util.Objects;

/** Informa que os sinais de segurança do aplicativo reprovaram a operação. */
public final class SegurancaAplicativoReprovadaException extends RuntimeException {

    private final Map<String, Object> detalhes;

    public SegurancaAplicativoReprovadaException(final String mensagem, final Map<String, Object> detalhes) {
        super(Objects.requireNonNull(mensagem, "mensagem é obrigatória"));
        this.detalhes = Map.copyOf(Objects.requireNonNull(detalhes, "detalhes são obrigatórios"));
    }

    public Map<String, Object> detalhes() {
        return detalhes;
    }
}
