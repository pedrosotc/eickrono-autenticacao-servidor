package com.eickrono.api.identidade.adaptador.entrada.rest.request;

import jakarta.validation.constraints.NotBlank;

public record VincularRedeSocialApiRequest(
        @NotBlank String tokenExterno,
        String nonceEsperado,
        String aplicacaoId,
        String nomeExibicaoExterno,
        String urlAvatarExterno,
        String nomeUsuarioExterno,
        String nomeCompleto,
        Boolean avatarPreferido
) {
}
