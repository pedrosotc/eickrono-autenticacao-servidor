package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.ExclusaoCadastroProdutoDryRunAprovado;
import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Define o acesso persistente usado pela execução de exclusão de cadastro. */
public interface ExclusaoCadastroProdutoPortaSaida {

    Optional<ExclusaoCadastroProdutoDryRunAprovado> buscarDryRunAprovado(UUID correlacaoId);

    int iniciarExecucaoAprovada(UUID correlacaoId);

    List<String> buscarSubjectsKeycloak(List<UUID> usuariosIds);

    void limparAutenticacao(UUID correlacaoId,
                            List<UUID> vinculosIds,
                            List<UUID> usuariosIds,
                            boolean excluirUsuarioCentral);

    List<String> consultarPendenciasAutenticacao(List<UUID> vinculosIds,
                                                 List<UUID> usuariosIds,
                                                 boolean excluirUsuarioCentral);

    void marcarConcluida(UUID correlacaoId, List<ItemPlanoExclusaoCadastroProdutoResultado> acoesExecutadas);

    void marcarFalha(UUID correlacaoId, BloqueioExclusaoCadastroProdutoResultado bloqueio);
}
