package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException;
import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException.Tipo;
import com.eickrono.api.identidade.aplicacao.modelo.ExclusaoCadastroProdutoDryRunAprovado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ExecutarExclusaoCadastroProdutoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ExclusaoCadastroProdutoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;
import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class ExclusaoCadastroProdutoExecucaoService implements ExecutarExclusaoCadastroProdutoPortaEntrada {

    private static final String SISTEMA_AUTENTICACAO = "EICKRONO_AUTENTICACAO_SERVIDOR";
    private static final String SISTEMA_STORAGE = "STORAGE_AVATAR";
    private final ExclusaoCadastroProdutoPortaSaida exclusaoCadastroProdutoPortaSaida;
    private final ExclusaoCadastroProdutoDryRunService dryRunService;
    private final List<ResolvedorExclusaoCadastroProdutoService> resolvedoresProduto;
    private final MaterializadorPendenciaRemocaoAvatarService materializadorPendenciaRemocaoAvatarService;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final LogAplicacaoPortaSaida logAplicacao;

    public ExclusaoCadastroProdutoExecucaoService(
            final ExclusaoCadastroProdutoPortaSaida exclusaoCadastroProdutoPortaSaida,
            final ExclusaoCadastroProdutoDryRunService dryRunService,
            final List<ResolvedorExclusaoCadastroProdutoService> resolvedoresProduto,
            final MaterializadorPendenciaRemocaoAvatarService materializadorPendenciaRemocaoAvatarService,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final LogAplicacaoPortaSaida logAplicacao) {
        this.exclusaoCadastroProdutoPortaSaida = Objects.requireNonNull(
                exclusaoCadastroProdutoPortaSaida,
                "exclusaoCadastroProdutoPortaSaida é obrigatório"
        );
        this.dryRunService = Objects.requireNonNull(dryRunService, "dryRunService e obrigatorio");
        this.resolvedoresProduto = List.copyOf(
                Objects.requireNonNull(resolvedoresProduto, "resolvedoresProduto e obrigatorio")
        );
        this.materializadorPendenciaRemocaoAvatarService = Objects.requireNonNull(
                materializadorPendenciaRemocaoAvatarService,
                "materializadorPendenciaRemocaoAvatarService e obrigatorio"
        );
        this.clienteAdministracaoCadastroKeycloak = Objects.requireNonNull(
                clienteAdministracaoCadastroKeycloak,
                "clienteAdministracaoCadastroKeycloak e obrigatorio"
        );
        this.logAplicacao = Objects.requireNonNull(logAplicacao, "logAplicacao é obrigatório");
    }

    @Override
    public ExclusaoCadastroProdutoResultado executar(final ExclusaoCadastroProdutoComando requisicao) {
        Objects.requireNonNull(requisicao, "requisicao e obrigatoria");
        if (requisicao.dryRun()) {
            throw falha(
                    Tipo.SOLICITACAO_INVALIDA,
                    "Use o dryRun para simulacao; execucao real exige dryRun=false."
            );
        }

        DryRunAprovado dryRunAprovado = carregarDryRunAprovado(requisicao);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_execucao_iniciada usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={}",
                temTexto(requisicao.usuarioPublicoProduto()),
                requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank()
        );
        ExclusaoCadastroProdutoResultado plano = dryRunService.planejar(
                requisicao,
                false,
                dryRunAprovado.correlacaoId()
        );
        validarPlanoAprovado(dryRunAprovado.plano(), plano);
        iniciarExecucaoAprovada(dryRunAprovado.correlacaoId());

        MaterializadorPendenciaRemocaoAvatarService.Resultado resultadoAvatar = materializarPendenciasAvatar(plano);
        if (!resultadoAvatar.bloqueios().isEmpty()) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_execucao_bloqueada_avatar correlacaoId={} codigo={}",
                    plano.correlacaoId(),
                    resultadoAvatar.bloqueios().get(0).codigo()
            );
            marcarFalha(plano, resultadoAvatar.bloqueios().get(0));
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    resultadoAvatar.bloqueios().get(0).detalhe()
            );
        }

        ResolvedorExclusaoCadastroProdutoService resolvedorProduto = resolvedorProduto(plano.alvosResolvidos().produto());
        ResolvedorExclusaoCadastroProdutoService.ResultadoExecucao resultadoProduto =
                resolvedorProduto.executar(
                        plano.alvosResolvidos().usuarioPublicoProduto(),
                        plano.alvosResolvidos().perfilProdutoId(),
                        plano.correlacaoId()
                );
        if (!resultadoProduto.bloqueios().isEmpty()) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_execucao_bloqueada_produto correlacaoId={} codigo={}",
                    plano.correlacaoId(),
                    resultadoProduto.bloqueios().get(0).codigo()
            );
            marcarFalha(plano, resultadoProduto.bloqueios().get(0));
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    resultadoProduto.bloqueios().get(0).detalhe()
            );
        }

        removerUsuariosKeycloakQuandoNecessario(plano);
        executarLimpezaAutenticacao(plano);
        validarPosCondicoesAutenticacao(plano);
        List<ItemPlanoExclusaoCadastroProdutoResultado> acoesExecutadas = new ArrayList<>();
        acoesExecutadas.addAll(resultadoAvatar.acoesExecutadas());
        acoesExecutadas.addAll(resultadoProduto.acoesExecutadas());
        marcarConcluida(plano, acoesExecutadas);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_execucao_concluida correlacaoId={} acoesExecutadas={} usuarios={} vinculos={}",
                plano.correlacaoId(),
                acoesExecutadas.size(),
                plano.alvosResolvidos().usuariosAutenticacaoIds().size(),
                plano.alvosResolvidos().vinculosProdutoIds().size()
        );
        return plano;
    }

    private DryRunAprovado carregarDryRunAprovado(final ExclusaoCadastroProdutoComando requisicao) {
        UUID correlacaoId = correlacaoIdObrigatorio(requisicao);
        Optional<ExclusaoCadastroProdutoDryRunAprovado> dryRunEncontrado =
                exclusaoCadastroProdutoPortaSaida.buscarDryRunAprovado(correlacaoId);
        if (dryRunEncontrado.isEmpty()) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_dryrun_aprovado_nao_encontrado correlacaoId={}",
                    correlacaoId
            );
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    "Execucao real exige correlacaoId de um dryRun previamente registrado."
            );
        }
        ExclusaoCadastroProdutoDryRunAprovado dryRun = dryRunEncontrado.orElseThrow();
        if (!dryRun.dryRun() || !"PLANEJADA".equals(dryRun.status())) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_dryrun_status_invalido correlacaoId={} dryRun={} status={}",
                    correlacaoId,
                    dryRun.dryRun(),
                    dryRun.status()
            );
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    "O dryRun informado nao esta planejado para execucao."
            );
        }
        validarMesmoAlvo(requisicao, dryRun);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_dryrun_aprovado_carregado correlacaoId={} produto={} usuarioPublicoProdutoInformado={}",
                correlacaoId,
                dryRun.produto(),
                temTexto(dryRun.usuarioPublicoProduto())
        );
        return new DryRunAprovado(correlacaoId.toString(), dryRun.plano());
    }

    private UUID correlacaoIdObrigatorio(final ExclusaoCadastroProdutoComando requisicao) {
        if (requisicao.correlacaoId() == null || requisicao.correlacaoId().isBlank()) {
            throw falha(
                    Tipo.SOLICITACAO_INVALIDA,
                    "correlacaoId do dryRun aprovado e obrigatorio para dryRun=false."
            );
        }
        try {
            return UUID.fromString(requisicao.correlacaoId());
        } catch (IllegalArgumentException ex) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "correlacaoId invalido.", ex);
        }
    }

    private void validarMesmoAlvo(final ExclusaoCadastroProdutoComando requisicao,
                                  final ExclusaoCadastroProdutoDryRunAprovado dryRun) {
        if (!Objects.equals(normalizar(requisicao.produto()), normalizar(dryRun.produto()))
                || !Objects.equals(
                        normalizar(requisicao.usuarioPublicoProduto()),
                        normalizar(dryRun.usuarioPublicoProduto())
                )
                || !Objects.equals(
                        normalizar(requisicao.perfilProdutoId()),
                        normalizar(dryRun.perfilProdutoId())
                )) {
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    "O alvo da execucao difere do dryRun aprovado."
            );
        }
    }

    private String normalizar(final String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().toLowerCase(Locale.ROOT);
    }

    private void validarPlanoAprovado(final ExclusaoCadastroProdutoResultado aprovado,
                                      final ExclusaoCadastroProdutoResultado atual) {
        if (!aprovado.bloqueios().isEmpty()) {
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    "O dryRun aprovado possui bloqueios e nao pode ser executado."
            );
        }
        if (!atual.bloqueios().isEmpty()) {
            throw falha(
                    Tipo.PLANO_DIVERGENTE,
                    "O plano atual diverge do dryRun aprovado; execute novo dryRun."
            );
        }
        if (!Objects.equals(aprovado.alvosResolvidos(), atual.alvosResolvidos())
                || !Objects.equals(aprovado.acoes(), atual.acoes())
                || !Objects.equals(aprovado.preservados(), atual.preservados())) {
            throw falha(
                    Tipo.PLANO_DIVERGENTE,
                    "O plano atual diverge do dryRun aprovado; execute novo dryRun."
            );
        }
    }

    private void iniciarExecucaoAprovada(final String correlacaoId) {
        int atualizados = exclusaoCadastroProdutoPortaSaida.iniciarExecucaoAprovada(UUID.fromString(correlacaoId));
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_execucao_auditoria_iniciada correlacaoId={} linhasAtualizadas={}",
                correlacaoId,
                atualizados
        );
        if (atualizados != 1) {
            throw falha(
                    Tipo.PLANO_INVALIDO,
                    "Nao foi possivel iniciar a execucao do dryRun aprovado."
            );
        }
    }

    private void removerUsuariosKeycloakQuandoNecessario(final ExclusaoCadastroProdutoResultado plano) {
        boolean exigeKeycloak = plano.acoes().stream().anyMatch(acao ->
                "KEYCLOAK".equals(acao.sistema())
                        && "APAGAR".equals(acao.tipo())
                        && acao.quantidade() > 0L);
        if (!exigeKeycloak) {
            registrarLog(NivelLogAplicacao.INFO,
                    "exclusao_cadastro_produto_keycloak_ignorado correlacaoId={} motivo=acao_nao_planejada",
                    plano.correlacaoId()
            );
            return;
        }
        try {
            List<String> subjects = resolverSubjectsKeycloak(plano);
            registrarLog(NivelLogAplicacao.INFO,
                    "exclusao_cadastro_produto_keycloak_remocao_iniciada correlacaoId={} usuariosKeycloak={}",
                    plano.correlacaoId(),
                    subjects.size()
            );
            for (String subjectRemoto : subjects) {
                clienteAdministracaoCadastroKeycloak.removerUsuario(subjectRemoto);
            }
            registrarLog(NivelLogAplicacao.INFO,
                    "exclusao_cadastro_produto_keycloak_remocao_concluida correlacaoId={} usuariosKeycloak={}",
                    plano.correlacaoId(),
                    subjects.size()
            );
        } catch (RuntimeException ex) {
            BloqueioExclusaoCadastroProdutoResultado bloqueio = new BloqueioExclusaoCadastroProdutoResultado(
                    "KEYCLOAK",
                    "keycloak_remocao_usuario_falhou",
                    "Nao foi possivel remover o usuario no servidor de autorizacao."
            );
            marcarFalha(plano, bloqueio);
            throw falha(Tipo.PLANO_INVALIDO, bloqueio.detalhe(), ex);
        }
    }

    private List<String> resolverSubjectsKeycloak(final ExclusaoCadastroProdutoResultado plano) {
        List<UUID> usuariosIds = plano.alvosResolvidos().usuariosAutenticacaoIds().stream()
                .map(UUID::fromString)
                .toList();
        if (usuariosIds.isEmpty()) {
            return List.of();
        }
        return exclusaoCadastroProdutoPortaSaida.buscarSubjectsKeycloak(usuariosIds);
    }

    private MaterializadorPendenciaRemocaoAvatarService.Resultado materializarPendenciasAvatar(
            final ExclusaoCadastroProdutoResultado plano) {
        boolean exigeRemocaoStorage = plano.acoes().stream().anyMatch(acao ->
                SISTEMA_STORAGE.equals(acao.sistema())
                        && "MATERIALIZAR_PENDENCIA".equals(acao.tipo())
                        && acao.quantidade() > 0L);
        if (!exigeRemocaoStorage) {
            registrarLog(NivelLogAplicacao.INFO,
                    "exclusao_cadastro_produto_avatar_pendencia_ignorada correlacaoId={} motivo=sem_storage_planejado",
                    plano.correlacaoId()
            );
            return new MaterializadorPendenciaRemocaoAvatarService.Resultado(List.of(), List.of());
        }
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_avatar_pendencia_iniciada correlacaoId={} produto={} vinculos={}",
                plano.correlacaoId(),
                plano.alvosResolvidos().produto(),
                plano.alvosResolvidos().vinculosProdutoIds().size()
        );
        MaterializadorPendenciaRemocaoAvatarService.Resultado resultado =
                materializadorPendenciaRemocaoAvatarService.materializar(
                plano.correlacaoId(),
                plano.alvosResolvidos().produto(),
                plano.alvosResolvidos().vinculosProdutoIds()
        );
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_avatar_pendencia_concluida correlacaoId={} acoes={} bloqueios={}",
                plano.correlacaoId(),
                resultado.acoesExecutadas().size(),
                resultado.bloqueios().size()
        );
        return resultado;
    }

    private ResolvedorExclusaoCadastroProdutoService resolvedorProduto(final String produto) {
        String produtoNormalizado = produto == null ? "" : produto.trim().toUpperCase(Locale.ROOT);
        return resolvedoresProduto.stream()
                .filter(candidato -> candidato.suporta(produtoNormalizado))
                .findFirst()
                .orElseThrow(() -> falha(
                        Tipo.PLANO_INVALIDO,
                        "Nenhum executor foi encontrado para o produto informado."
                ));
    }

    private void executarLimpezaAutenticacao(final ExclusaoCadastroProdutoResultado plano) {
        List<UUID> vinculosIds = plano.alvosResolvidos().vinculosProdutoIds().stream()
                .map(UUID::fromString)
                .toList();
        List<UUID> usuariosIds = plano.alvosResolvidos().usuariosAutenticacaoIds().stream()
                .map(UUID::fromString)
                .toList();
        if (vinculosIds.isEmpty() && usuariosIds.isEmpty()) {
            registrarLog(NivelLogAplicacao.INFO,
                    "exclusao_cadastro_produto_autenticacao_limpeza_ignorada correlacaoId={} motivo=alvo_vazio",
                    plano.correlacaoId()
            );
            return;
        }
        boolean excluirUsuarioCentral = deveExcluirUsuarioCentral(plano);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_autenticacao_limpeza_iniciada correlacaoId={} vinculos={} usuarios={} excluirUsuarioCentral={}",
                plano.correlacaoId(),
                vinculosIds.size(),
                usuariosIds.size(),
                excluirUsuarioCentral
        );
        exclusaoCadastroProdutoPortaSaida.limparAutenticacao(
                UUID.fromString(plano.correlacaoId()),
                vinculosIds,
                usuariosIds,
                excluirUsuarioCentral
        );
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_autenticacao_limpeza_concluida correlacaoId={}",
                plano.correlacaoId()
        );
    }

    private void validarPosCondicoesAutenticacao(final ExclusaoCadastroProdutoResultado plano) {
        List<UUID> vinculosIds = plano.alvosResolvidos().vinculosProdutoIds().stream()
                .map(UUID::fromString)
                .toList();
        List<UUID> usuariosIds = plano.alvosResolvidos().usuariosAutenticacaoIds().stream()
                .map(UUID::fromString)
                .toList();
        List<String> pendencias = exclusaoCadastroProdutoPortaSaida.consultarPendenciasAutenticacao(
                vinculosIds,
                usuariosIds,
                deveExcluirUsuarioCentral(plano)
        );
        if (!pendencias.isEmpty()) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_pos_condicao_falhou correlacaoId={} pendencias={}",
                    plano.correlacaoId(),
                    pendencias
            );
            BloqueioExclusaoCadastroProdutoResultado bloqueio = new BloqueioExclusaoCadastroProdutoResultado(
                    SISTEMA_AUTENTICACAO,
                    "pos_condicao_falhou",
                    "A exclusao foi executada, mas ainda existem registros bloqueando novo cadastro: "
                            + String.join(", ", pendencias) + "."
            );
            marcarFalha(plano, bloqueio);
            throw falha(Tipo.PLANO_INVALIDO, bloqueio.detalhe());
        }
    }

    private boolean deveExcluirUsuarioCentral(final ExclusaoCadastroProdutoResultado plano) {
        return plano.acoes().stream().anyMatch(acao ->
                SISTEMA_AUTENTICACAO.equals(acao.sistema())
                        && "APAGAR".equals(acao.tipo())
                        && "autenticacao.usuarios".equals(acao.recurso())
                        && acao.quantidade() > 0L);
    }

    private void marcarConcluida(final ExclusaoCadastroProdutoResultado plano,
                                 final List<ItemPlanoExclusaoCadastroProdutoResultado> acoesProdutoExecutadas) {
        exclusaoCadastroProdutoPortaSaida.marcarConcluida(
                UUID.fromString(plano.correlacaoId()),
                acoesProdutoExecutadas
        );
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_auditoria_concluida correlacaoId={} acoesProdutoExecutadas={}",
                plano.correlacaoId(),
                acoesProdutoExecutadas.size()
        );
    }

    private void marcarFalha(final ExclusaoCadastroProdutoResultado plano,
                             final BloqueioExclusaoCadastroProdutoResultado bloqueio) {
        exclusaoCadastroProdutoPortaSaida.marcarFalha(UUID.fromString(plano.correlacaoId()), bloqueio);
        registrarLog(NivelLogAplicacao.AVISO,
                "exclusao_cadastro_produto_auditoria_falha_registrada correlacaoId={} sistema={} codigo={}",
                plano.correlacaoId(),
                bloqueio.sistema(),
                bloqueio.codigo()
        );
    }

    private ExclusaoCadastroProdutoException falha(final Tipo tipo, final String mensagem) {
        return new ExclusaoCadastroProdutoException(tipo, mensagem);
    }

    private ExclusaoCadastroProdutoException falha(final Tipo tipo,
                                                    final String mensagem,
                                                    final Throwable causa) {
        return new ExclusaoCadastroProdutoException(tipo, mensagem, causa);
    }

    private void registrarLog(final NivelLogAplicacao nivel, final String mensagem, final Object... argumentos) {
        logAplicacao.registrar(ExclusaoCadastroProdutoExecucaoService.class, nivel, mensagem, argumentos);
    }

    private boolean temTexto(final String valor) {
        return valor != null && !valor.isBlank();
    }

    private record DryRunAprovado(String correlacaoId, ExclusaoCadastroProdutoResultado plano) {
    }
}
