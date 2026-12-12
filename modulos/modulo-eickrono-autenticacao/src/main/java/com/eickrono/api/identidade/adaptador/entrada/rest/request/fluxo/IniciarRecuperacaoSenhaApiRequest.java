package com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo;

import jakarta.validation.constraints.NotBlank;

public record IniciarRecuperacaoSenhaApiRequest(
        @NotBlank String emailPrincipal
) {
}
