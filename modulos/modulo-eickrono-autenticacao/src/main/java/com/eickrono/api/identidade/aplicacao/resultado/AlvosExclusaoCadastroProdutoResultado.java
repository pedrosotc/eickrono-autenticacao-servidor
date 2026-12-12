package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/** @param produto produto alvo @param usuarioPublicoProduto usuário no produto @param perfilProdutoId perfil alvo @param usuariosAutenticacaoIds usuários centrais @param vinculosProdutoIds vínculos no produto */
public record AlvosExclusaoCadastroProdutoResultado(String produto, String usuarioPublicoProduto, String perfilProdutoId,
                                                     List<String> usuariosAutenticacaoIds, List<String> vinculosProdutoIds) {

    public AlvosExclusaoCadastroProdutoResultado {
        usuariosAutenticacaoIds = List.copyOf(usuariosAutenticacaoIds);
        vinculosProdutoIds = List.copyOf(vinculosProdutoIds);
    }
}
