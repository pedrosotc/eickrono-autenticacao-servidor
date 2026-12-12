package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;

public record RenovarSessaoInternaApiRequest(
        @NotBlank String refreshToken,
        String tokenDispositivo
) {
}
