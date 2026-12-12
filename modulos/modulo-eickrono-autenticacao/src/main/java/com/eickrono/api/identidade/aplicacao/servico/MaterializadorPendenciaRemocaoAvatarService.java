package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import java.util.List;

public interface MaterializadorPendenciaRemocaoAvatarService {

    Resultado materializar(String correlacaoId, String produto, List<String> vinculosProdutoIds);

    record Resultado(
            List<ItemPlanoExclusaoCadastroProdutoResultado> acoesExecutadas,
            List<BloqueioExclusaoCadastroProdutoResultado> bloqueios
    ) {
        public Resultado {
            acoesExecutadas = acoesExecutadas == null ? List.of() : List.copyOf(acoesExecutadas);
            bloqueios = bloqueios == null ? List.of() : List.copyOf(bloqueios);
        }
    }
}
