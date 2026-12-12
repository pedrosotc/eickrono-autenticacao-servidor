package com.eickrono.api.identidade.aplicacao.servico;

import java.util.Objects;

public final class DerivacaoSenhaKeycloak {

    private DerivacaoSenhaKeycloak() {
    }

    public static String derivar(final String senhaPura, final long createdTimestamp, final String pepper) {
        if (pepper == null || pepper.trim().isEmpty()) {
            throw new IllegalStateException("EICKRONO_PASSWORD_PEPPER é obrigatório para derivar a senha.");
        }
        if (createdTimestamp <= 0L) {
            throw new IllegalStateException("createdTimestamp é obrigatório para derivar a senha.");
        }
        return Objects.requireNonNull(senhaPura, "senhaPura é obrigatória")
                + pepper
                + Long.toString(createdTimestamp);
    }
}
