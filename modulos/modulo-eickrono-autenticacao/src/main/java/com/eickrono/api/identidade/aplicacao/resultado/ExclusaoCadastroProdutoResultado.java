package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/** @param correlacaoId identificador auditável da operação @param dryRun indica planejamento @param alvosResolvidos alvos encontrados @param acoes ações previstas ou executadas @param preservados dados preservados @param bloqueios impedimentos encontrados */
public record ExclusaoCadastroProdutoResultado(String correlacaoId, boolean dryRun,
        AlvosExclusaoCadastroProdutoResultado alvosResolvidos,
        List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
        List<ItemPlanoExclusaoCadastroProdutoResultado> preservados,
        List<BloqueioExclusaoCadastroProdutoResultado> bloqueios) {

    public ExclusaoCadastroProdutoResultado {
        acoes = List.copyOf(acoes);
        preservados = List.copyOf(preservados);
        bloqueios = List.copyOf(bloqueios);
    }
}
