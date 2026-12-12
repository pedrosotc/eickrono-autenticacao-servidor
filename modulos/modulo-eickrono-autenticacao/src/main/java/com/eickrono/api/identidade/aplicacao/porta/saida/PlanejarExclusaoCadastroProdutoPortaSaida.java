package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.modelo.ProdutoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoProdutoResolvido;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

/** Consultas e persistência usadas pelo planejamento de exclusão de cadastro. */
public interface PlanejarExclusaoCadastroProdutoPortaSaida {

    Optional<ProdutoResolvido> buscarProduto(String produtoNormalizado, String codigoSeAusente);

    List<VinculoProdutoResolvido> buscarVinculos(long clienteEcossistemaId,
                                                String usuarioPublicoProduto,
                                                UUID vinculoId);

    long contarPorIds(String tabela, String coluna, List<String> ids);

    long contarTokensDispositivoPorUsuarios(List<String> usuariosIds);

    List<UUID> buscarPessoasIds(List<String> usuariosIds);

    OptionalLong contarIdentidadePorPessoa(String tabela, String coluna, List<UUID> pessoasIds);

    List<String> buscarSubjectsKeycloak(List<String> usuariosIds);

    long contarVinculosAtivosForaAlvo(List<String> usuariosIds, List<String> vinculosIds);

    long contarAvatares(List<String> vinculosIds, boolean comStorageKey);

    void registrarOperacao(UUID exclusaoId,
                           UUID correlacaoId,
                           UUID perfilProdutoId,
                           String status,
                           ExclusaoCadastroProdutoComando requisicao,
                           ExclusaoCadastroProdutoResultado resposta);
}
