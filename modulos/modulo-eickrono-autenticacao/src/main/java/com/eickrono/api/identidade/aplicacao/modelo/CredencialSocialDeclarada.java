package com.eickrono.api.identidade.aplicacao.modelo;

public record CredencialSocialDeclarada(
        String nomeUsuarioExterno,
        String nomeCompleto,
        String urlAvatarExterno
) {
}
