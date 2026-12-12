package com.eickrono.api.identidade.aplicacao.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException;
import com.eickrono.api.identidade.aplicacao.resultado.AlvosExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.adaptador.saida.persistencia.ExclusaoCadastroProdutoJdbcAdaptador;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ExclusaoCadastroProdutoExecucaoServiceTest {

    private static final String CORRELACAO_ID = UUID.randomUUID().toString();

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private ExclusaoCadastroProdutoDryRunService dryRunService;

    @Mock
    private ResolvedorExclusaoCadastroProdutoService resolvedorProduto;

    @Mock
    private MaterializadorPendenciaRemocaoAvatarService materializadorPendenciaRemocaoAvatarService;

    @Mock
    private ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private ExclusaoCadastroProdutoExecucaoService service;

    @BeforeEach
    void setUp() {
        ExclusaoCadastroProdutoJdbcAdaptador persistencia = new ExclusaoCadastroProdutoJdbcAdaptador(
                jdbcTemplate,
                objectMapper
        );
        service = new ExclusaoCadastroProdutoExecucaoService(
                persistencia,
                dryRunService,
                List.of(resolvedorProduto),
                materializadorPendenciaRemocaoAvatarService,
                clienteAdministracaoCadastroKeycloak,
                (origem, nivel, mensagem, argumentos) -> { }
        );
    }

    @Test
    void deveRecusarChamadaDeExecucaoComDryRunVerdadeiro() {
        ExclusaoCadastroProdutoComando request = request(true);

        assertThatThrownBy(() -> service.executar(request))
                .isInstanceOf(ExclusaoCadastroProdutoException.class)
                .hasMessageContaining("dryRun=false");
    }

    @Test
    void deveBloquearExecucaoQuandoPlanoTiverBloqueio() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado planoAprovado = plano(List.of(), List.of());
        ExclusaoCadastroProdutoResultado planoAtual = plano(
                List.of(),
                List.of(new BloqueioExclusaoCadastroProdutoResultado(
                        "EICKRONO_PRODUTO",
                        "alvo_invalido",
                        "Alvo invalido."
                ))
        );
        mockDryRunAprovado(request, planoAprovado);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(planoAtual);

        assertThatThrownBy(() -> service.executar(request))
                .isInstanceOf(ExclusaoCadastroProdutoException.class)
                .hasMessageContaining("diverge do dryRun aprovado");
        verify(resolvedorProduto, never()).executar(any(), any(), any());
    }

    @Test
    void deveRecusarExecucaoSemCorrelacaoDoDryRunAprovado() {
        ExclusaoCadastroProdutoComando request = new ExclusaoCadastroProdutoComando(
                "THIMISU",
                "pedrosotc",
                null,
                false,
                "QA",
                null
        );

        assertThatThrownBy(() -> service.executar(request))
                .isInstanceOf(ExclusaoCadastroProdutoException.class)
                .hasMessageContaining("correlacaoId");
    }

    @Test
    void deveMaterializarPendenciaQuandoPlanoExigirRemocaoFisicaDeAvatar() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado plano = plano(
                List.of(new ItemPlanoExclusaoCadastroProdutoResultado(
                        "STORAGE_AVATAR",
                        "MATERIALIZAR_PENDENCIA",
                        "identidade.avatar_usuario.storage_key",
                        1L
                )),
                List.of()
        );
        mockDryRunAprovado(request, plano);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(plano);
        when(materializadorPendenciaRemocaoAvatarService.materializar(
                plano.correlacaoId(),
                "THIMISU",
                plano.alvosResolvidos().vinculosProdutoIds()
        )).thenReturn(new MaterializadorPendenciaRemocaoAvatarService.Resultado(
                List.of(new ItemPlanoExclusaoCadastroProdutoResultado(
                        "EICKRONO_IDENTIDADE_SERVIDOR",
                        "MATERIALIZAR_PENDENCIA",
                        "identidade.pendencias_remocao_avatar_usuario",
                        1L
                )),
                List.of()
        ));
        when(resolvedorProduto.suporta("THIMISU")).thenReturn(true);
        when(resolvedorProduto.executar("pedrosotc", null, plano.correlacaoId()))
                .thenReturn(new ResolvedorExclusaoCadastroProdutoService.ResultadoExecucao(List.of(), List.of()));
        when(jdbcTemplate.update(any(String.class), any(MapSqlParameterSource.class))).thenReturn(1);

        service.executar(request);

        verify(materializadorPendenciaRemocaoAvatarService).materializar(
                plano.correlacaoId(),
                "THIMISU",
                plano.alvosResolvidos().vinculosProdutoIds()
        );
        verify(resolvedorProduto).executar("pedrosotc", null, plano.correlacaoId());
    }

    @Test
    void deveMarcarFalhaQuandoNaoMaterializarPendenciaDeAvatar() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado plano = plano(
                List.of(new ItemPlanoExclusaoCadastroProdutoResultado(
                        "STORAGE_AVATAR",
                        "MATERIALIZAR_PENDENCIA",
                        "identidade.avatar_usuario.storage_key",
                        1L
                )),
                List.of()
        );
        mockDryRunAprovado(request, plano);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(plano);
        when(jdbcTemplate.update(any(String.class), any(MapSqlParameterSource.class))).thenReturn(1);
        when(materializadorPendenciaRemocaoAvatarService.materializar(
                plano.correlacaoId(),
                "THIMISU",
                plano.alvosResolvidos().vinculosProdutoIds()
        )).thenReturn(new MaterializadorPendenciaRemocaoAvatarService.Resultado(
                List.of(),
                List.of(new BloqueioExclusaoCadastroProdutoResultado(
                        "EICKRONO_IDENTIDADE_SERVIDOR",
                        "avatar_pendencia_indisponivel",
                        "Identidade indisponivel."
                ))
        ));

        assertThatThrownBy(() -> service.executar(request))
                .isInstanceOf(ExclusaoCadastroProdutoException.class)
                .hasMessageContaining("Identidade indisponivel");
        verify(resolvedorProduto, never()).executar(any(), any(), any());
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("SET status = 'FALHOU'"),
                any(MapSqlParameterSource.class)
        );
    }

    @Test
    void deveRemoverUsuarioCentralQuandoPlanoExigirExclusaoCompleta() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado plano = plano(
                List.of(
                        new ItemPlanoExclusaoCadastroProdutoResultado(
                                "EICKRONO_AUTENTICACAO_SERVIDOR",
                                "APAGAR",
                                "autenticacao.usuarios",
                                1L
                        ),
                        new ItemPlanoExclusaoCadastroProdutoResultado(
                                "KEYCLOAK",
                                "APAGAR",
                                "realm eickrono user_entity",
                                1L
                        )
                ),
                List.of()
        );
        mockDryRunAprovado(request, plano);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(plano);
        when(resolvedorProduto.suporta("THIMISU")).thenReturn(true);
        when(resolvedorProduto.executar("pedrosotc", null, plano.correlacaoId()))
                .thenReturn(new ResolvedorExclusaoCadastroProdutoService.ResultadoExecucao(List.of(), List.of()));
        when(jdbcTemplate.queryForList(
                org.mockito.ArgumentMatchers.contains("SELECT sub_remoto"),
                any(MapSqlParameterSource.class),
                org.mockito.ArgumentMatchers.eq(String.class)
        )).thenReturn(List.of("sub-remoto-1"));
        when(jdbcTemplate.update(any(String.class), any(MapSqlParameterSource.class))).thenReturn(1);

        service.executar(request);

        verify(clienteAdministracaoCadastroKeycloak).removerUsuario("sub-remoto-1");
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("UPDATE auditoria.usuarios_historico"),
                any(MapSqlParameterSource.class)
        );
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("DELETE FROM autenticacao.usuarios_formas_acesso"),
                any(MapSqlParameterSource.class)
        );
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("DELETE FROM autenticacao.usuarios\nWHERE id IN"),
                any(MapSqlParameterSource.class)
        );
    }

    @Test
    void deveExecutarProdutoELimpezaLocalQuandoPlanoForSuportado() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado plano = plano(
                List.of(new ItemPlanoExclusaoCadastroProdutoResultado(
                        "EICKRONO_AUTENTICACAO_SERVIDOR",
                        "APAGAR",
                        "autenticacao.usuarios_clientes_ecossistema",
                        1L
                )),
                List.of()
        );
        mockDryRunAprovado(request, plano);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(plano);
        when(resolvedorProduto.suporta("THIMISU")).thenReturn(true);
        when(resolvedorProduto.executar("pedrosotc", null, plano.correlacaoId()))
                .thenReturn(new ResolvedorExclusaoCadastroProdutoService.ResultadoExecucao(
                        List.of(new ItemPlanoExclusaoCadastroProdutoResultado(
                                "EICKRONO_THIMISU_BACKEND",
                                "APAGAR",
                                "thimisu.perfis_sistema",
                                1L
                        )),
                        List.of()
                ));
        when(jdbcTemplate.update(any(String.class), any(MapSqlParameterSource.class))).thenReturn(1);

        ExclusaoCadastroProdutoResultado resposta = service.executar(request);

        assertThat(resposta).isEqualTo(plano);
        verify(resolvedorProduto).executar("pedrosotc", null, plano.correlacaoId());
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("SET dry_run = FALSE"),
                any(MapSqlParameterSource.class)
        );
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("UPDATE auditoria.usuarios_clientes_ecossistema_historico"),
                any(MapSqlParameterSource.class)
        );
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("DELETE FROM identidade.avatar_usuario"),
                any(MapSqlParameterSource.class)
        );
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("DELETE FROM autenticacao.usuarios_clientes_ecossistema"),
                any(MapSqlParameterSource.class)
        );
    }

    @Test
    void deveFalharQuandoPosCondicaoAindaEncontrarVinculoDoProduto() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado plano = plano(
                List.of(new ItemPlanoExclusaoCadastroProdutoResultado(
                        "EICKRONO_AUTENTICACAO_SERVIDOR",
                        "APAGAR",
                        "autenticacao.usuarios_clientes_ecossistema",
                        1L
                )),
                List.of()
        );
        mockDryRunAprovado(request, plano);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(plano);
        when(resolvedorProduto.suporta("THIMISU")).thenReturn(true);
        when(resolvedorProduto.executar("pedrosotc", null, plano.correlacaoId()))
                .thenReturn(new ResolvedorExclusaoCadastroProdutoService.ResultadoExecucao(List.of(), List.of()));
        when(jdbcTemplate.update(any(String.class), any(MapSqlParameterSource.class))).thenReturn(1);
        when(jdbcTemplate.queryForObject(
                org.mockito.ArgumentMatchers.contains("FROM autenticacao.usuarios_clientes_ecossistema"),
                any(MapSqlParameterSource.class),
                org.mockito.ArgumentMatchers.eq(Long.class)
        )).thenReturn(1L);

        assertThatThrownBy(() -> service.executar(request))
                .isInstanceOf(ExclusaoCadastroProdutoException.class)
                .hasMessageContaining("registros bloqueando novo cadastro");
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("SET status = 'FALHOU'"),
                any(MapSqlParameterSource.class)
        );
    }

    @Test
    void deveMarcarFalhaQuandoProdutoNaoExecutar() {
        ExclusaoCadastroProdutoComando request = request(false);
        ExclusaoCadastroProdutoResultado plano = plano(List.of(), List.of());
        mockDryRunAprovado(request, plano);
        when(dryRunService.planejar(request, false, CORRELACAO_ID)).thenReturn(plano);
        when(jdbcTemplate.update(any(String.class), any(MapSqlParameterSource.class))).thenReturn(1);
        when(resolvedorProduto.suporta("THIMISU")).thenReturn(true);
        when(resolvedorProduto.executar("pedrosotc", null, plano.correlacaoId()))
                .thenReturn(new ResolvedorExclusaoCadastroProdutoService.ResultadoExecucao(
                        List.of(),
                        List.of(new BloqueioExclusaoCadastroProdutoResultado(
                                "EICKRONO_THIMISU_BACKEND",
                                "falha_produto",
                                "Produto falhou."
                        ))
                ));

        assertThatThrownBy(() -> service.executar(request))
                .isInstanceOf(ExclusaoCadastroProdutoException.class)
                .hasMessageContaining("Produto falhou");
        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.contains("SET status = 'FALHOU'"),
                any(MapSqlParameterSource.class)
        );
    }

    private static ExclusaoCadastroProdutoComando request(final boolean dryRun) {
        return new ExclusaoCadastroProdutoComando(
                "THIMISU",
                "pedrosotc",
                null,
                dryRun,
                "QA",
                dryRun ? null : CORRELACAO_ID
        );
    }

    private static ExclusaoCadastroProdutoResultado plano(
            final List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
            final List<BloqueioExclusaoCadastroProdutoResultado> bloqueios) {
        return new ExclusaoCadastroProdutoResultado(
                CORRELACAO_ID,
                false,
                new AlvosExclusaoCadastroProdutoResultado(
                        "THIMISU",
                        "pedrosotc",
                        null,
                        List.of(UUID.randomUUID().toString()),
                        List.of(UUID.randomUUID().toString())
                ),
                acoes,
                List.of(),
                bloqueios
        );
    }

    private void mockDryRunAprovado(final ExclusaoCadastroProdutoComando request,
                                    final ExclusaoCadastroProdutoResultado plano) {
        try {
            when(jdbcTemplate.queryForList(
                    org.mockito.ArgumentMatchers.contains("FROM auditoria.exclusoes_cadastro_produto"),
                    any(MapSqlParameterSource.class)
            )).thenReturn(List.of(Map.of(
                    "produto", request.produto(),
                    "usuario_publico_produto", request.usuarioPublicoProduto(),
                    "perfil_produto_id", "",
                    "dry_run", true,
                    "status", "PLANEJADA",
                    "plano_json", objectMapper.writeValueAsString(plano)
            )));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
