package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo;

public record DisponibilidadeUsuarioCadastroApiResposta(
        String usuario,
        boolean disponivel
) {
}
