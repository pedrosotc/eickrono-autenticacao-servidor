package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;

public record CriarSessaoSocialInternaApiRequest(
        @NotBlank String provedor,
        @NotBlank String tokenExterno
) {
}
