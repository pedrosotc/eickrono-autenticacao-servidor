package com.eickrono.api.identidade.aplicacao.modelo;

import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;

/** Dados persistidos que autorizam uma execução de exclusão. */
public record ExclusaoCadastroProdutoDryRunAprovado(
        String produto,
        String usuarioPublicoProduto,
        String perfilProdutoId,
        boolean dryRun,
        String status,
        ExclusaoCadastroProdutoResultado plano
) {
}
