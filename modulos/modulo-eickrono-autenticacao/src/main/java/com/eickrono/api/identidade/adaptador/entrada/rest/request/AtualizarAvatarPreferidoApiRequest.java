package com.eickrono.api.identidade.adaptador.entrada.rest.request;

import jakarta.validation.constraints.NotBlank;

public record AtualizarAvatarPreferidoApiRequest(
        @NotBlank String aplicacaoId,
        @NotBlank String origem,
        String provedor,
        String url
) {
}
