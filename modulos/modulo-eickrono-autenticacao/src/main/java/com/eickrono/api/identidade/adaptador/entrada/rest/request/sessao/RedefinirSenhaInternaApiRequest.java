package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;

public record RedefinirSenhaInternaApiRequest(@NotBlank String senha) {
}
