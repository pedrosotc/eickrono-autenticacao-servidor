package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.cadastro;

public record DisponibilidadePerfilSistemaInternaApiResposta(
        String identificadorPublicoSistema,
        boolean disponivel
) {
}
