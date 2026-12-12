package com.eickrono.api.identidade.adaptador.entrada.rest.request.cadastro;

import jakarta.validation.constraints.NotBlank;

public record ConfirmarEmailCadastroInternoApiRequest(
        @NotBlank String codigo
) {
}
