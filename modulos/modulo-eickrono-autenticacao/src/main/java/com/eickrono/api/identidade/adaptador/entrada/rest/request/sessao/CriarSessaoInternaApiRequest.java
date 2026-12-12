package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;

public record CriarSessaoInternaApiRequest(
        @NotBlank String login,
        @NotBlank String senha
) {
}
