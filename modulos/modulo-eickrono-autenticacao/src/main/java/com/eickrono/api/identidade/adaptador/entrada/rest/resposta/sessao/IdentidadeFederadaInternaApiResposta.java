package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.sessao;

public record IdentidadeFederadaInternaApiResposta(
        String aliasProvedor,
        String identificadorExterno,
        String nomeUsuarioExterno
) {
}
