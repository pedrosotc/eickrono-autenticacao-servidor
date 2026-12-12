package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;

public record VincularIdentidadeFederadaInternaApiRequest(
        @NotBlank String aliasProvedor,
        @NotBlank String identificadorExterno,
        String nomeUsuarioExterno
) {
}
