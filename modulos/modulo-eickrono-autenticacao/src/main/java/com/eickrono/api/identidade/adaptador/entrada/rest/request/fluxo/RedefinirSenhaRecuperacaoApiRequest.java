package com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo;

import jakarta.validation.constraints.NotBlank;

public record RedefinirSenhaRecuperacaoApiRequest(
        @NotBlank String senha,
        @NotBlank String confirmacaoSenha
) {
}
