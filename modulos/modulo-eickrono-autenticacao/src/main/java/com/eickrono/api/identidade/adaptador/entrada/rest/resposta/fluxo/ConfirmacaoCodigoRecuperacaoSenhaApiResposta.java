package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo;

public record ConfirmacaoCodigoRecuperacaoSenhaApiResposta(
        String fluxoId,
        boolean codigoConfirmado,
        boolean podeDefinirSenha
) {
}
