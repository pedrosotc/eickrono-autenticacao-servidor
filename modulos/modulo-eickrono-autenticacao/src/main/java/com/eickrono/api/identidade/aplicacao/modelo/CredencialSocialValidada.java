package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.Locale;

public record CredencialSocialValidada(
        String provedor,
        String identificadorExterno,
        String email,
        String nomeUsuarioExterno,
        String nomeCompleto,
        String urlAvatarExterno
) {

    public CredencialSocialValidada {
        provedor = normalizarObrigatorio(provedor, "provedor");
        identificadorExterno = normalizarObrigatorio(identificadorExterno, "identificadorExterno");
        email = normalizarEmail(email);
        nomeUsuarioExterno = normalizarOpcional(nomeUsuarioExterno);
        nomeCompleto = normalizarOpcional(nomeCompleto);
        urlAvatarExterno = normalizarOpcional(urlAvatarExterno);
    }

    private static String normalizarObrigatorio(final String valor, final String nomeCampo) {
        String normalizado = valor == null ? "" : valor.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " é obrigatório");
        }
        return normalizado;
    }

    private static String normalizarEmail(final String valor) {
        String normalizado = normalizarOpcional(valor);
        return normalizado == null ? null : normalizado.toLowerCase(Locale.ROOT);
    }

    private static String normalizarOpcional(final String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }
}
