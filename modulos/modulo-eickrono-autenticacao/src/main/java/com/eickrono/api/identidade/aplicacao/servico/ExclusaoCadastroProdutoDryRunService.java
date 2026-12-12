package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException;
import com.eickrono.api.identidade.aplicacao.excecao.ExclusaoCadastroProdutoException.Tipo;
import com.eickrono.api.identidade.aplicacao.modelo.ProdutoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoProdutoResolvido;
import com.eickrono.api.identidade.aplicacao.porta.entrada.SimularExclusaoCadastroProdutoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;
import com.eickrono.api.identidade.aplicacao.porta.saida.PlanejarExclusaoCadastroProdutoPortaSaida;
import com.eickrono.api.identidade.aplicacao.resultado.AlvosExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.BloqueioExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.ItemPlanoExclusaoCadastroProdutoResultado;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.UUID;
public class ExclusaoCadastroProdutoDryRunService implements SimularExclusaoCadastroProdutoPortaEntrada {

    private static final String SISTEMA_AUTENTICACAO = "EICKRONO_AUTENTICACAO_SERVIDOR";
    private static final String SISTEMA_IDENTIDADE = "EICKRONO_IDENTIDADE_SERVIDOR";
    private static final String SISTEMA_PRODUTO = "EICKRONO_PRODUTO";
    private static final String SISTEMA_KEYCLOAK = "KEYCLOAK";
    private static final String SISTEMA_STORAGE = "STORAGE_AVATAR";

    private final PlanejarExclusaoCadastroProdutoPortaSaida persistencia;
    private final List<ResolvedorExclusaoCadastroProdutoService> resolvedoresProduto;
    private final LogAplicacaoPortaSaida logAplicacao;

    public ExclusaoCadastroProdutoDryRunService(
            final PlanejarExclusaoCadastroProdutoPortaSaida persistencia,
            final List<ResolvedorExclusaoCadastroProdutoService> resolvedoresProduto,
            final LogAplicacaoPortaSaida logAplicacao) {
        this.persistencia = Objects.requireNonNull(persistencia, "persistencia é obrigatória");
        this.resolvedoresProduto = List.copyOf(
                Objects.requireNonNull(resolvedoresProduto, "resolvedoresProduto e obrigatorio")
        );
        this.logAplicacao = Objects.requireNonNull(logAplicacao, "logAplicacao é obrigatório");
    }

    @Override
    public ExclusaoCadastroProdutoResultado simular(final ExclusaoCadastroProdutoComando requisicao) {
        Objects.requireNonNull(requisicao, "requisicao e obrigatoria");
        if (!requisicao.dryRun()) {
            throw new ExclusaoCadastroProdutoException(
                    Tipo.PLANO_INVALIDO,
                    "Use o servico de execucao para dryRun=false."
            );
        }
        ExclusaoCadastroProdutoResultado resposta = planejar(requisicao, true);
        registrarOperacao(requisicao, resposta);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_dryrun_registrado correlacaoId={} produto={} usuarioPublicoProdutoInformado={} usuariosResolvidos={} vinculosResolvidos={} acoes={} preservados={} bloqueios={}",
                resposta.correlacaoId(),
                resposta.alvosResolvidos().produto(),
                temTexto(resposta.alvosResolvidos().usuarioPublicoProduto()),
                resposta.alvosResolvidos().usuariosAutenticacaoIds().size(),
                resposta.alvosResolvidos().vinculosProdutoIds().size(),
                resposta.acoes().size(),
                resposta.preservados().size(),
                resposta.bloqueios().size()
        );
        return resposta;
    }

    ExclusaoCadastroProdutoResultado planejar(final ExclusaoCadastroProdutoComando requisicao,
                                                final boolean dryRun) {
        return planejar(requisicao, dryRun, UUID.randomUUID().toString());
    }

    ExclusaoCadastroProdutoResultado planejar(final ExclusaoCadastroProdutoComando requisicao,
                                                final boolean dryRun,
                                                final String correlacaoId) {
        Objects.requireNonNull(requisicao, "requisicao e obrigatoria");
        validar(requisicao);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_planejamento_iniciado dryRun={} correlacaoId={} usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={}",
                dryRun,
                correlacaoId,
                temTexto(requisicao.usuarioPublicoProduto()),
                requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank()
        );

        List<ItemPlanoExclusaoCadastroProdutoResultado> acoes = new ArrayList<>();
        List<ItemPlanoExclusaoCadastroProdutoResultado> preservados = new ArrayList<>();
        List<BloqueioExclusaoCadastroProdutoResultado> bloqueios = new ArrayList<>();

        ProdutoResolvido produto = resolverProduto(requisicao.produto());
        if (produto == null) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_produto_nao_resolvido correlacaoId={}",
                    correlacaoId
            );
            bloqueios.add(new BloqueioExclusaoCadastroProdutoResultado(
                    SISTEMA_AUTENTICACAO,
                    "produto_nao_encontrado",
                    "Nenhum cliente de ecossistema ativo foi encontrado para o produto informado."
            ));
            ExclusaoCadastroProdutoResultado resposta =
                    resposta(requisicao, dryRun, correlacaoId, List.of(), List.of(), acoes, preservados, bloqueios);
            return resposta;
        }

        List<VinculoProdutoResolvido> vinculos = resolverVinculosProduto(produto, requisicao);
        List<String> usuariosIds = vinculos.stream().map(VinculoProdutoResolvido::usuarioId).distinct().toList();
        List<String> vinculosIds = vinculos.stream().map(VinculoProdutoResolvido::vinculoId).distinct().toList();
        boolean usuarioCentralExclusivoDoProduto =
                !usuariosIds.isEmpty() && contarVinculosAtivosForaDoAlvo(usuariosIds, vinculosIds) == 0L;
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_alvo_resolvido correlacaoId={} produto={} produtoId={} vinculos={} usuarios={} usuarioCentralExclusivoDoProduto={}",
                correlacaoId,
                produto.codigo(),
                produto.id(),
                vinculosIds.size(),
                usuariosIds.size(),
                usuarioCentralExclusivoDoProduto
        );

        adicionarAcoesAutenticacao(usuariosIds, vinculosIds, usuarioCentralExclusivoDoProduto, acoes, preservados);
        adicionarPlanoKeycloak(usuariosIds, usuarioCentralExclusivoDoProduto, acoes, preservados, bloqueios);
        adicionarPlanoStorageAvatar(vinculosIds, acoes, preservados);
        adicionarPlanoProduto(produto.codigo(), requisicao, !vinculosIds.isEmpty(), acoes, preservados, bloqueios);
        adicionarPreservados(usuariosIds, preservados);

        if (usuariosIds.isEmpty()) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_alvo_nao_resolvido correlacaoId={} produto={} usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={}",
                    correlacaoId,
                    produto.codigo(),
                    temTexto(requisicao.usuarioPublicoProduto()),
                    requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank()
            );
            bloqueios.add(new BloqueioExclusaoCadastroProdutoResultado(
                    SISTEMA_AUTENTICACAO,
                    "alvo_nao_resolvido",
                    "Nenhum vinculo usuario/produto foi encontrado para os identificadores informados."
            ));
        }

        ExclusaoCadastroProdutoResultado resposta =
                resposta(requisicao, dryRun, correlacaoId, usuariosIds, vinculosIds, acoes, preservados, bloqueios);
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_planejamento_concluido dryRun={} correlacaoId={} acoes={} preservados={} bloqueios={}",
                dryRun,
                correlacaoId,
                resposta.acoes().size(),
                resposta.preservados().size(),
                resposta.bloqueios().size()
        );
        return resposta;
    }

    private void validar(final ExclusaoCadastroProdutoComando requisicao) {
        if (!temTexto(requisicao.produto())) {
            throw new ExclusaoCadastroProdutoException(Tipo.SOLICITACAO_INVALIDA, "produto e obrigatorio.");
        }
        if (!temTexto(requisicao.usuarioPublicoProduto())
                && !temTexto(requisicao.perfilProdutoId())) {
            throw new ExclusaoCadastroProdutoException(
                    Tipo.SOLICITACAO_INVALIDA,
                    "usuarioPublicoProduto ou perfilProdutoId deve ser informado."
            );
        }
    }

    private ProdutoResolvido resolverProduto(final String produto) {
        return persistencia.buscarProduto(normalizar(produto), produto).orElse(null);
    }

    private List<VinculoProdutoResolvido> resolverVinculosProduto(
            final ProdutoResolvido produto,
            final ExclusaoCadastroProdutoComando requisicao) {
        String usuarioPublicoProduto = normalizar(requisicao.usuarioPublicoProduto());
        UUID vinculoId = uuidOuNulo(requisicao.perfilProdutoId());
        List<VinculoProdutoResolvido> vinculos = persistencia.buscarVinculos(
                produto.id(),
                usuarioPublicoProduto,
                vinculoId
        );
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_vinculos_consultados produto={} usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={} quantidade={}",
                produto.codigo(),
                temTexto(requisicao.usuarioPublicoProduto()),
                requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank(),
                vinculos.size()
        );
        return vinculos;
    }

    private void adicionarAcoesAutenticacao(final List<String> usuariosIds,
                                            final List<String> vinculosIds,
                                            final boolean usuarioCentralExclusivoDoProduto,
                                            final List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
                                            final List<ItemPlanoExclusaoCadastroProdutoResultado> preservados) {
        acoes.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "APAGAR",
                "autenticacao.usuarios_clientes_ecossistema",
                vinculosIds.size()
        ));
        acoes.add(acaoPorVinculos("identidade.avatar_usuario", vinculosIds));
        acoes.add(anonimizarPorVinculos("auditoria.usuarios_clientes_ecossistema_historico", vinculosIds));
        if (usuarioCentralExclusivoDoProduto) {
            acoes.add(acaoPorUsuarios("autenticacao.usuarios_formas_acesso", usuariosIds));
            acoes.add(acaoPorUsuarios("autenticacao.cadastros_conta", usuariosIds));
            acoes.add(acaoPorUsuarios("autenticacao.recuperacoes_senha", usuariosIds));
            acoes.add(acaoPorUsuarios("seguranca.credenciais_atestacao_dispositivo", usuariosIds));
            acoes.add(acaoTokensDispositivoPorUsuarios(usuariosIds));
            acoes.add(acaoPorUsuarios("dispositivos.dispositivos_confiaveis", usuariosIds));
            acoes.add(acaoPorUsuarios("dispositivos.registros_dispositivo", usuariosIds));
            acoes.add(anonimizarPorUsuarios("seguranca.atestacoes_app_desafios", usuariosIds));
            acoes.add(anonimizarPorUsuarios("auditoria.operacoes_atestadas", usuariosIds));
            acoes.add(anonimizarPorUsuarios("auditoria.usuarios_historico", usuariosIds));
            acoes.add(acaoPorUsuariosCentrais("autenticacao.usuarios", usuariosIds));
            return;
        }
        preservados.add(preservarPorUsuarios("autenticacao.usuarios_formas_acesso", usuariosIds));
        preservados.add(preservarPorUsuarios("autenticacao.cadastros_conta", usuariosIds));
        preservados.add(preservarPorUsuarios("autenticacao.recuperacoes_senha", usuariosIds));
        preservados.add(preservarPorUsuarios("seguranca.credenciais_atestacao_dispositivo", usuariosIds));
        preservados.add(preservarTokensDispositivoPorUsuarios(usuariosIds));
        preservados.add(preservarPorUsuarios("dispositivos.dispositivos_confiaveis", usuariosIds));
        preservados.add(preservarPorUsuarios("dispositivos.registros_dispositivo", usuariosIds));
        preservados.add(preservarPorUsuarios("seguranca.atestacoes_app_desafios", usuariosIds));
        preservados.add(preservarPorUsuarios("auditoria.operacoes_atestadas", usuariosIds));
        preservados.add(preservarPorUsuarios("auditoria.usuarios_historico", usuariosIds));
        preservados.add(preservarPorUsuariosCentrais("autenticacao.usuarios", usuariosIds));
    }

    private ItemPlanoExclusaoCadastroProdutoResultado acaoPorUsuarios(final String tabela,
                                                                        final List<String> usuariosIds) {
        return acaoPorUsuariosColuna(tabela, "usuario_id", usuariosIds);
    }

    private ItemPlanoExclusaoCadastroProdutoResultado acaoPorUsuariosColuna(final String tabela,
                                                                              final String coluna,
                                                                              final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "APAGAR",
                tabela,
                contarPorIds(tabela, coluna, usuariosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado acaoPorUsuariosCentrais(final String tabela,
                                                                                final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "APAGAR",
                tabela,
                contarPorIds(tabela, "id", usuariosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado acaoPorVinculos(final String tabela,
                                                                        final List<String> vinculosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "APAGAR",
                tabela,
                contarPorIds(tabela, "usuario_cliente_id", vinculosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado anonimizarPorVinculos(final String tabela,
                                                                              final List<String> vinculosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "ANONIMIZAR",
                tabela,
                contarPorIds(tabela, "vinculo_id", vinculosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado anonimizarPorUsuarios(final String tabela,
                                                                              final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "ANONIMIZAR",
                tabela,
                contarPorIds(tabela, "usuario_id", usuariosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado acaoTokensDispositivoPorUsuarios(
            final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "APAGAR",
                "dispositivos.tokens_dispositivo",
                contarTokensDispositivoPorUsuarios(usuariosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado preservarPorUsuarios(final String tabela,
                                                                             final List<String> usuariosIds) {
        return preservarPorUsuariosColuna(tabela, "usuario_id", usuariosIds);
    }

    private ItemPlanoExclusaoCadastroProdutoResultado preservarPorUsuariosColuna(final String tabela,
                                                                                   final String coluna,
                                                                                   final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "PRESERVAR",
                tabela,
                contarPorIds(tabela, coluna, usuariosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado preservarPorUsuariosCentrais(final String tabela,
                                                                                     final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "PRESERVAR",
                tabela,
                contarPorIds(tabela, "id", usuariosIds)
        );
    }

    private ItemPlanoExclusaoCadastroProdutoResultado preservarTokensDispositivoPorUsuarios(
            final List<String> usuariosIds) {
        return new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "PRESERVAR",
                "dispositivos.tokens_dispositivo",
                contarTokensDispositivoPorUsuarios(usuariosIds)
        );
    }

    private long contarPorIds(final String tabela, final String coluna, final List<String> ids) {
        return persistencia.contarPorIds(tabela, coluna, ids);
    }

    private long contarTokensDispositivoPorUsuarios(final List<String> usuariosIds) {
        return persistencia.contarTokensDispositivoPorUsuarios(usuariosIds);
    }

    private void adicionarPreservados(final List<String> usuariosIds,
                                      final List<ItemPlanoExclusaoCadastroProdutoResultado> preservados) {
        List<UUID> pessoasIds = resolverPessoasIds(usuariosIds);
        preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_IDENTIDADE,
                "PRESERVAR",
                "identidade.pessoas",
                contarIdentidadePorPessoa("identidade.pessoas", "id", pessoasIds)
        ));
        preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_IDENTIDADE,
                "PRESERVAR",
                "identidade.contatos_email",
                contarIdentidadePorPessoa("identidade.contatos_email", "pessoa_id", pessoasIds)
        ));
        preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_AUTENTICACAO,
                "NAO_TOCAR",
                "catalogo.clientes_ecossistema",
                0L
        ));
    }

    private List<UUID> resolverPessoasIds(final List<String> usuariosIds) {
        return persistencia.buscarPessoasIds(usuariosIds);
    }

    private long contarIdentidadePorPessoa(final String tabela, final String coluna, final List<UUID> pessoasIds) {
        OptionalLong quantidade = persistencia.contarIdentidadePorPessoa(tabela, coluna, pessoasIds);
        if (quantidade.isEmpty()) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_identidade_preservada_indisponivel tabela={} motivo=tabela_ausente",
                    tabela
            );
            return 0L;
        }
        return quantidade.getAsLong();
    }

    private void adicionarPlanoKeycloak(final List<String> usuariosIds,
                                        final boolean usuarioCentralExclusivoDoProduto,
                                        final List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
                                        final List<ItemPlanoExclusaoCadastroProdutoResultado> preservados,
                                        final List<BloqueioExclusaoCadastroProdutoResultado> bloqueios) {
        if (usuariosIds.isEmpty()) {
            return;
        }
        long usuariosComSubKeycloak = persistencia.buscarSubjectsKeycloak(usuariosIds).stream()
                .filter(ExclusaoCadastroProdutoDryRunService::temTexto)
                .count();
        if (usuarioCentralExclusivoDoProduto) {
            acoes.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                    SISTEMA_KEYCLOAK,
                    "APAGAR",
                    "realm eickrono user_entity",
                    usuariosComSubKeycloak
            ));
        } else {
            preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                    SISTEMA_KEYCLOAK,
                    "PRESERVAR",
                    "realm eickrono user_entity",
                    usuariosComSubKeycloak
            ));
        }
        preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_KEYCLOAK,
                "NAO_TOCAR",
                "realm master admin",
                0L
        ));
        preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_KEYCLOAK,
                "NAO_TOCAR",
                "clients e identity providers globais",
                0L
        ));
        if (usuarioCentralExclusivoDoProduto && usuariosComSubKeycloak < usuariosIds.size()) {
            bloqueios.add(new BloqueioExclusaoCadastroProdutoResultado(
                    SISTEMA_KEYCLOAK,
                    "keycloak_sub_nao_resolvido",
                    "Um ou mais usuarios de autenticacao nao possuem sub_remoto para localizar o usuario Keycloak."
            ));
        }
    }

    private long contarVinculosAtivosForaDoAlvo(final List<String> usuariosIds, final List<String> vinculosIds) {
        return persistencia.contarVinculosAtivosForaAlvo(usuariosIds, vinculosIds);
    }

    private void adicionarPlanoStorageAvatar(final List<String> vinculosIds,
                                             final List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
                                             final List<ItemPlanoExclusaoCadastroProdutoResultado> preservados) {
        acoes.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_STORAGE,
                "MATERIALIZAR_PENDENCIA",
                "identidade.avatar_usuario.storage_key",
                contarAvatares(vinculosIds, true)
        ));
        preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                SISTEMA_STORAGE,
                "NAO_APAGAR_URL_EXTERNA",
                "identidade.avatar_usuario.url_avatar sem storage_key",
                contarAvatares(vinculosIds, false)
        ));
    }

    private long contarAvatares(final List<String> vinculosIds, final boolean comStorageKey) {
        return persistencia.contarAvatares(vinculosIds, comStorageKey);
    }

    private void adicionarPlanoProduto(final String produto,
                                       final ExclusaoCadastroProdutoComando requisicao,
                                       final boolean alvoAutenticacaoResolvido,
                                       final List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
                                       final List<ItemPlanoExclusaoCadastroProdutoResultado> preservados,
                                       final List<BloqueioExclusaoCadastroProdutoResultado> bloqueios) {
        ResolvedorExclusaoCadastroProdutoService resolvedor = resolvedoresProduto.stream()
                .filter(candidato -> candidato.suporta(produto))
                .findFirst()
                .orElse(null);
        if (resolvedor == null) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_resolvedor_produto_ausente produto={} usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={}",
                    produto,
                    temTexto(requisicao.usuarioPublicoProduto()),
                    requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank()
            );
            bloqueios.add(new BloqueioExclusaoCadastroProdutoResultado(
                    SISTEMA_PRODUTO,
                    "resolvedor_nao_implementado",
                    "Nenhum resolvedor de dryRun foi encontrado para o produto informado."
            ));
            return;
        }
        ResolvedorExclusaoCadastroProdutoService.Resultado resultado =
                resolvedor.simular(requisicao.usuarioPublicoProduto(), requisicao.perfilProdutoId());
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_resolvedor_produto_dryrun_concluido produto={} usuarioPublicoProdutoInformado={} acoes={} preservados={} bloqueios={}",
                produto,
                temTexto(requisicao.usuarioPublicoProduto()),
                resultado.acoes().size(),
                resultado.preservados().size(),
                resultado.bloqueios().size()
        );
        acoes.addAll(resultado.acoes());
        preservados.addAll(resultado.preservados());
        if (alvoAutenticacaoResolvido && bloqueiosProdutoIndicamAlvoAusente(resultado)) {
            registrarLog(NivelLogAplicacao.AVISO,
                    "exclusao_cadastro_produto_produto_sem_alvo_ignorado produto={} usuarioPublicoProdutoInformado={} perfilProdutoIdPresente={} motivo=limpeza_vinculo_autenticacao_orfao",
                    produto,
                    temTexto(requisicao.usuarioPublicoProduto()),
                    requisicao.perfilProdutoId() != null && !requisicao.perfilProdutoId().isBlank()
            );
            preservados.add(new ItemPlanoExclusaoCadastroProdutoResultado(
                    SISTEMA_PRODUTO,
                    "NAO_TOCAR",
                    "produto sem perfil correspondente",
                    0L
            ));
            return;
        }
        bloqueios.addAll(resultado.bloqueios());
    }

    private boolean bloqueiosProdutoIndicamAlvoAusente(
            final ResolvedorExclusaoCadastroProdutoService.Resultado resultado) {
        return resultado.acoes().isEmpty()
                && resultado.preservados().isEmpty()
                && !resultado.bloqueios().isEmpty()
                && resultado.bloqueios().stream()
                .allMatch(bloqueio -> "alvo_nao_resolvido".equals(bloqueio.codigo()));
    }

    private ExclusaoCadastroProdutoResultado resposta(final ExclusaoCadastroProdutoComando requisicao,
                                                        final boolean dryRun,
                                                        final String correlacaoId,
                                                        final List<String> usuariosIds,
                                                        final List<String> vinculosIds,
                                                        final List<ItemPlanoExclusaoCadastroProdutoResultado> acoes,
                                                        final List<ItemPlanoExclusaoCadastroProdutoResultado> preservados,
                                                        final List<BloqueioExclusaoCadastroProdutoResultado> bloqueios) {
        return new ExclusaoCadastroProdutoResultado(
                correlacaoId,
                dryRun,
                new AlvosExclusaoCadastroProdutoResultado(
                        requisicao.produto(),
                        requisicao.usuarioPublicoProduto(),
                        requisicao.perfilProdutoId(),
                        usuariosIds,
                        vinculosIds
                ),
                List.copyOf(acoes),
                List.copyOf(preservados),
                List.copyOf(bloqueios)
        );
    }

    void registrarOperacao(final ExclusaoCadastroProdutoComando requisicao,
                           final ExclusaoCadastroProdutoResultado resposta) {
        UUID exclusaoId = UUID.randomUUID();
        UUID correlacaoId = UUID.fromString(resposta.correlacaoId());
        String status = resposta.bloqueios().isEmpty()
                ? (resposta.dryRun() ? "PLANEJADA" : "EM_EXECUCAO")
                : "BLOQUEADA";
        persistencia.registrarOperacao(
                exclusaoId,
                correlacaoId,
                uuidOuNulo(requisicao.perfilProdutoId()),
                status,
                requisicao,
                resposta
        );
        registrarLog(NivelLogAplicacao.INFO,
                "exclusao_cadastro_produto_auditoria_operacao_inserida exclusaoId={} correlacaoId={} dryRun={} status={} acoes={} preservados={} bloqueios={}",
                exclusaoId,
                correlacaoId,
                resposta.dryRun(),
                status,
                resposta.acoes().size(),
                resposta.preservados().size(),
                resposta.bloqueios().size()
        );
    }

    private void registrarLog(final NivelLogAplicacao nivel, final String mensagem, final Object... argumentos) {
        logAplicacao.registrar(ExclusaoCadastroProdutoDryRunService.class, nivel, mensagem, argumentos);
    }

    private static boolean temTexto(final String valor) {
        return valor != null && !valor.isBlank();
    }

    private static String normalizar(final String valor) {
        if (!temTexto(valor)) {
            return null;
        }
        return valor.trim().toLowerCase(Locale.ROOT);
    }

    private static UUID uuidOuNulo(final String valor) {
        if (!temTexto(valor)) {
            return null;
        }
        try {
            return UUID.fromString(valor.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
