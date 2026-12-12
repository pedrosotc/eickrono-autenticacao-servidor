package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao;

import com.eickrono.api.identidade.aplicacao.modelo.UsuarioCadastroKeycloakExistente;

public record UsuarioSessaoInternaApiResposta(
        String subjectRemoto,
        String emailPrincipal,
        boolean emailVerificado,
        boolean habilitado,
        long createdTimestamp
) {

    public static UsuarioSessaoInternaApiResposta de(final UsuarioCadastroKeycloakExistente usuario) {
        return new UsuarioSessaoInternaApiResposta(
                usuario.subjectRemoto(),
                usuario.emailPrincipal(),
                usuario.emailVerificado(),
                usuario.habilitado(),
                usuario.createdTimestamp()
        );
    }
}
