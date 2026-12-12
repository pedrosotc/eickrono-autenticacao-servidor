package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;

public record UsuarioPendenteInternoApiResposta(
        String subjectRemoto,
        String emailPrincipal,
        String nomeCompleto
) {

    public static UsuarioPendenteInternoApiResposta de(final CadastroKeycloakProvisionado cadastro) {
        return new UsuarioPendenteInternoApiResposta(
                cadastro.subjectRemoto(),
                cadastro.emailPrincipal(),
                cadastro.nomeCompleto()
        );
    }
}
