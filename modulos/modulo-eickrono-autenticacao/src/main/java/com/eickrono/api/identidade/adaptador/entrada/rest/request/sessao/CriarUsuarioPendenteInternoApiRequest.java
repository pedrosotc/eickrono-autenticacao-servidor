package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;

public record CriarUsuarioPendenteInternoApiRequest(
        @NotBlank String nomeCompleto,
        @NotBlank String usuarioAutenticacao,
        @NotBlank String emailPrincipal,
        @NotBlank String senhaPura
) {
}
