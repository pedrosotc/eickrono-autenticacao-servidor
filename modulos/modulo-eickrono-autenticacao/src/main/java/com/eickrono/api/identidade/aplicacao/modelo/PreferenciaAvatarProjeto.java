package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.OffsetDateTime;

/** Representa a preferência de avatar de uma pessoa em um projeto. */
public record PreferenciaAvatarProjeto(
        String origem,
        String url,
        String provedorSocial,
        String versao,
        OffsetDateTime atualizadoEm
) {
    public static PreferenciaAvatarProjeto vazia() {
        return new PreferenciaAvatarProjeto(null, null, null, null, null);
    }

    public static PreferenciaAvatarProjeto nenhuma() {
        return new PreferenciaAvatarProjeto("NENHUM", null, null, null, null);
    }
}
