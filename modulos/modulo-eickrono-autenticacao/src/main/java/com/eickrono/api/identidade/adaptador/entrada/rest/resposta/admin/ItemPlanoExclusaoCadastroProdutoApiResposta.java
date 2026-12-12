package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin;

public record ItemPlanoExclusaoCadastroProdutoApiResposta(
        String sistema,
        String tipo,
        String recurso,
        long quantidade
) {
}
