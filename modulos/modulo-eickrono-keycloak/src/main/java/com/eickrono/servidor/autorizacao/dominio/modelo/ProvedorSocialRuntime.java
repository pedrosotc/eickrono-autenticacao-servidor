package com.eickrono.servidor.autorizacao.dominio.modelo;

import java.util.Objects;

/**
 * Representa a disponibilidade de um provedor social no domínio de autorização.
 *
 * @param alias identificador canônico do provedor social.
 * @param habilitado indica se o provedor pode participar do login.
 */
public record ProvedorSocialRuntime(
        String alias,
        boolean habilitado) {

    /**
     * Valida o identificador do provedor social.
     *
     * @throws NullPointerException quando {@code alias} for nulo.
     */
    public ProvedorSocialRuntime {
        Objects.requireNonNull(alias, "O alias do provedor não pode ser nulo.");
    }
}
