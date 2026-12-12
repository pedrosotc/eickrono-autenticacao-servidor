package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.modelo.ProdutoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoProdutoResolvido;
import com.eickrono.api.identidade.aplicacao.porta.saida.PlanejarExclusaoCadastroProdutoPortaSaida;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Types;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

/** Implementa as consultas e gravações do planejamento de exclusão. */
@Component
public final class PlanejarExclusaoCadastroProdutoJdbcAdaptador
        implements PlanejarExclusaoCadastroProdutoPortaSaida {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public PlanejarExclusaoCadastroProdutoJdbcAdaptador(
            final NamedParameterJdbcTemplate jdbcTemplate,
            final ObjectMapper objectMapper) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate é obrigatório");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper é obrigatório");
    }

    @Override
    public Optional<ProdutoResolvido> buscarProduto(final String produtoNormalizado, final String codigoSeAusente) {
        List<Map<String, Object>> resultados = jdbcTemplate.queryForList("""
                SELECT id, codigo
                FROM catalogo.clientes_ecossistema
                WHERE (
                    LOWER(codigo) = :produto
                    OR LOWER(produto_exibicao) = :produto
                    OR LOWER(nome) = :produto
                )
                  AND ativo = TRUE
                ORDER BY id
                LIMIT 1
                """, new MapSqlParameterSource().addValue("produto", produtoNormalizado));
        if (resultados.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> linha = resultados.get(0);
        return Optional.of(new ProdutoResolvido(
                ((Number) linha.get("id")).longValue(),
                Objects.toString(linha.get("codigo"), codigoSeAusente)
        ));
    }

    @Override
    public List<VinculoProdutoResolvido> buscarVinculos(final long clienteEcossistemaId,
                                                        final String usuarioPublicoProduto,
                                                        final UUID vinculoId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("clienteEcossistemaId", clienteEcossistemaId)
                .addValue("usuarioPublicoProduto", usuarioPublicoProduto, Types.VARCHAR)
                .addValue("vinculoId", vinculoId, Types.OTHER);
        StringBuilder sql = new StringBuilder("""
                SELECT vinculo.id AS vinculo_id,
                       vinculo.usuario_id AS usuario_id
                FROM autenticacao.usuarios_clientes_ecossistema vinculo
                WHERE vinculo.cliente_ecossistema_id = :clienteEcossistemaId
                  AND COALESCE(vinculo.status_vinculo, '') <> 'REVOGADO'
                """);
        if (usuarioPublicoProduto != null) {
            sql.append("""
                      AND LOWER(vinculo.identificador_publico_cliente) = :usuarioPublicoProduto
                    """);
        }
        if (vinculoId != null) {
            sql.append("""
                      AND vinculo.id = :vinculoId
                    """);
        }
        sql.append("""
                ORDER BY vinculo.vinculado_em DESC
                """);
        return jdbcTemplate.queryForList(sql.toString(), params).stream()
                .map(linha -> new VinculoProdutoResolvido(
                        Objects.toString(linha.get("vinculo_id")),
                        Objects.toString(linha.get("usuario_id"))
                ))
                .toList();
    }

    @Override
    public long contarPorIds(final String tabela, final String coluna, final List<String> ids) {
        if (ids.isEmpty()) {
            return 0L;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", ids.stream().map(UUID::fromString).toList());
        return contar("SELECT COUNT(*) FROM " + tabela + " WHERE " + coluna + " IN (:ids)", params);
    }

    @Override
    public long contarTokensDispositivoPorUsuarios(final List<String> usuariosIds) {
        if (usuariosIds.isEmpty()) {
            return 0L;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", usuariosIds.stream().map(UUID::fromString).toList());
        return contar("""
                SELECT COUNT(*)
                FROM dispositivos.tokens_dispositivo token
                WHERE token.dispositivo_id IN (
                        SELECT id FROM dispositivos.dispositivos_confiaveis WHERE usuario_id IN (:ids)
                    )
                   OR token.registro_dispositivo_id IN (
                        SELECT id FROM dispositivos.registros_dispositivo WHERE usuario_id IN (:ids)
                    )
                """, params);
    }

    @Override
    public List<UUID> buscarPessoasIds(final List<String> usuariosIds) {
        if (usuariosIds.isEmpty()) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", usuariosIds.stream().map(UUID::fromString).toList());
        return jdbcTemplate.queryForList("""
                SELECT DISTINCT pessoa_id
                FROM autenticacao.usuarios
                WHERE id IN (:ids)
                """, params).stream()
                .map(linha -> linha.get("pessoa_id"))
                .filter(Objects::nonNull)
                .map(valor -> UUID.fromString(Objects.toString(valor)))
                .toList();
    }

    @Override
    public OptionalLong contarIdentidadePorPessoa(final String tabela,
                                                  final String coluna,
                                                  final List<UUID> pessoasIds) {
        if (pessoasIds.isEmpty()) {
            return OptionalLong.of(0L);
        }
        if (!tabelaExiste(tabela)) {
            return OptionalLong.empty();
        }
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("ids", pessoasIds);
        return OptionalLong.of(contar(
                "SELECT COUNT(*) FROM " + tabela + " WHERE " + coluna + " IN (:ids)",
                params
        ));
    }

    @Override
    public List<String> buscarSubjectsKeycloak(final List<String> usuariosIds) {
        if (usuariosIds.isEmpty()) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", usuariosIds.stream().map(UUID::fromString).toList());
        return jdbcTemplate.queryForList("""
                SELECT id, sub_remoto
                FROM autenticacao.usuarios
                WHERE id IN (:ids)
                """, params).stream()
                .map(linha -> Objects.toString(linha.get("sub_remoto"), ""))
                .toList();
    }

    @Override
    public long contarVinculosAtivosForaAlvo(final List<String> usuariosIds, final List<String> vinculosIds) {
        if (usuariosIds.isEmpty() || vinculosIds.isEmpty()) {
            return 0L;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("usuariosIds", usuariosIds.stream().map(UUID::fromString).toList())
                .addValue("vinculosIds", vinculosIds.stream().map(UUID::fromString).toList());
        return contar("""
                SELECT COUNT(*)
                FROM autenticacao.usuarios_clientes_ecossistema
                WHERE usuario_id IN (:usuariosIds)
                  AND COALESCE(status_vinculo, '') <> 'REVOGADO'
                  AND id NOT IN (:vinculosIds)
                """, params);
    }

    @Override
    public long contarAvatares(final List<String> vinculosIds, final boolean comStorageKey) {
        if (vinculosIds.isEmpty()) {
            return 0L;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", vinculosIds.stream().map(UUID::fromString).toList());
        String sql = """
                SELECT COUNT(*)
                FROM identidade.avatar_usuario
                WHERE usuario_cliente_id IN (:ids)
                  AND removido_em IS NULL
                """ + (comStorageKey ? "AND storage_key IS NOT NULL" : "AND storage_key IS NULL");
        return contar(sql, params);
    }

    @Override
    public void registrarOperacao(final UUID exclusaoId,
                                  final UUID correlacaoId,
                                  final UUID perfilProdutoId,
                                  final String status,
                                  final ExclusaoCadastroProdutoComando requisicao,
                                  final ExclusaoCadastroProdutoResultado resposta) {
        jdbcTemplate.update("""
                INSERT INTO auditoria.exclusoes_cadastro_produto (
                    id,
                    correlacao_id,
                    produto,
                    usuario_publico_produto,
                    perfil_produto_id,
                    dry_run,
                    status,
                    motivo,
                    plano_json
                ) VALUES (
                    :id,
                    :correlacaoId,
                    :produto,
                    :usuarioPublicoProduto,
                    :perfilProdutoId,
                    :dryRun,
                    :status,
                    :motivo,
                    CAST(:planoJson AS JSONB)
                )
                """, new MapSqlParameterSource()
                .addValue("id", exclusaoId)
                .addValue("correlacaoId", correlacaoId)
                .addValue("produto", resposta.alvosResolvidos().produto())
                .addValue("usuarioPublicoProduto", resposta.alvosResolvidos().usuarioPublicoProduto(), Types.VARCHAR)
                .addValue("perfilProdutoId", perfilProdutoId, Types.OTHER)
                .addValue("dryRun", resposta.dryRun())
                .addValue("status", status)
                .addValue("motivo", requisicao.motivo())
                .addValue("planoJson", json(resposta)));

        int ordem = 1;
        for (ItemPlanoExclusaoCadastroProdutoResultado acao : resposta.acoes()) {
            registrarEtapa(exclusaoId, ordem++, acao.sistema(), acao.tipo(), acao.recurso(), acao.quantidade(),
                    "PLANEJADA", null, null);
        }
        for (ItemPlanoExclusaoCadastroProdutoResultado preservado : resposta.preservados()) {
            registrarEtapa(exclusaoId, ordem++, preservado.sistema(), preservado.tipo(), preservado.recurso(),
                    preservado.quantidade(), "IGNORADA", null, null);
        }
        for (var bloqueio : resposta.bloqueios()) {
            registrarEtapa(exclusaoId, ordem++, bloqueio.sistema(), "BLOQUEAR", bloqueio.codigo(), 0L,
                    "BLOQUEADA", bloqueio.codigo(), bloqueio.detalhe());
        }
    }

    private boolean tabelaExiste(final String tabela) {
        String relacao = jdbcTemplate.queryForObject(
                "SELECT to_regclass(:tabela)",
                new MapSqlParameterSource().addValue("tabela", tabela),
                String.class
        );
        return relacao != null;
    }

    private long contar(final String sql, final MapSqlParameterSource params) {
        Long quantidade = jdbcTemplate.queryForObject(sql, params, Long.class);
        return quantidade == null ? 0L : quantidade;
    }

    private void registrarEtapa(final UUID exclusaoId,
                                final int ordem,
                                final String sistema,
                                final String tipo,
                                final String recurso,
                                final long quantidade,
                                final String status,
                                final String erroCodigo,
                                final String erroMensagem) {
        jdbcTemplate.update("""
                INSERT INTO auditoria.exclusoes_cadastro_produto_etapas (
                    id,
                    exclusao_id,
                    ordem,
                    sistema,
                    tipo,
                    recurso,
                    quantidade_planejada,
                    status,
                    erro_codigo,
                    erro_mensagem
                ) VALUES (
                    :id,
                    :exclusaoId,
                    :ordem,
                    :sistema,
                    :tipo,
                    :recurso,
                    :quantidadePlanejada,
                    :status,
                    :erroCodigo,
                    :erroMensagem
                )
                """, new MapSqlParameterSource()
                .addValue("id", UUID.randomUUID())
                .addValue("exclusaoId", exclusaoId)
                .addValue("ordem", ordem)
                .addValue("sistema", sistema)
                .addValue("tipo", tipo)
                .addValue("recurso", recurso)
                .addValue("quantidadePlanejada", quantidade)
                .addValue("status", status)
                .addValue("erroCodigo", erroCodigo, Types.VARCHAR)
                .addValue("erroMensagem", erroMensagem, Types.VARCHAR));
    }

    private String json(final ExclusaoCadastroProdutoResultado valor) {
        try {
            return objectMapper.writeValueAsString(valor);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Nao foi possivel serializar auditoria do dryRun.", ex);
        }
    }
}
