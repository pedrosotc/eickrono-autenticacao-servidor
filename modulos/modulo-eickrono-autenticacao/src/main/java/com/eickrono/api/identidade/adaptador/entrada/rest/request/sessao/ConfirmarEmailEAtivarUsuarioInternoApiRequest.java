package com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record ConfirmarEmailEAtivarUsuarioInternoApiRequest(
        @NotBlank String nomeCompleto,
        LocalDate dataNascimento
) {
}
