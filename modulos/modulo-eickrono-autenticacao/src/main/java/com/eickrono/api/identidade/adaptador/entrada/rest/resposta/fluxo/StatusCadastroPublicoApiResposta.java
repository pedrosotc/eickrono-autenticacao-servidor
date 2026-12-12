package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo;

public record StatusCadastroPublicoApiResposta(
        String cadastroId,
        String emailPrincipal,
        String telefonePrincipal,
        boolean emailConfirmado,
        boolean telefoneConfirmado,
        boolean telefoneObrigatorio,
        boolean liberadoParaLogin,
        String proximoPasso
) {
}
