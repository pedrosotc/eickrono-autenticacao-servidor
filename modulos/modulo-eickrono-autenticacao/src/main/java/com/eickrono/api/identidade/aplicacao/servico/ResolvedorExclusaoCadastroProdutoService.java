package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import java.util.List;

public interface ResolvedorExclusaoCadastroProdutoService {

    boolean suporta(String produto);

    Resultado simular(String usuarioPublicoProduto, String perfilProdutoId);

    default ResultadoExecucao executar(
            final String usuarioPublicoProduto,
            final String perfilProdutoId,
            final String correlacaoId) {
        return new ResultadoExecucao(
                List.of(),
                List.of(new BloqueioExclusaoCadastroProdutoResultado(
                        "EICKRONO_PRODUTO",
                        "execucao_produto_nao_implementada",
                        "O resolvedor do produto ainda nao implementa execucao real."
                ))
        );
    }

    record Resultado(
            List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
            List<ItemPlanoExclusaoCadastroProdutoResultado> preservados,
            List<BloqueioExclusaoCadastroProdutoResultado> bloqueios
    ) {
        public Resultado {
            acoes = List.copyOf(acoes);
            preservados = List.copyOf(preservados);
            bloqueios = List.copyOf(bloqueios);
        }
    }

    record ResultadoExecucao(
            List<ItemPlanoExclusaoCadastroProdutoResultado> acoesExecutadas,
            List<BloqueioExclusaoCadastroProdutoResultado> bloqueios
    ) {
        public ResultadoExecucao {
            acoesExecutadas = List.copyOf(acoesExecutadas);
            bloqueios = List.copyOf(bloqueios);
        }
    }
}
