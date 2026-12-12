package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin;

import java.util.List;

public record AlvosExclusaoCadastroProdutoApiResposta(
        String produto,
        String usuarioPublicoProduto,
        String perfilProdutoId,
        List<String> usuariosAutenticacaoIds,
        List<String> vinculosProdutoIds
) {
    public AlvosExclusaoCadastroProdutoApiResposta {
        usuariosAutenticacaoIds = List.copyOf(usuariosAutenticacaoIds);
        vinculosProdutoIds = List.copyOf(vinculosProdutoIds);
    }
}
