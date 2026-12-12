package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.aplicacao.modelo.ExclusaoCadastroProdutoDryRunAprovado;
import com.eickrono.api.identidade.aplicacao.porta.saida.ExclusaoCadastroProdutoPortaSaida;
import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

/** Persiste a auditoria e a limpeza local de uma exclusão de cadastro. */
@Component
public final class ExclusaoCadastroProdutoJdbcAdaptador implements ExclusaoCadastroProdutoPortaSaida {

    private static final String PARAMETRO_CORRELACAO_ID = "correlacaoId";
    private static final String PARAMETRO_USUARIOS_IDS = "usuariosIds";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public ExclusaoCadastroProdutoJdbcAdaptador(final NamedParameterJdbcTemplate jdbcTemplate,
                                                final ObjectMapper objectMapper) {
        this.jdbcTemplate = Objects.requireNonNull(jdbcTemplate, "jdbcTemplate é obrigatório");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper é obrigatório");
    }

    @Override
    public Optional<ExclusaoCadastroProdutoDryRunAprovado> buscarDryRunAprovado(final UUID correlacaoId) {
        List<Map<String, Object>> linhas = jdbcTemplate.queryForList("""
                SELECT produto,
                       usuario_publico_produto,
                       perfil_produto_id,
                       dry_run,
                       status,
                       plano_json
                FROM auditoria.exclusoes_cadastro_produto
                WHERE correlacao_id = :correlacaoId
                LIMIT 1
                """, new MapSqlParameterSource()
                .addValue(PARAMETRO_CORRELACAO_ID, correlacaoId, Types.OTHER));
        if (linhas.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> linha = linhas.get(0);
        return Optional.of(new ExclusaoCadastroProdutoDryRunAprovado(
                Objects.toString(linha.get("produto"), null),
                Objects.toString(linha.get("usuario_publico_produto"), null),
                Objects.toString(linha.get("perfil_produto_id"), null),
                Boolean.TRUE.equals(linha.get("dry_run")),
                Objects.toString(linha.get("status")),
                lerPlanoJson(linha.get("plano_json"))
        ));
    }

    @Override
    public int iniciarExecucaoAprovada(final UUID correlacaoId) {
        return jdbcTemplate.update("""
                UPDATE auditoria.exclusoes_cadastro_produto
                SET dry_run = FALSE,
                    status = 'EM_EXECUCAO',
                    iniciado_em = NOW(),
                    atualizado_em = NOW()
                WHERE correlacao_id = :correlacaoId
                  AND dry_run = TRUE
                  AND status = 'PLANEJADA'
                """, new MapSqlParameterSource()
                .addValue(PARAMETRO_CORRELACAO_ID, correlacaoId, Types.OTHER));
    }

    @Override
    public List<String> buscarSubjectsKeycloak(final List<UUID> usuariosIds) {
        if (usuariosIds.isEmpty()) {
            return List.of();
        }
        return jdbcTemplate.queryForList("""
                SELECT sub_remoto
                FROM autenticacao.usuarios
                WHERE id IN (:usuariosIds)
                  AND sub_remoto IS NOT NULL
                """, new MapSqlParameterSource().addValue(PARAMETRO_USUARIOS_IDS, usuariosIds), String.class);
    }

    @Override
    public void limparAutenticacao(final UUID correlacaoId,
                                   final List<UUID> vinculosIds,
                                   final List<UUID> usuariosIds,
                                   final boolean excluirUsuarioCentral) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("vinculosIds", vinculosIds)
                .addValue(PARAMETRO_USUARIOS_IDS, usuariosIds)
                .addValue(PARAMETRO_CORRELACAO_ID, correlacaoId, Types.OTHER);

        if (excluirUsuarioCentral) {
            anonimizarReferenciasOperacionaisUsuarioCentral(params);
            removerDependenciasUsuarioCentral(params);
        }
        if (!vinculosIds.isEmpty()) {
            jdbcTemplate.update("""
                    UPDATE auditoria.usuarios_clientes_ecossistema_historico
                    SET vinculo_id = NULL,
                        identificador_publico_cliente = 'anonimizado:' || id::TEXT,
                        origem_alteracao = 'EXCLUSAO_CADASTRO_PRODUTO',
                        anonimizado_em = NOW(),
                        correlacao_exclusao_cadastro_produto = :correlacaoId
                    WHERE vinculo_id IN (:vinculosIds)
                      AND anonimizado_em IS NULL
                    """, params);
            jdbcTemplate.update("""
                    DELETE FROM identidade.avatar_usuario
                    WHERE usuario_cliente_id IN (:vinculosIds)
                    """, params);
            jdbcTemplate.update("""
                    DELETE FROM autenticacao.usuarios_clientes_ecossistema
                    WHERE id IN (:vinculosIds)
                    """, params);
        }
        if (excluirUsuarioCentral) {
            removerUsuarioCentral(params);
        }
    }

    @Override
    public List<String> consultarPendenciasAutenticacao(final List<UUID> vinculosIds,
                                                       final List<UUID> usuariosIds,
                                                       final boolean excluirUsuarioCentral) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("vinculosIds", vinculosIds)
                .addValue(PARAMETRO_USUARIOS_IDS, usuariosIds);
        List<String> pendencias = new ArrayList<>();
        if (!vinculosIds.isEmpty()) {
            adicionarPendenciaSeRestar(
                    pendencias,
                    "autenticacao.usuarios_clientes_ecossistema",
                    """
                    SELECT COUNT(*)
                    FROM autenticacao.usuarios_clientes_ecossistema
                    WHERE id IN (:vinculosIds)
                    """,
                    params
            );
            adicionarPendenciaSeRestar(
                    pendencias,
                    "identidade.avatar_usuario",
                    """
                    SELECT COUNT(*)
                    FROM identidade.avatar_usuario
                    WHERE usuario_cliente_id IN (:vinculosIds)
                    """,
                    params
            );
        }
        if (excluirUsuarioCentral && !usuariosIds.isEmpty()) {
            adicionarPendenciaSeRestar(
                    pendencias,
                    "autenticacao.usuarios",
                    """
                    SELECT COUNT(*)
                    FROM autenticacao.usuarios
                    WHERE id IN (:usuariosIds)
                    """,
                    params
            );
            adicionarPendenciaSeRestar(
                    pendencias,
                    "autenticacao.usuarios_formas_acesso",
                    """
                    SELECT COUNT(*)
                    FROM autenticacao.usuarios_formas_acesso
                    WHERE usuario_id IN (:usuariosIds)
                    """,
                    params
            );
            adicionarPendenciaSeRestar(
                    pendencias,
                    "autenticacao.cadastros_conta",
                    """
                    SELECT COUNT(*)
                    FROM autenticacao.cadastros_conta
                    WHERE usuario_id IN (:usuariosIds)
                    """,
                    params
            );
        }
        return pendencias;
    }

    @Override
    public void marcarConcluida(final UUID correlacaoId,
                                final List<ItemPlanoExclusaoCadastroProdutoResultado> acoesExecutadas) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAMETRO_CORRELACAO_ID, correlacaoId, Types.OTHER)
                .addValue("resultado", acoesExecutadas.toString(), Types.VARCHAR);
        jdbcTemplate.update("""
                UPDATE auditoria.exclusoes_cadastro_produto
                SET status = 'CONCLUIDA',
                    concluido_em = NOW(),
                    atualizado_em = NOW(),
                    resultado_json = jsonb_build_object('acoesProdutoExecutadas', :resultado)
                WHERE correlacao_id = :correlacaoId
                """, params);
        jdbcTemplate.update("""
                UPDATE auditoria.exclusoes_cadastro_produto_etapas etapa
                SET status = CASE WHEN etapa.status = 'PLANEJADA' THEN 'CONCLUIDA' ELSE etapa.status END,
                    concluido_em = CASE WHEN etapa.status = 'PLANEJADA' THEN NOW() ELSE etapa.concluido_em END,
                    atualizado_em = NOW()
                FROM auditoria.exclusoes_cadastro_produto exclusao
                WHERE etapa.exclusao_id = exclusao.id
                  AND exclusao.correlacao_id = :correlacaoId
                """, params);
    }

    @Override
    public void marcarFalha(final UUID correlacaoId,
                            final BloqueioExclusaoCadastroProdutoResultado bloqueio) {
        jdbcTemplate.update("""
                UPDATE auditoria.exclusoes_cadastro_produto
                SET status = 'FALHOU',
                    atualizado_em = NOW(),
                    resultado_json = jsonb_build_object(
                        'erroCodigo', :erroCodigo,
                        'erroMensagem', :erroMensagem
                    )
                WHERE correlacao_id = :correlacaoId
                """, new MapSqlParameterSource()
                .addValue(PARAMETRO_CORRELACAO_ID, correlacaoId, Types.OTHER)
                .addValue("erroCodigo", bloqueio.codigo())
                .addValue("erroMensagem", bloqueio.detalhe()));
    }

    private ExclusaoCadastroProdutoResultado lerPlanoJson(final Object planoJson) {
        try {
            return objectMapper.readValue(Objects.toString(planoJson), ExclusaoCadastroProdutoResultado.class);
        } catch (JsonProcessingException ex) {
            throw new ResponseStatusException(
                    UNPROCESSABLE_ENTITY,
                    "O plano do dryRun aprovado nao pode ser lido.",
                    ex
            );
        }
    }

    private void adicionarPendenciaSeRestar(final List<String> pendencias,
                                            final String recurso,
                                            final String sql,
                                            final MapSqlParameterSource params) {
        Long quantidade = jdbcTemplate.queryForObject(sql, params, Long.class);
        if (quantidade != null && quantidade > 0L) {
            pendencias.add(recurso + "=" + quantidade);
        }
    }

    private void anonimizarReferenciasOperacionaisUsuarioCentral(final MapSqlParameterSource params) {
        jdbcTemplate.update("""
                UPDATE auditoria.usuarios_historico
                SET usuario_id = NULL,
                    sub_remoto = NULL,
                    origem_alteracao = 'EXCLUSAO_CADASTRO_PRODUTO',
                    anonimizado_em = NOW(),
                    correlacao_exclusao_cadastro_produto = :correlacaoId
                WHERE usuario_id IN (:usuariosIds)
                  AND anonimizado_em IS NULL
                """, params);
        jdbcTemplate.update("""
                UPDATE seguranca.atestacoes_app_desafios
                SET usuario_id = NULL,
                    vinculo_cliente_id = NULL,
                    cadastro_id = NULL,
                    registro_dispositivo_id = NULL,
                    dispositivo_id = NULL
                WHERE usuario_id IN (:usuariosIds)
                   OR vinculo_cliente_id IN (:vinculosIds)
                   OR cadastro_id IN (
                        SELECT id FROM autenticacao.cadastros_conta WHERE usuario_id IN (:usuariosIds)
                   )
                   OR registro_dispositivo_id IN (
                        SELECT id FROM dispositivos.registros_dispositivo WHERE usuario_id IN (:usuariosIds)
                   )
                   OR dispositivo_id IN (
                        SELECT id FROM dispositivos.dispositivos_confiaveis WHERE usuario_id IN (:usuariosIds)
                   )
                """, params);
        jdbcTemplate.update("""
                UPDATE auditoria.operacoes_atestadas
                SET usuario_id = NULL,
                    vinculo_cliente_id = NULL,
                    cadastro_id = NULL,
                    registro_dispositivo_id = NULL,
                    dispositivo_id = NULL,
                    token_dispositivo_id = NULL,
                    credencial_atestacao_id = NULL,
                    identificador_principal = NULL
                WHERE usuario_id IN (:usuariosIds)
                   OR vinculo_cliente_id IN (:vinculosIds)
                   OR cadastro_id IN (
                        SELECT id FROM autenticacao.cadastros_conta WHERE usuario_id IN (:usuariosIds)
                   )
                   OR registro_dispositivo_id IN (
                        SELECT id FROM dispositivos.registros_dispositivo WHERE usuario_id IN (:usuariosIds)
                   )
                   OR dispositivo_id IN (
                        SELECT id FROM dispositivos.dispositivos_confiaveis WHERE usuario_id IN (:usuariosIds)
                   )
                   OR token_dispositivo_id IN (
                        SELECT token.id
                        FROM dispositivos.tokens_dispositivo token
                        JOIN dispositivos.dispositivos_confiaveis dispositivo
                          ON dispositivo.id = token.dispositivo_id
                        WHERE dispositivo.usuario_id IN (:usuariosIds)
                   )
                   OR credencial_atestacao_id IN (
                        SELECT id
                        FROM seguranca.credenciais_atestacao_dispositivo
                        WHERE usuario_id IN (:usuariosIds)
                   )
                """, params);
    }

    private void removerDependenciasUsuarioCentral(final MapSqlParameterSource params) {
        jdbcTemplate.update("""
                DELETE FROM dispositivos.tokens_dispositivo
                WHERE dispositivo_id IN (
                        SELECT id FROM dispositivos.dispositivos_confiaveis WHERE usuario_id IN (:usuariosIds)
                    )
                   OR registro_dispositivo_id IN (
                        SELECT id FROM dispositivos.registros_dispositivo WHERE usuario_id IN (:usuariosIds)
                    )
                """, params);
        jdbcTemplate.update("""
                DELETE FROM seguranca.credenciais_atestacao_dispositivo
                WHERE usuario_id IN (:usuariosIds)
                """, params);
        jdbcTemplate.update("""
                DELETE FROM dispositivos.dispositivos_confiaveis
                WHERE usuario_id IN (:usuariosIds)
                """, params);
        jdbcTemplate.update("""
                DELETE FROM dispositivos.registros_dispositivo
                WHERE usuario_id IN (:usuariosIds)
                """, params);
        jdbcTemplate.update("""
                DELETE FROM autenticacao.recuperacoes_senha
                WHERE usuario_id IN (:usuariosIds)
                """, params);
        jdbcTemplate.update("""
                DELETE FROM autenticacao.cadastros_conta
                WHERE usuario_id IN (:usuariosIds)
                """, params);
        jdbcTemplate.update("""
                DELETE FROM autenticacao.usuarios_formas_acesso
                WHERE usuario_id IN (:usuariosIds)
                """, params);
    }

    private void removerUsuarioCentral(final MapSqlParameterSource params) {
        jdbcTemplate.update("""
                DELETE FROM autenticacao.usuarios
                WHERE id IN (:usuariosIds)
                """, params);
    }
}
