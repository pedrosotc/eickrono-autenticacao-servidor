package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.admin;

import java.util.List;

public record ExclusaoCadastroProdutoApiResposta(
        String correlacaoId,
        boolean dryRun,
        AlvosExclusaoCadastroProdutoApiResposta alvosResolvidos,
        List<ItemPlanoExclusaoCadastroProdutoApiResposta> acoes,
        List<ItemPlanoExclusaoCadastroProdutoApiResposta> preservados,
        List<BloqueioExclusaoCadastroProdutoApiResposta> bloqueios
) {
    public ExclusaoCadastroProdutoApiResposta {
        acoes = List.copyOf(acoes);
        preservados = List.copyOf(preservados);
        bloqueios = List.copyOf(bloqueios);
    }
}
