package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;

import com.eickrono.api.identidade.aplicacao.excecao.VinculoSocialException;
import com.eickrono.api.identidade.aplicacao.comando.AtualizarAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.comando.UploadAvatarPreferidoComando;
import com.eickrono.api.identidade.aplicacao.modelo.AvatarCadastroConfirmado;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarVinculosSociaisPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.ValidarSenhaAtualPortaSaida;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoSocialResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosSociaisResultado;
import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import com.eickrono.api.identidade.aplicacao.porta.saida.FormaAcessoRepositorioPortaSaida;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
/**
 * Serviço para manutenção de vínculos sociais.
 */
public class VinculoSocialService implements GerenciarVinculosSociaisPortaEntrada {

    private final FormaAcessoRepositorioPortaSaida formaAcessoRepositorio;
    private final AuditoriaService auditoriaService;
    private final ProvisionamentoIdentidadeService provisionamentoIdentidadeService;
    private final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final ValidarSenhaAtualPortaSaida validarSenhaAtual;
    private final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico;
    private final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc;
    private final UploadAvatarCadastroServico uploadAvatarCadastroServico;

    public VinculoSocialService(FormaAcessoRepositorioPortaSaida formaAcessoRepositorio,
                                AuditoriaService auditoriaService,
                                ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak,
                                ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                ValidarSenhaAtualPortaSaida validarSenhaAtual,
                                ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
                                UploadAvatarCadastroServico uploadAvatarCadastroServico) {
        this.formaAcessoRepositorio = formaAcessoRepositorio;
        this.auditoriaService = auditoriaService;
        this.provisionamentoIdentidadeService = provisionamentoIdentidadeService;
        this.clienteAdministracaoVinculosSociaisKeycloak = clienteAdministracaoVinculosSociaisKeycloak;
        this.clienteAdministracaoCadastroKeycloak = clienteAdministracaoCadastroKeycloak;
        this.validarSenhaAtual = validarSenhaAtual;
        this.resolvedorProjetoFluxoPublico = resolvedorProjetoFluxoPublico;
        this.avatarSocialProjetoJdbc = avatarSocialProjetoJdbc;
        this.uploadAvatarCadastroServico = uploadAvatarCadastroServico;
    }

    public VinculosSociaisResultado listar(final IdentidadeAutenticada identidade) {
        return listar(identidade, null);
    }

    @Override
    public VinculosSociaisResultado listar(final IdentidadeAutenticada identidade,
                                           final String aplicacaoId) {
        IdentidadeAutenticada identidadeLocal = Objects.requireNonNull(identidade, "identidade é obrigatória");
        Pessoa pessoa = provisionamentoIdentidadeService.provisionarOuAtualizar(identidadeLocal);
        return sincronizarEListar(identidadeLocal, pessoa, aplicacaoId);
    }

    @Override
    public VinculosSociaisResultado sincronizar(final IdentidadeAutenticada identidade,
                                                final String aliasProvedor,
                                                final String aplicacaoId) {
        ProvedorVinculoSocial provedor = validarProvedor(aliasProvedor);
        IdentidadeAutenticada identidadeLocal = Objects.requireNonNull(identidade, "identidade é obrigatória");
        Pessoa pessoa = provisionamentoIdentidadeService.provisionarOuAtualizar(identidadeLocal);
        VinculosSociaisResultado resposta = sincronizarEListar(identidadeLocal, pessoa, aplicacaoId);
        auditoriaService.registrarEvento(
                "VINCULO_SOCIAL_SINCRONIZADO",
                identidadeLocal.sub(),
                "Provedor=" + provedor.getAliasApi());
        return resposta;
    }

    @Override
    public VinculosSociaisResultado vincularValidado(final IdentidadeAutenticada identidade,
                                               final String aliasProvedor,
                                               final CredencialSocialValidada credencial,
                                               final boolean avatarPreferido,
                                               final String aplicacaoId) {
        ProvedorVinculoSocial provedor = validarProvedor(aliasProvedor);
        CredencialSocialValidada credencialSocial = Objects.requireNonNull(credencial, "credencial é obrigatória");
        VinculoSocialConfirmadoCadastro vinculo = new VinculoSocialConfirmadoCadastro(
                provedor.getAliasApi(),
                credencialSocial.identificadorExterno(),
                credencialSocial.nomeUsuarioExterno(),
                credencialSocial.email(),
                credencialSocial.nomeCompleto(),
                credencialSocial.urlAvatarExterno(),
                avatarPreferido);
        String identificadorExterno = normalizarTexto(vinculo.identificadorExterno());
        if (identificadorExterno == null) {
            throw VinculoSocialException.solicitacaoInvalida("Identificador social externo é obrigatório.");
        }
        IdentidadeAutenticada identidadeLocal = Objects.requireNonNull(identidade, "identidade é obrigatória");
        Pessoa pessoa = provisionamentoIdentidadeService.provisionarOuAtualizar(identidadeLocal);
        IdentidadeFederadaKeycloak identidadeFederada = new IdentidadeFederadaKeycloak(
                provedor,
                identificadorExterno,
                normalizarTexto(vinculo.nomeUsuarioExterno()),
                normalizarTexto(vinculo.nomeCompleto()),
                normalizarTexto(vinculo.urlAvatarExterno()));
        validarConflitoVinculoSocial(pessoa, identidadeFederada);
        clienteAdministracaoCadastroKeycloak.vincularIdentidadeFederada(identidadeLocal.sub(), identidadeFederada);

        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        List<IdentidadeFederadaKeycloak> identidadesFederadas = new ArrayList<>(
                clienteAdministracaoVinculosSociaisKeycloak.listarIdentidadesFederadas(identidadeLocal.sub()));
        if (!contemIdentidadeFederada(identidadesFederadas, identidadeFederada)) {
            identidadesFederadas.add(identidadeFederada);
        }
        identidadesFederadas = enriquecerIdentidadesFederadas(
                identidadesFederadas,
                provedor,
                identidadeFederada.nomeExibicaoExterno(),
                identidadeFederada.urlAvatarExterno());
        reconciliarFormasAcessoSociais(pessoa, identidadesFederadas, instanteSincronizacao);
        sincronizarAvataresMultiapp(identidadeLocal, pessoa, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        if (avatarPreferido && normalizarTexto(vinculo.urlAvatarExterno()) != null) {
            resolverProjetoOpcional(aplicacaoId).ifPresent(projeto -> avatarSocialProjetoJdbc.definirAvatarSocial(
                    identidadeLocal.sub(),
                    projeto.clienteEcossistemaId(),
                    provedor,
                    instanteSincronizacao));
        }
        auditoriaService.registrarEvento(
                "VINCULO_SOCIAL_VINCULADO",
                identidadeLocal.sub(),
                "Provedor=" + provedor.getAliasApi());
        return montarResposta(
                formaAcessoRepositorio.findByPessoa(pessoa),
                resolverProjetoOpcional(aplicacaoId),
                identidadeLocal.sub());
    }

    public VinculosSociaisResultado remover(final IdentidadeAutenticada identidade, final String aliasProvedor) {
        return remover(identidade, aliasProvedor, null, null);
    }

    @Override
    public VinculosSociaisResultado remover(final IdentidadeAutenticada identidade,
                                      final String aliasProvedor,
                                      final String senhaConfirmacao,
                                      final String aplicacaoId) {
        ProvedorVinculoSocial provedor = validarProvedor(aliasProvedor);
        IdentidadeAutenticada identidadeLocal = Objects.requireNonNull(identidade, "identidade é obrigatória");
        Pessoa pessoa = provisionamentoIdentidadeService.provisionarOuAtualizar(identidadeLocal);
        confirmarReautenticacaoPorSenha(pessoa, provedor, senhaConfirmacao);
        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        clienteAdministracaoVinculosSociaisKeycloak.removerIdentidadeFederada(identidadeLocal.sub(), provedor);
        List<IdentidadeFederadaKeycloak> identidadesFederadas = clienteAdministracaoVinculosSociaisKeycloak
                .listarIdentidadesFederadas(identidadeLocal.sub());
        reconciliarFormasAcessoSociais(pessoa, identidadesFederadas, instanteSincronizacao);
        sincronizarAvataresMultiapp(identidadeLocal, pessoa, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        auditoriaService.registrarEvento("VINCULO_SOCIAL_REMOVIDO", identidadeLocal.sub(),
                "Provedor=" + provedor.getAliasApi());
        return montarResposta(
                formaAcessoRepositorio.findByPessoa(pessoa),
                resolverProjetoOpcional(aplicacaoId),
                identidadeLocal.sub());
    }

    @Override
    public VinculosSociaisResultado atualizarAvatarPreferido(final IdentidadeAutenticada identidade,
                                                             final AtualizarAvatarPreferidoComando requisicao) {
        IdentidadeAutenticada identidadeLocal = Objects.requireNonNull(identidade, "identidade é obrigatória");
        Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(requisicao.aplicacaoId());
        OffsetDateTime agora = OffsetDateTime.now();
        String origem = Objects.requireNonNull(requisicao.origem(), "origem é obrigatória").trim().toUpperCase(Locale.ROOT);
        switch (origem) {
            case "SOCIAL" -> avatarSocialProjetoJdbc.definirAvatarSocial(
                    identidadeLocal.sub(),
                    projeto.clienteEcossistemaId(),
                    validarProvedor(requisicao.provedor()),
                    agora
            );
            case "URL_EXTERNA" -> avatarSocialProjetoJdbc.definirAvatarUrl(
                    identidadeLocal.sub(),
                    projeto.clienteEcossistemaId(),
                    requisicao.url(),
                    agora
            );
            case "NENHUM" -> avatarSocialProjetoJdbc.limparAvatarPreferido(
                    identidadeLocal.sub(),
                    projeto.clienteEcossistemaId(),
                    agora
            );
            default -> throw VinculoSocialException.solicitacaoInvalida("Origem de avatar preferido inválida.");
        }
        Pessoa pessoa = provisionamentoIdentidadeService.provisionarOuAtualizar(identidadeLocal);
        return montarResposta(
                formaAcessoRepositorio.findByPessoa(pessoa),
                Optional.of(projeto),
                identidadeLocal.sub());
    }

    @Override
    public VinculosSociaisResultado uploadAvatarPreferido(final IdentidadeAutenticada identidade,
                                                          final UploadAvatarPreferidoComando requisicao) {
        IdentidadeAutenticada identidadeLocal = Objects.requireNonNull(identidade, "identidade é obrigatória");
        Objects.requireNonNull(requisicao, "requisicao é obrigatória");
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(requisicao.aplicacaoId());
        AvatarCadastroConfirmado avatarMaterializado = uploadAvatarCadastroServico.materializar(
                new AvatarCadastroConfirmado(
                        "THIMISU",
                        null,
                        null,
                        requisicao.nomeArquivo(),
                        requisicao.contentType(),
                        requisicao.tamanhoBytes(),
                        null,
                        null,
                        requisicao.conteudoBase64(),
                        true
                )
        );
        if (avatarMaterializado == null || normalizarTexto(avatarMaterializado.urlAvatar()) == null) {
            throw VinculoSocialException.servicoExternoIndisponivel(
                    "Nao foi possivel materializar o avatar do usuario.");
        }
        OffsetDateTime agora = OffsetDateTime.now();
        avatarSocialProjetoJdbc.definirAvatarUrl(
                identidadeLocal.sub(),
                projeto.clienteEcossistemaId(),
                avatarMaterializado.urlAvatar(),
                agora
        );
        Pessoa pessoa = provisionamentoIdentidadeService.provisionarOuAtualizar(identidadeLocal);
        return montarResposta(
                formaAcessoRepositorio.findByPessoa(pessoa),
                Optional.of(projeto),
                identidadeLocal.sub());
    }

    private boolean possuiAutenticacaoPorSenha(final Pessoa pessoa) {
        return formaAcessoRepositorio.findByPessoa(pessoa).stream()
                .anyMatch(formaAcesso -> formaAcesso.getTipo() == TipoFormaAcesso.EMAIL_SENHA);
    }

    private void confirmarReautenticacaoPorSenha(final Pessoa pessoa,
                                                 final ProvedorVinculoSocial provedor,
                                                 final String senhaConfirmacao) {
        if (senhaConfirmacao == null || senhaConfirmacao.isBlank()) {
            throw VinculoSocialException.senhaConfirmacaoObrigatoria(provedor.getAliasApi());
        }
        if (!possuiAutenticacaoPorSenha(pessoa)) {
            throw VinculoSocialException.reautenticacaoIndisponivel(provedor.getAliasApi());
        }
        if (!validarSenhaAtual.validar(pessoa.getEmail(), senhaConfirmacao)) {
            throw VinculoSocialException.senhaConfirmacaoInvalida(provedor.getAliasApi());
        }
    }


    private void validarConflitoVinculoSocial(final Pessoa pessoa,
                                              final IdentidadeFederadaKeycloak identidadeFederada) {
        Optional<FormaAcesso> conflito = formaAcessoRepositorio.findByTipoAndProvedorAndIdentificador(
                TipoFormaAcesso.SOCIAL,
                identidadeFederada.provedor().getAliasFormaAcesso(),
                identidadeFederada.identificadorCanonico()
        );
        if (conflito.isPresent() && !Objects.equals(conflito.orElseThrow().getPessoa().getId(), pessoa.getId())) {
            throw VinculoSocialException.conflito("Esta conta social já está vinculada a outro usuário.");
        }
    }


    private void reconciliarFormasAcessoSociais(final Pessoa pessoa,
                                                final List<IdentidadeFederadaKeycloak> identidadesFederadas,
                                                final OffsetDateTime instanteSincronizacao) {
        Map<ProvedorVinculoSocial, FormaAcesso> existentes = formaAcessoRepositorio.findByPessoa(pessoa).stream()
                .filter(forma -> forma.getTipo() == TipoFormaAcesso.SOCIAL)
                .filter(forma -> ProvedorVinculoSocial.fromAlias(forma.getProvedor().toLowerCase(Locale.ROOT)).isPresent())
                .collect(LinkedHashMap::new,
                        (mapa, forma) -> ProvedorVinculoSocial.fromAlias(forma.getProvedor().toLowerCase(Locale.ROOT))
                                .ifPresent(provedor -> mapa.put(provedor, forma)),
                        Map::putAll);
        Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak> remotos = indexarPorProvedor(identidadesFederadas);

        for (ProvedorVinculoSocial provedor : ProvedorVinculoSocial.values()) {
            IdentidadeFederadaKeycloak identidadeFederada = remotos.get(provedor);
            FormaAcesso existente = existentes.get(provedor);
            if (identidadeFederada == null) {
                continue;
            }
            String identificadorCanonico = identidadeFederada.identificadorCanonico();
            Optional<FormaAcesso> conflito = formaAcessoRepositorio.findByTipoAndProvedorAndIdentificador(
                    TipoFormaAcesso.SOCIAL,
                    provedor.getAliasFormaAcesso(),
                    identificadorCanonico);
            if (conflito.isPresent() && !Objects.equals(conflito.orElseThrow().getPessoa().getId(), pessoa.getId())) {
                throw new IllegalStateException("Forma de acesso social já vinculada a outra pessoa");
            }
            if (existente == null) {
                formaAcessoRepositorio.save(new FormaAcesso(
                        pessoa,
                        TipoFormaAcesso.SOCIAL,
                        provedor.getAliasFormaAcesso(),
                        identificadorCanonico,
                        false,
                        instanteSincronizacao,
                        instanteSincronizacao,
                        identidadeFederada.nomeExibicaoExterno(),
                        identidadeFederada.urlAvatarExterno(),
                        identidadeFederada.urlAvatarExterno() == null ? null : instanteSincronizacao));
                continue;
            }
            existente.atualizarIdentificador(identificadorCanonico, false, instanteSincronizacao);
            existente.atualizarDadosExternos(
                    identidadeFederada.nomeExibicaoExterno(),
                    identidadeFederada.urlAvatarExterno(),
                    instanteSincronizacao);
            formaAcessoRepositorio.save(existente);
        }

        List<FormaAcesso> obsoletos = existentes.entrySet().stream()
                .filter(entry -> !remotos.containsKey(entry.getKey()))
                .map(Map.Entry::getValue)
                .toList();
        if (!obsoletos.isEmpty()) {
            formaAcessoRepositorio.deleteAll(obsoletos);
        }
    }

    private Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak> indexarPorProvedor(
            final List<IdentidadeFederadaKeycloak> identidadesFederadas) {
        Map<ProvedorVinculoSocial, IdentidadeFederadaKeycloak> remotos = new LinkedHashMap<>();
        for (IdentidadeFederadaKeycloak identidadeFederada : identidadesFederadas) {
            remotos.put(identidadeFederada.provedor(), identidadeFederada);
        }
        return remotos;
    }

    private VinculosSociaisResultado montarResposta(final List<FormaAcesso> formasAcessoPersistidas,
                                                    final Optional<ProjetoFluxoPublicoResolvido> projeto,
                                                    final String subjectRemoto) {
        Map<ProvedorVinculoSocial, FormaAcesso> formasPorProvedor = formasAcessoPersistidas.stream()
                .filter(forma -> forma.getTipo() == TipoFormaAcesso.SOCIAL)
                .filter(forma -> resolverProvedor(forma.getProvedor()).isPresent())
                .collect(LinkedHashMap::new,
                        (mapa, forma) -> resolverProvedor(forma.getProvedor())
                                .ifPresent(provedor -> mapa.put(provedor, forma)),
                        Map::putAll);
        PreferenciaAvatarProjeto preferencia = projeto
                .map(item -> avatarSocialProjetoJdbc.buscarPreferencia(subjectRemoto, item.clienteEcossistemaId()))
                .orElseGet(PreferenciaAvatarProjeto::vazia);
        List<VinculoSocialResultado> provedores = Arrays.stream(ProvedorVinculoSocial.values())
                .map(provedor -> {
                    FormaAcesso forma = formasPorProvedor.get(provedor);
                    DiagnosticoAvatarSocial diagnosticoAvatar = diagnosticarAvatarSocial(provedor, forma);
                    return new VinculoSocialResultado(
                            provedor.getAliasApi(),
                            true,
                            forma != null,
                            forma == null ? null : forma.getVerificadoEm(),
                            forma == null ? null : mascararIdentificador(forma.getIdentificador()),
                            forma == null ? null : forma.getNomeExibicaoExterno(),
                            forma == null ? null : forma.getUrlAvatarExterno(),
                            forma == null ? null : forma.getAvatarExternoAtualizadoEm(),
                            provedor.getAliasFormaAcesso().equalsIgnoreCase(
                                    Objects.requireNonNullElse(preferencia.provedorSocial(), "")),
                            diagnosticoAvatar.status(),
                            diagnosticoAvatar.mensagem());
                })
                .toList();
        return new VinculosSociaisResultado(provedores, preferencia.origem(), preferencia.url());
    }

    private DiagnosticoAvatarSocial diagnosticarAvatarSocial(final ProvedorVinculoSocial provedor,
                                                             final FormaAcesso forma) {
        if (forma == null) {
            return DiagnosticoAvatarSocial.vazio();
        }
        if (!provedor.suportaAvatarPerfil()) {
            return new DiagnosticoAvatarSocial(
                    "PROVEDOR_SEM_SUPORTE_DE_FOTO",
                    "Esta conta esta vinculada, mas este provedor nao disponibiliza foto para uso no perfil neste aplicativo.");
        }
        if (forma.getUrlAvatarExterno() != null && !forma.getUrlAvatarExterno().isBlank()) {
            return new DiagnosticoAvatarSocial("FOTO_DISPONIVEL", null);
        }
        if (forma.getAvatarExternoAtualizadoEm() != null) {
            return new DiagnosticoAvatarSocial(
                    "FOTO_REMOVIDA_APOS_SINCRONIZACAO",
                    "A foto desta rede social nao esta mais disponivel. Por isso ela deixou de poder ser usada como foto de perfil.");
        }
        return new DiagnosticoAvatarSocial(
                "FOTO_NAO_DISPONIVEL",
                "Esta conta esta vinculada, mas nao ha foto disponivel para usar no perfil neste momento.");
    }

    private ProvedorVinculoSocial validarProvedor(final String aliasProvedor) {
        return resolverProvedor(aliasProvedor)
                .orElseThrow(() -> VinculoSocialException.solicitacaoInvalida(
                        "Provedor social não suportado: " + aliasProvedor));
    }

    private Optional<ProvedorVinculoSocial> resolverProvedor(final String aliasProvedor) {
        if (aliasProvedor == null || aliasProvedor.isBlank()) {
            return Optional.empty();
        }
        return ProvedorVinculoSocial.fromAlias(aliasProvedor.trim().toLowerCase(Locale.ROOT));
    }

    private boolean contemIdentidadeFederada(final List<IdentidadeFederadaKeycloak> identidadesFederadas,
                                             final IdentidadeFederadaKeycloak identidadeFederada) {
        return identidadesFederadas.stream()
                .anyMatch(identidade -> identidade.provedor() == identidadeFederada.provedor()
                        && Objects.equals(identidade.identificadorCanonico(), identidadeFederada.identificadorCanonico()));
    }

    private String mascararIdentificador(final String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return null;
        }
        String valor = identificador.trim();
        int indiceArroba = valor.indexOf('@');
        if (indiceArroba > 0) {
            String inicio = valor.substring(0, 1);
            return inicio + "***" + valor.substring(indiceArroba);
        }
        if (valor.length() == 1) {
            return "*";
        }
        if (valor.length() == 2) {
            return valor.substring(0, 1) + "*";
        }
        return valor.substring(0, 1) + "***" + valor.substring(valor.length() - 1);
    }

    private Optional<ProjetoFluxoPublicoResolvido> resolverProjetoOpcional(final String aplicacaoId) {
        if (aplicacaoId == null || aplicacaoId.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(resolvedorProjetoFluxoPublico.resolverAtivo(aplicacaoId));
    }

    private VinculosSociaisResultado sincronizarEListar(final IdentidadeAutenticada identidade,
                                                  final Pessoa pessoa,
                                                  final String aplicacaoId) {
        OffsetDateTime instanteSincronizacao = OffsetDateTime.now();
        List<IdentidadeFederadaKeycloak> identidadesFederadas =
                clienteAdministracaoVinculosSociaisKeycloak.listarIdentidadesFederadas(identidade.sub());
        reconciliarFormasAcessoSociais(pessoa, identidadesFederadas, instanteSincronizacao);
        sincronizarAvataresMultiapp(identidade, pessoa, instanteSincronizacao, identidadesFederadas, aplicacaoId);
        return montarResposta(
                formaAcessoRepositorio.findByPessoa(pessoa),
                resolverProjetoOpcional(aplicacaoId),
                identidade.sub());
    }

    private void sincronizarAvataresMultiapp(final IdentidadeAutenticada identidade,
                                             final Pessoa pessoa,
                                             final OffsetDateTime instanteSincronizacao,
                                             final List<IdentidadeFederadaKeycloak> identidadesFederadas,
                                             final String aplicacaoId) {
        Optional<ProjetoFluxoPublicoResolvido> projeto = resolverProjetoOpcional(aplicacaoId);
        if (projeto.isEmpty()) {
            return;
        }
        avatarSocialProjetoJdbc.sincronizar(
                identidade.sub(),
                pessoa.getEmail(),
                projeto.orElseThrow().clienteEcossistemaId(),
                instanteSincronizacao,
                instanteSincronizacao,
                identidadesFederadas);
    }

    private List<IdentidadeFederadaKeycloak> enriquecerIdentidadesFederadas(
            final List<IdentidadeFederadaKeycloak> identidadesFederadas,
            final ProvedorVinculoSocial provedor,
            final String nomeExibicaoExterno,
            final String urlAvatarExterno) {
        return identidadesFederadas.stream()
                .map(identidade -> identidade.provedor() != provedor
                        ? identidade
                        : new IdentidadeFederadaKeycloak(
                                identidade.provedor(),
                                identidade.identificadorExterno(),
                                identidade.nomeUsuarioExterno(),
                                normalizarTexto(identidade.nomeExibicaoExterno(), nomeExibicaoExterno),
                                normalizarTexto(identidade.urlAvatarExterno(), urlAvatarExterno)))
                .toList();
    }

    private String normalizarTexto(final String... valores) {
        for (String valor : valores) {
            if (valor != null && !valor.isBlank()) {
                return valor.trim();
            }
        }
        return null;
    }

    private record DiagnosticoAvatarSocial(String status, String mensagem) {
        private static DiagnosticoAvatarSocial vazio() {
            return new DiagnosticoAvatarSocial(null, null);
        }
    }
}
