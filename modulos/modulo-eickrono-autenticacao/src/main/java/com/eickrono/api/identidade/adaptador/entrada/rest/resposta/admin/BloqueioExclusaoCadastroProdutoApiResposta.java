package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin;

public record BloqueioExclusaoCadastroProdutoApiResposta(
        String sistema,
        String codigo,
        String detalhe
) {
}
