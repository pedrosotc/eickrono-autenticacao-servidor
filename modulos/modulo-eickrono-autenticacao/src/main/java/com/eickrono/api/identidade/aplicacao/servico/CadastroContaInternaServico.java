package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;

import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroAvatarConfirmadoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroVinculoSocialConfirmadoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.DisponibilidadeUsuarioSistemaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException;
import com.eickrono.api.identidade.aplicacao.excecao.CadastroContaInternaException.Tipo;
import com.eickrono.api.identidade.aplicacao.excecao.FalhaProvisionamentoPerfilSistemaException;
import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.modelo.AvatarCadastroConfirmado;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroInternoRealizado;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoEmailCadastroInternoRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoEmailCadastroPublicoRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.PessoaCanonicaConfirmada;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.ProvisionamentoPerfilSistemaRealizado;
import com.eickrono.api.identidade.aplicacao.modelo.StatusCadastroPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.CanalValidacaoTelefoneCadastro;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import com.eickrono.api.identidade.dominio.modelo.TipoPessoaCadastro;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroContaRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
public class CadastroContaInternaServico {

    private static final int BASE_DECIMAL = 10;
    private static final int HORAS_RETENCAO_CADASTRO_PENDENTE = 48;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String SISTEMA_PUBLICO_PADRAO = "eickrono-thimisu-app";
    private static final String STATUS_PENDENTE_LIBERACAO_PRODUTO = "PENDENTE_LIBERACAO_PRODUTO";
    private static final String PROXIMO_PASSO_LOGIN = "LOGIN";
    private static final String PROXIMO_PASSO_VALIDAR_CONTATOS = "VALIDAR_CONTATOS";

    private final CadastroContaRepositorioPortaSaida cadastroContaRepositorio;
    private final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema;
    private final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak;
    private final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico;
    private final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico;
    private final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService;
    private final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail;
    private final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail;
    private final ConfiguracaoDispositivo dispositivoProperties;
    private final Clock clock;
    private final HmacSha256PortaSaida hmacSha256;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;
    private final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService;
    private final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico;
    private final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida;
    private final CadastroAvatarConfirmadoPortaSaida cadastroAvatarConfirmadoPortaSaida;
    private final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc;
    private final LogAplicacaoPortaSaida logAplicacao;
    private ProvisionamentoIdentidadeService provisionamentoIdentidadeServiceCompat;
    private final HexFormat hexFormat = HexFormat.of();

    public CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                       final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                       final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                       final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                       final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                       final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                       final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                       final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                       final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                       final ConfiguracaoDispositivo dispositivoProperties,
                                       final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                       final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                                       final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
                                       final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                       final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida,
                                       final CadastroAvatarConfirmadoPortaSaida cadastroAvatarConfirmadoPortaSaida,
                                       final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
                                       final LogAplicacaoPortaSaida logAplicacao) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                sincronizacaoModeloMultiappService,
                registradorPendenciaIntegracaoProdutoService,
                resolvedorProjetoFluxoPublico,
                cadastroVinculoSocialConfirmadoPortaSaida,
                cadastroAvatarConfirmadoPortaSaida,
                avatarSocialProjetoJdbc,
                true,
                logAplicacao
        );
    }

    public CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                       final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                       final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                       final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                       final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                       final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                       final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                       final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                       final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                       final ConfiguracaoDispositivo dispositivoProperties,
                                       final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                       final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
                                       final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                null,
                registradorPendenciaIntegracaoProdutoService,
                resolvedorProjetoFluxoPublico,
                null,
                null,
                null,
                true
        );
    }

    public CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                       final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                       final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                       final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                       final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                       final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                       final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                       final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                       final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                       final ConfiguracaoDispositivo dispositivoProperties,
                                       final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                null,
                null,
                null,
                null,
                null,
                null,
                true
        );
    }

    public CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                       final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                       final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                       final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                       final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                       final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                       final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                       final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                       final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                       final ConfiguracaoDispositivo dispositivoProperties,
                                       final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                       final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                null,
                registradorPendenciaIntegracaoProdutoService,
                null,
                null,
                null,
                null,
                true
        );
    }

    public CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                       final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                       final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                       final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                       final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                       final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                       final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                       final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                       final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                       final ConfiguracaoDispositivo dispositivoProperties,
                                       final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                       final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
                                       final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                       final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida,
                                       final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                null,
                registradorPendenciaIntegracaoProdutoService,
                resolvedorProjetoFluxoPublico,
                cadastroVinculoSocialConfirmadoPortaSaida,
                null,
                avatarSocialProjetoJdbc,
                true
        );
    }

    public CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                       final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                       final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                       final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                       final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                       final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                       final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
                                       final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                       final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                       final ConfiguracaoDispositivo dispositivoProperties,
                                       final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                       final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
                                       final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                       final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida,
                                       final CadastroAvatarConfirmadoPortaSaida cadastroAvatarConfirmadoPortaSaida,
                                       final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                null,
                registradorPendenciaIntegracaoProdutoService,
                resolvedorProjetoFluxoPublico,
                cadastroVinculoSocialConfirmadoPortaSaida,
                cadastroAvatarConfirmadoPortaSaida,
                avatarSocialProjetoJdbc,
                true
        );
    }

    private CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                        final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                        final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                        final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                        final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                        final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                        final ProvisionamentoIdentidadeService provisionamentoIdentidadeServiceCompat,
                                        final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                        final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                        final ConfiguracaoDispositivo dispositivoProperties,
                                        final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                        final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                                        final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
                                        final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                        final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida,
                                        final CadastroAvatarConfirmadoPortaSaida cadastroAvatarConfirmadoPortaSaida,
                                        final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
                                        final boolean exigirProvisionadorPerfil) {
        this(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeServiceCompat,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                sincronizacaoModeloMultiappService,
                registradorPendenciaIntegracaoProdutoService,
                resolvedorProjetoFluxoPublico,
                cadastroVinculoSocialConfirmadoPortaSaida,
                cadastroAvatarConfirmadoPortaSaida,
                avatarSocialProjetoJdbc,
                exigirProvisionadorPerfil,
                (origem, nivel, mensagem, argumentos) -> { }
        );
    }

    private CadastroContaInternaServico(final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
                                        final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
                                        final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
                                        final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
                                        final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
                                        final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
                                        final ProvisionamentoIdentidadeService provisionamentoIdentidadeServiceCompat,
                                        final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
                                        final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
                                        final ConfiguracaoDispositivo dispositivoProperties,
                                        final Clock clock,
                                       final HmacSha256PortaSaida hmacSha256,
                                        final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                                        final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
                                        final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                        final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida,
                                        final CadastroAvatarConfirmadoPortaSaida cadastroAvatarConfirmadoPortaSaida,
                                        final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
                                        final boolean exigirProvisionadorPerfil,
                                        final LogAplicacaoPortaSaida logAplicacao) {
        this.cadastroContaRepositorio = Objects.requireNonNull(cadastroContaRepositorio, "cadastroContaRepositorio é obrigatório");
        this.clienteContextoPessoaPerfilSistema = Objects.requireNonNull(
                clienteContextoPessoaPerfilSistema, "clienteContextoPessoaPerfilSistema é obrigatório");
        this.clienteAdministracaoCadastroKeycloak = Objects.requireNonNull(
                clienteAdministracaoCadastroKeycloak, "clienteAdministracaoCadastroKeycloak é obrigatório");
        if (exigirProvisionadorPerfil) {
            this.provisionadorPerfilSistemaServico = Objects.requireNonNull(
                    provisionadorPerfilSistemaServico, "provisionadorPerfilSistemaServico é obrigatório");
            this.confirmadorPessoaCadastroServico = Objects.requireNonNull(
                    confirmadorPessoaCadastroServico, "confirmadorPessoaCadastroServico é obrigatório");
        } else {
            this.provisionadorPerfilSistemaServico = provisionadorPerfilSistemaServico;
            this.confirmadorPessoaCadastroServico = confirmadorPessoaCadastroServico;
        }
        this.disponibilidadeUsuarioSistemaService = disponibilidadeUsuarioSistemaService;
        this.canalEnvioCodigoCadastroEmail = Objects.requireNonNull(
                canalEnvioCodigoCadastroEmail, "canalEnvioCodigoCadastroEmail é obrigatório");
        this.canalNotificacaoTentativaCadastroEmail = Objects.requireNonNull(
                canalNotificacaoTentativaCadastroEmail, "canalNotificacaoTentativaCadastroEmail é obrigatório");
        this.dispositivoProperties = Objects.requireNonNull(dispositivoProperties, "dispositivoProperties é obrigatório");
        this.clock = Objects.requireNonNull(clock, "clock é obrigatório");
        this.hmacSha256 = Objects.requireNonNull(hmacSha256, "hmacSha256 é obrigatório");
        this.sincronizacaoModeloMultiappService = sincronizacaoModeloMultiappService;
        this.registradorPendenciaIntegracaoProdutoService = registradorPendenciaIntegracaoProdutoService;
        this.resolvedorProjetoFluxoPublico = resolvedorProjetoFluxoPublico;
        this.cadastroVinculoSocialConfirmadoPortaSaida = cadastroVinculoSocialConfirmadoPortaSaida;
        this.cadastroAvatarConfirmadoPortaSaida = cadastroAvatarConfirmadoPortaSaida;
        this.avatarSocialProjetoJdbc = avatarSocialProjetoJdbc;
        this.provisionamentoIdentidadeServiceCompat = provisionamentoIdentidadeServiceCompat;
        this.logAplicacao = Objects.requireNonNull(logAplicacao, "logAplicacao é obrigatório");
    }

    public CadastroInternoRealizado cadastrar(final String nomeCompleto,
                                              final String emailPrincipal,
                                              final String telefonePrincipal,
                                              final CanalValidacaoTelefoneCadastro tipoValidacaoTelefone,
                                              final String senhaPura,
                                              final String sistemaSolicitante,
                                              final String ipSolicitante,
                                              final String userAgentSolicitante) {
        return cadastrarCompleto(
                TipoPessoaCadastro.FISICA,
                nomeCompleto,
                null,
                "",
                null,
                null,
                null,
                emailPrincipal,
                telefonePrincipal,
                tipoValidacaoTelefone,
                senhaPura,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                List.of(),
                List.of()
        );
    }

    public CadastroInternoRealizado cadastrarPublico(final TipoPessoaCadastro tipoPessoa,
                                                     final String nomeCompleto,
                                                     final String nomeFantasia,
                                                     final String usuario,
                                                     final SexoPessoaCadastro sexo,
                                                     final String paisNascimento,
                                                     final LocalDate dataNascimento,
                                                     final String emailPrincipal,
                                                     final String telefonePrincipal,
                                                     final CanalValidacaoTelefoneCadastro tipoValidacaoTelefone,
                                                     final String senhaPura,
                                                     final String sistemaSolicitante,
                                                     final String ipSolicitante,
                                                     final String userAgentSolicitante) {
        return cadastrarPublico(
                tipoPessoa,
                nomeCompleto,
                nomeFantasia,
                usuario,
                sexo,
                paisNascimento,
                dataNascimento,
                emailPrincipal,
                telefonePrincipal,
                tipoValidacaoTelefone,
                senhaPura,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                List.of()
        );
    }

    public CadastroInternoRealizado cadastrarPublico(final TipoPessoaCadastro tipoPessoa,
                                                     final String nomeCompleto,
                                                     final String nomeFantasia,
                                                     final String usuario,
                                                     final SexoPessoaCadastro sexo,
                                                     final String paisNascimento,
                                                     final LocalDate dataNascimento,
                                                     final String emailPrincipal,
                                                     final String telefonePrincipal,
                                                     final CanalValidacaoTelefoneCadastro tipoValidacaoTelefone,
                                                     final String senhaPura,
                                                     final String sistemaSolicitante,
                                                     final String ipSolicitante,
                                                     final String userAgentSolicitante,
                                                     final List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados) {
        return cadastrarPublico(
                tipoPessoa,
                nomeCompleto,
                nomeFantasia,
                usuario,
                sexo,
                paisNascimento,
                dataNascimento,
                emailPrincipal,
                telefonePrincipal,
                tipoValidacaoTelefone,
                senhaPura,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                vinculosSociaisConfirmados,
                List.of()
        );
    }

    public CadastroInternoRealizado cadastrarPublico(final TipoPessoaCadastro tipoPessoa,
                                                     final String nomeCompleto,
                                                     final String nomeFantasia,
                                                     final String usuario,
                                                     final SexoPessoaCadastro sexo,
                                                     final String paisNascimento,
                                                     final LocalDate dataNascimento,
                                                     final String emailPrincipal,
                                                     final String telefonePrincipal,
                                                     final CanalValidacaoTelefoneCadastro tipoValidacaoTelefone,
                                                     final String senhaPura,
                                                     final String sistemaSolicitante,
                                                     final String ipSolicitante,
                                                     final String userAgentSolicitante,
                                                     final List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados,
                                                     final List<AvatarCadastroConfirmado> avataresConfirmados) {
        return cadastrarCompleto(
                Objects.requireNonNull(tipoPessoa, "tipoPessoa é obrigatório"),
                nomeCompleto,
                nomeFantasia,
                usuario,
                sexo,
                paisNascimento,
                dataNascimento,
                emailPrincipal,
                telefonePrincipal,
                tipoValidacaoTelefone,
                senhaPura,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                vinculosSociaisConfirmados,
                avataresConfirmados
        );
    }

    public ConfirmacaoEmailCadastroInternoRealizada confirmarEmail(final UUID cadastroId, final String codigo) {
        ConfirmacaoEmailCadastroPublicoRealizada confirmacao = confirmarEmailDetalhado(cadastroId, codigo);
        return new ConfirmacaoEmailCadastroInternoRealizada(
                confirmacao.cadastroId(),
                confirmacao.subjectRemoto(),
                confirmacao.emailPrincipal(),
                confirmacao.emailConfirmado(),
                confirmacao.podeAutenticar()
        );
    }

    public ConfirmacaoEmailCadastroPublicoRealizada confirmarEmailPublico(final UUID cadastroId, final String codigo) {
        return confirmarEmailDetalhado(cadastroId, codigo);
    }

    public boolean usuarioDisponivelPublico(final String usuario) {
        return identificadorPublicoSistemaDisponivelPublico(usuario, SISTEMA_PUBLICO_PADRAO);
    }

    public boolean usuarioDisponivelPublico(final String usuario, final String sistemaSolicitante) {
        return identificadorPublicoSistemaDisponivelPublico(usuario, sistemaSolicitante);
    }

    public boolean identificadorPublicoSistemaDisponivelPublico(final String identificadorPublicoSistema) {
        return identificadorPublicoSistemaDisponivelPublico(
                identificadorPublicoSistema,
                SISTEMA_PUBLICO_PADRAO
        );
    }

    public boolean identificadorPublicoSistemaDisponivelPublico(final String identificadorPublicoSistema,
                                                                final String sistemaSolicitante) {
        return identificadorPublicoSistemaDisponivel(identificadorPublicoSistema, sistemaSolicitante);
    }

    public boolean identificadorPublicoSistemaDisponivel(final String identificadorPublicoSistema,
                                                         final String sistemaSolicitante) {
        String usuarioNormalizado = normalizarUsuarioOpcional(identificadorPublicoSistema);
        String sistemaNormalizado = normalizarOpcional(sistemaSolicitante);
        if (usuarioNormalizado == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "usuario é obrigatório.");
        }
        if (sistemaNormalizado == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "sistemaSolicitante é obrigatório.");
        }
        return usuarioDisponivelNormalizado(usuarioNormalizado, sistemaNormalizado);
    }

    public boolean usuarioDisponivel(final String usuario, final String sistemaSolicitante) {
        return identificadorPublicoSistemaDisponivel(usuario, sistemaSolicitante);
    }

    public boolean possuiCadastroPendenteEmailPublico(final String emailPrincipal) {
        String emailNormalizado = obrigatorio(emailPrincipal, "emailPrincipal").toLowerCase(Locale.ROOT);
        return cadastroContaRepositorio.buscarPorEmailPrincipal(emailNormalizado)
                .map(this::cadastroPendenteEmail)
                .orElse(false);
    }

    public Optional<UUID> buscarCadastroPendenteEmailPublico(final String emailPrincipal) {
        String emailNormalizado = obrigatorio(emailPrincipal, "emailPrincipal").toLowerCase(Locale.ROOT);
        return cadastroContaRepositorio.buscarPorEmailPrincipal(emailNormalizado)
                .filter(this::cadastroPendenteEmail)
                .map(CadastroConta::getCadastroId);
    }

    public Optional<ContextoPessoaPerfilSistema> buscarContextoCentralPorEmailPublico(final String emailPrincipal) {
        String emailNormalizado = obrigatorio(emailPrincipal, "emailPrincipal").toLowerCase(Locale.ROOT);
        Optional<ContextoPessoaPerfilSistema> contextoLocal = cadastroContaRepositorio.buscarPorEmailPrincipal(emailNormalizado)
                .filter(CadastroConta::emailJaConfirmado)
                .filter(cadastro -> cadastro.getPessoaIdPerfil() != null)
                .filter(this::cadastroPossuiUsuarioMaterializado)
                .map(this::mapearContextoCentralFallback);
        return contextoLocal.isPresent()
                ? contextoLocal
                : buscarContextoProdutoPorEmailTolerante(emailNormalizado);
    }

    public Optional<ContextoPessoaPerfilSistema> buscarContextoCentralPorSubPublico(final String subPessoa) {
        String subNormalizado = obrigatorio(subPessoa, "subPessoa");
        Optional<ContextoPessoaPerfilSistema> contextoLocal = cadastroContaRepositorio.buscarPorSubjectRemoto(subNormalizado)
                .filter(CadastroConta::emailJaConfirmado)
                .filter(cadastro -> cadastro.getPessoaIdPerfil() != null)
                .filter(this::cadastroPossuiUsuarioMaterializado)
                .map(this::mapearContextoCentralFallback);
        return contextoLocal.isPresent()
                ? contextoLocal
                : buscarContextoProdutoPorSubTolerante(subNormalizado);
    }

    public StatusCadastroPublicoResolvido consultarStatusCadastroPublico(final UUID cadastroId) {
        if (cadastroId == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "CadastroId é obrigatório.");
        }
        CadastroConta cadastroConta = cadastroContaRepositorio.buscarPorCadastroId(cadastroId)
                .orElseThrow(() -> falha(Tipo.CADASTRO_NAO_ENCONTRADO, "Cadastro não encontrado."));
        boolean emailConfirmado = cadastroConta.emailJaConfirmado();
        return new StatusCadastroPublicoResolvido(
                cadastroConta.getCadastroId(),
                cadastroConta.getEmailPrincipal(),
                Objects.requireNonNullElse(cadastroConta.getTelefonePrincipal(), ""),
                emailConfirmado,
                false,
                false,
                emailConfirmado,
                emailConfirmado ? PROXIMO_PASSO_LOGIN : PROXIMO_PASSO_VALIDAR_CONTATOS
        );
    }

    public void reenviarCodigoEmail(final UUID cadastroId) {
        if (cadastroId == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "CadastroId é obrigatório.");
        }
        CadastroConta cadastroConta = cadastroContaRepositorio.buscarPorCadastroId(cadastroId)
                .orElseThrow(() -> falha(Tipo.CADASTRO_NAO_ENCONTRADO, "Cadastro não encontrado."));
        if (cadastroConta.emailJaConfirmado()) {
            return;
        }
        if (cadastroConta.ultrapassouReenviosEmail(dispositivoProperties.getCodigo().getReenviosMaximos())) {
            throw falha(Tipo.LIMITE_ATINGIDO, "O limite de reenvios foi atingido.");
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        String codigoClaro = gerarCodigoNumerico();
        cadastroConta.atualizarCodigoEmail(
                hashCodigoEmail(codigoClaro, cadastroConta.getEmailPrincipal(), cadastroConta.getSubjectRemoto()),
                agora,
                agora.plusHours(dispositivoProperties.getCodigo().getExpiracaoHoras()),
                agora
        );
        cadastroContaRepositorio.atualizar(cadastroConta);
        sincronizarCadastroSeConfigurado(cadastroConta);
        canalEnvioCodigoCadastroEmail.enviar(cadastroConta, codigoClaro);
    }

    public void cancelarCadastroPendentePublico(final UUID cadastroId) {
        if (cadastroId == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "CadastroId é obrigatório.");
        }
        cadastroContaRepositorio.buscarPorCadastroId(cadastroId)
                .filter(this::cadastroPendenteEmail)
                .ifPresent(this::removerCadastroPendente);
    }

    public int expurgarCadastrosPendentesExpirados() {
        OffsetDateTime limite = OffsetDateTime.now(clock).minusHours(HORAS_RETENCAO_CADASTRO_PENDENTE);
        List<CadastroConta> expirados = cadastroContaRepositorio.listarPorStatusECriadoAntes(
                StatusCadastroConta.PENDENTE_EMAIL,
                limite
        );
        int removidos = 0;
        for (CadastroConta cadastroConta : expirados) {
            try {
                removerCadastroPendente(cadastroConta);
                removidos += 1;
            } catch (RuntimeException ex) {
                registrarLog(NivelLogAplicacao.AVISO,
                        "Falha ao expurgar cadastro pendente expirado. tipoErro={}",
                        ex.getClass().getSimpleName()
                );
            }
        }
        return removidos;
    }

    private CadastroInternoRealizado cadastrarCompleto(final TipoPessoaCadastro tipoPessoa,
                                                       final String nomeCompleto,
                                                       final String nomeFantasia,
                                                       final String usuario,
                                                       final SexoPessoaCadastro sexo,
                                                       final String paisNascimento,
                                                       final LocalDate dataNascimento,
                                                       final String emailPrincipal,
                                                       final String telefonePrincipal,
                                                       final CanalValidacaoTelefoneCadastro tipoValidacaoTelefone,
                                                       final String senhaPura,
                                                       final String sistemaSolicitante,
                                                       final String ipSolicitante,
                                                       final String userAgentSolicitante,
                                                       final List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados,
                                                       final List<AvatarCadastroConfirmado> avataresConfirmados) {
        String nomeNormalizado = obrigatorio(nomeCompleto, "nomeCompleto");
        String emailNormalizado = obrigatorio(emailPrincipal, "emailPrincipal").toLowerCase(Locale.ROOT);
        String telefoneNormalizado = normalizarOpcional(telefonePrincipal);
        CanalValidacaoTelefoneCadastro tipoValidacaoTelefoneNormalizado =
                telefoneNormalizado == null
                        ? null
                        : Objects.requireNonNullElse(tipoValidacaoTelefone, CanalValidacaoTelefoneCadastro.SMS);
        String senha = RecuperacaoSenhaService.exigirSenhaObrigatoria(senhaPura, "senhaPura");
        RecuperacaoSenhaService.validarPoliticaSenha(senha);
        String sistemaNormalizado = obrigatorio(sistemaSolicitante, "sistemaSolicitante");
        String usuarioNormalizado = normalizarUsuarioOpcional(usuario);
        String nomeFantasiaNormalizado = normalizarOpcional(nomeFantasia);
        String paisNascimentoNormalizado = normalizarOpcional(paisNascimento);
        List<VinculoSocialConfirmadoCadastro> vinculosSociaisNormalizados =
                validarVinculosSociaisConfirmados(vinculosSociaisConfirmados);
        List<AvatarCadastroConfirmado> avataresNormalizados =
                validarAvataresConfirmados(avataresConfirmados);
        validarPreferenciaAvatarUnica(vinculosSociaisNormalizados, avataresNormalizados);
        validarDuplicidadeUsuario(usuarioNormalizado, sistemaNormalizado);
        validarDuplicidadeEmail(emailNormalizado);

        CadastroKeycloakProvisionado cadastroKeycloak = clienteAdministracaoCadastroKeycloak.criarUsuarioPendente(
                nomeNormalizado,
                emailNormalizado,
                senha
        );

        try {
            OffsetDateTime agora = OffsetDateTime.now(clock);
            String codigoClaro = gerarCodigoNumerico();
            CadastroConta cadastroConta = cadastroContaRepositorio.registrar(new CadastroConta(
                    UUID.randomUUID(),
                    cadastroKeycloak.subjectRemoto(),
                    Objects.requireNonNull(tipoPessoa, "tipoPessoa é obrigatório"),
                    nomeNormalizado,
                    nomeFantasiaNormalizado,
                    Objects.requireNonNullElse(usuarioNormalizado, ""),
                    sexo,
                    paisNascimentoNormalizado,
                    dataNascimento,
                    emailNormalizado,
                    telefoneNormalizado,
                    tipoValidacaoTelefoneNormalizado,
                    hashCodigoEmail(codigoClaro, emailNormalizado, cadastroKeycloak.subjectRemoto()),
                    agora,
                    agora.plusHours(dispositivoProperties.getCodigo().getExpiracaoHoras()),
                    sistemaNormalizado,
                    ipSolicitante,
                    userAgentSolicitante,
                    agora,
                    agora
            ));
            registrarLog(NivelLogAplicacao.INFO,
                    "qa_cadastro_pendente_criado emailConfirmado={} usuarioPresente={} vinculosSociaisConfirmados={} avataresConfirmados={}",
                    cadastroConta.emailJaConfirmado(),
                    normalizarUsuarioOpcional(cadastroConta.getUsuario()) != null,
                    vinculosSociaisNormalizados.size(),
                    avataresNormalizados.size()
            );

            if (provisionamentoIdentidadeServiceCompat != null) {
                provisionamentoIdentidadeServiceCompat.provisionarCadastroPendente(
                        cadastroKeycloak.subjectRemoto(),
                        emailNormalizado,
                        nomeNormalizado,
                        agora
                );
            }

            sincronizarCadastroSeConfigurado(cadastroConta);
            registrarVinculosSociaisConfirmadosDoCadastro(cadastroConta, vinculosSociaisNormalizados);
            registrarAvataresConfirmadosDoCadastro(cadastroConta, avataresNormalizados);
            registrarLog(NivelLogAplicacao.INFO,
                    "qa_cadastro_confirmados_registrados vinculosSociaisConfirmados={} avataresConfirmados={} avatarPreferidoTotal={}",
                    vinculosSociaisNormalizados.size(),
                    avataresNormalizados.size(),
                    vinculosSociaisNormalizados.stream().filter(VinculoSocialConfirmadoCadastro::avatarPreferido).count()
                            + avataresNormalizados.stream().filter(AvatarCadastroConfirmado::preferido).count()
            );
            canalEnvioCodigoCadastroEmail.enviar(cadastroConta, codigoClaro);

            return new CadastroInternoRealizado(
                    cadastroConta.getCadastroId(),
                    cadastroKeycloak.subjectRemoto(),
                    emailNormalizado,
                    true
            );
        } catch (RuntimeException ex) {
            compensarUsuarioPendenteKeycloak(cadastroKeycloak, emailNormalizado, sistemaNormalizado, ex);
            if (ex instanceof CadastroContaInternaException falhaCadastro) {
                throw falhaCadastro;
            }
            if (ex instanceof FluxoPublicoException falhaFluxoPublico) {
                throw falhaFluxoPublico;
            }
            if (ex instanceof FalhaProvisionamentoPerfilSistemaException falhaProvisionamento) {
                throw falhaProvisionamento;
            }
            throw new CadastroContaInternaException(
                    Tipo.FALHA_INTERNA,
                    "Não foi possível concluir o cadastro.",
                    ex
            );
        }
    }

    private ConfirmacaoEmailCadastroPublicoRealizada confirmarEmailDetalhado(final UUID cadastroId, final String codigo) {
        if (cadastroId == null) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, "CadastroId é obrigatório.");
        }
        String codigoNormalizado = obrigatorio(codigo, "codigo");
        CadastroConta cadastroConta = cadastroContaRepositorio.buscarPorCadastroId(cadastroId)
                .orElseThrow(() -> falha(Tipo.CADASTRO_NAO_ENCONTRADO, "Cadastro não encontrado."));

        if (cadastroConta.emailJaConfirmado()) {
            return montarRespostaConfirmacao(cadastroConta, cadastroConta.getStatus().name());
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (cadastroConta.codigoEmailExpirado(agora)) {
            throw falha(Tipo.CODIGO_EXPIRADO, "O código de confirmação do cadastro expirou.");
        }
        if (cadastroConta.getTentativasConfirmacaoEmail() >= dispositivoProperties.getCodigo().getTentativasMaximas()) {
            throw falha(
                    Tipo.LIMITE_ATINGIDO,
                    "O limite de tentativas de confirmação foi atingido."
            );
        }

        cadastroConta.registrarTentativaConfirmacao(agora);
        if (!Objects.equals(
                cadastroConta.getCodigoEmailHash(),
                hashCodigoEmail(codigoNormalizado, cadastroConta.getEmailPrincipal(), cadastroConta.getSubjectRemoto()))) {
            throw falha(Tipo.CODIGO_INVALIDO, "O código de confirmação informado é inválido.");
        }

        String statusPerfilSistema = "EMAIL_CONFIRMADO";
        if (ehFluxoCadastroPublico(cadastroConta)) {
            PessoaCanonicaConfirmada pessoa = confirmarPessoaCanonicaPublica(cadastroConta, agora);
            ResultadoProvisionamentoPerfilPublico provisionamento =
                    provisionarPerfilSistemaPublico(cadastroConta, pessoa.pessoaId());
            if (provisionamento.perfilSistemaId() != null && !provisionamento.perfilSistemaId().isBlank()) {
                cadastroConta.definirProvisionamentoPerfil(
                        pessoa.pessoaId(),
                        provisionamento.perfilSistemaId(),
                        agora
                );
            } else {
                cadastroConta.definirPessoaIdPerfil(pessoa.pessoaId(), agora);
            }
            statusPerfilSistema = provisionamento.statusPerfilSistema();
        } else {
            buscarContextoProdutoPorSubTolerante(cadastroConta.getSubjectRemoto())
                    .ifPresent(contexto -> {
                        cadastroConta.definirPessoaIdPerfil(contexto.pessoaId(), agora);
                        if (contexto.perfilSistemaId() != null && !contexto.perfilSistemaId().isBlank()) {
                            cadastroConta.definirProvisionamentoPerfil(
                                    contexto.pessoaId(),
                                    contexto.perfilSistemaId(),
                                    agora
                            );
                        }
                    });
            if (provisionamentoIdentidadeServiceCompat != null) {
                provisionamentoIdentidadeServiceCompat.confirmarEmailCadastro(
                        cadastroConta.getSubjectRemoto(),
                        cadastroConta.getEmailPrincipal(),
                        cadastroConta.getNomeCompleto(),
                        agora
                );
            }
            statusPerfilSistema = buscarContextoProdutoPorSubTolerante(cadastroConta.getSubjectRemoto())
                    .map(ContextoPessoaPerfilSistema::statusPerfilSistema)
                    .filter(valor -> valor != null && !valor.isBlank())
                    .orElse(statusPerfilSistema);
        }

        clienteAdministracaoCadastroKeycloak.confirmarEmailEAtivarUsuario(
                cadastroConta.getSubjectRemoto(),
                cadastroConta.getNomeCompleto(),
                cadastroConta.getDataNascimento()
        );
        registrarLog(NivelLogAplicacao.INFO,
                "qa_cadastro_email_consumo_confirmados_inicio subjectPresente={}",
                normalizarOpcional(cadastroConta.getSubjectRemoto()) != null
        );
        vincularIdentidadesSociaisConfirmadasDoCadastro(cadastroConta, agora);
        cadastroConta.marcarEmailConfirmado(agora);
        cadastroContaRepositorio.atualizar(cadastroConta);
        sincronizarCadastroSeConfigurado(cadastroConta);
        sincronizarAvataresConfirmadosDoCadastro(cadastroConta, agora);
        registrarLog(NivelLogAplicacao.INFO,
                "qa_cadastro_email_consumo_confirmados_fim statusPerfilSistema={}",
                statusPerfilSistema
        );

        return montarRespostaConfirmacao(cadastroConta, statusPerfilSistema);
    }

    private List<VinculoSocialConfirmadoCadastro> validarVinculosSociaisConfirmados(
            final List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados) {
        if (vinculosSociaisConfirmados == null || vinculosSociaisConfirmados.isEmpty()) {
            return List.of();
        }
        return vinculosSociaisConfirmados.stream()
                .filter(Objects::nonNull)
                .toList();
    }

    private List<AvatarCadastroConfirmado> validarAvataresConfirmados(
            final List<AvatarCadastroConfirmado> avataresConfirmados) {
        if (avataresConfirmados == null || avataresConfirmados.isEmpty()) {
            return List.of();
        }
        return avataresConfirmados.stream()
                .filter(Objects::nonNull)
                .toList();
    }

    private void validarPreferenciaAvatarUnica(
            final List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados,
            final List<AvatarCadastroConfirmado> avataresConfirmados) {
        long preferidosSociais = vinculosSociaisConfirmados.stream()
                .filter(VinculoSocialConfirmadoCadastro::avatarPreferido)
                .count();
        long preferidosAvatares = avataresConfirmados.stream()
                .filter(AvatarCadastroConfirmado::preferido)
                .count();
        if (preferidosSociais + preferidosAvatares > 1) {
            throw falha(
                    Tipo.SOLICITACAO_INVALIDA,
                    "Apenas uma opção de avatar confirmada pode ser preferida."
            );
        }
    }

    private void registrarVinculosSociaisConfirmadosDoCadastro(
            final CadastroConta cadastroConta,
            final List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados) {
        if (cadastroVinculoSocialConfirmadoPortaSaida == null
                || cadastroConta == null
                || vinculosSociaisConfirmados == null
                || vinculosSociaisConfirmados.isEmpty()) {
            return;
        }
        cadastroVinculoSocialConfirmadoPortaSaida.registrar(cadastroConta.getCadastroId(), vinculosSociaisConfirmados);
    }

    private void registrarAvataresConfirmadosDoCadastro(
            final CadastroConta cadastroConta,
            final List<AvatarCadastroConfirmado> avataresConfirmados) {
        if (cadastroAvatarConfirmadoPortaSaida == null
                || cadastroConta == null
                || avataresConfirmados == null
                || avataresConfirmados.isEmpty()) {
            return;
        }
        cadastroAvatarConfirmadoPortaSaida.registrar(cadastroConta.getCadastroId(), avataresConfirmados);
    }

    private void vincularIdentidadesSociaisConfirmadasDoCadastro(final CadastroConta cadastroConta,
                                                                 final OffsetDateTime agora) {
        if (cadastroVinculoSocialConfirmadoPortaSaida == null || cadastroConta == null) {
            return;
        }
        List<VinculoSocialConfirmadoCadastro> vinculos = cadastroVinculoSocialConfirmadoPortaSaida
                .listarAtivos(cadastroConta.getCadastroId());
        if (vinculos.isEmpty()) {
            return;
        }
        List<IdentidadeFederadaKeycloak> identidadesFederadas = vinculos.stream()
                .map(this::converterVinculoSocialConfirmado)
                .toList();
        try {
            for (IdentidadeFederadaKeycloak identidade : identidadesFederadas) {
                clienteAdministracaoCadastroKeycloak.vincularIdentidadeFederada(
                        cadastroConta.getSubjectRemoto(),
                        identidade
                );
            }
            sincronizarAvataresSociaisConfirmados(cadastroConta, agora, vinculos, identidadesFederadas);
            cadastroVinculoSocialConfirmadoPortaSaida.consumir(cadastroConta.getCadastroId());
        } catch (RuntimeException exception) {
            registrarLog(NivelLogAplicacao.ERRO,
                    "falha_vinculos_sociais_confirmados_pos_confirmacao tipoErro={}",
                    exception.getClass().getSimpleName()
            );
            throw FluxoPublicoException.conflito(
                    "vinculo_social_confirmado_nao_materializado",
                    "Não foi possível concluir o vínculo social confirmado do cadastro."
            );
        }
    }

    private void sincronizarAvataresConfirmadosDoCadastro(final CadastroConta cadastroConta,
                                                          final OffsetDateTime agora) {
        if (cadastroAvatarConfirmadoPortaSaida == null
                || resolvedorProjetoFluxoPublico == null
                || cadastroConta == null) {
            return;
        }
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico
                .resolverAtivo(cadastroConta.getSistemaSolicitante());
        if (projeto == null || projeto.clienteEcossistemaId() == null) {
            return;
        }
        cadastroAvatarConfirmadoPortaSaida.consumirParaUsuario(
                cadastroConta.getCadastroId(),
                cadastroConta.getSubjectRemoto(),
                projeto.clienteEcossistemaId(),
                agora
        );
    }

    private IdentidadeFederadaKeycloak converterVinculoSocialConfirmado(
            final VinculoSocialConfirmadoCadastro vinculo) {
        ProvedorVinculoSocial provedor = ProvedorVinculoSocial.fromAlias(vinculo.provedor())
                .orElseThrow(() -> falha(
                        Tipo.SOLICITACAO_INVALIDA,
                        "Provedor social confirmado desconhecido."
                ));
        return new IdentidadeFederadaKeycloak(
                provedor,
                vinculo.identificadorExterno(),
                vinculo.nomeUsuarioExterno(),
                vinculo.nomeCompleto(),
                vinculo.urlAvatarExterno()
        );
    }

    private void sincronizarAvataresSociaisConfirmados(
            final CadastroConta cadastroConta,
            final OffsetDateTime agora,
            final List<VinculoSocialConfirmadoCadastro> vinculos,
            final List<IdentidadeFederadaKeycloak> identidadesFederadas) {
        if (avatarSocialProjetoJdbc == null || resolvedorProjetoFluxoPublico == null) {
            return;
        }
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico
                .resolverAtivo(cadastroConta.getSistemaSolicitante());
        if (projeto == null || projeto.clienteEcossistemaId() == null) {
            return;
        }
        avatarSocialProjetoJdbc.sincronizar(
                cadastroConta.getSubjectRemoto(),
                cadastroConta.getEmailPrincipal(),
                projeto.clienteEcossistemaId(),
                cadastroConta.getCriadoEm(),
                agora,
                cadastroConta.getUsuario(),
                identidadesFederadas
        );
        vinculos.stream()
                .filter(VinculoSocialConfirmadoCadastro::avatarPreferido)
                .filter(vinculo -> normalizarOpcional(vinculo.urlAvatarExterno()) != null)
                .findFirst()
                .flatMap(vinculo -> ProvedorVinculoSocial.fromAlias(vinculo.provedor()))
                .ifPresent(provedor -> avatarSocialProjetoJdbc.definirAvatarSocial(
                        cadastroConta.getSubjectRemoto(),
                        projeto.clienteEcossistemaId(),
                        provedor,
                        agora
                ));
    }

    private PessoaCanonicaConfirmada confirmarPessoaCanonicaPublica(final CadastroConta cadastroConta,
                                                                    final OffsetDateTime agora) {
        ConfirmadorPessoaCadastroServico confirmador = Objects.requireNonNull(
                confirmadorPessoaCadastroServico,
                "confirmadorPessoaCadastroServico é obrigatório para o fluxo público"
        );
        PessoaCanonicaConfirmada pessoa = confirmador.confirmarEmailCadastro(
                cadastroConta.getSubjectRemoto(),
                cadastroConta.getEmailPrincipal(),
                cadastroConta.getNomeCompleto(),
                agora
        );
        cadastroConta.definirPessoaIdPerfil(pessoa.pessoaId(), agora);
        return pessoa;
    }

    private ResultadoProvisionamentoPerfilPublico provisionarPerfilSistemaPublico(final CadastroConta cadastroConta,
                                                                                  final Long pessoaIdCentral) {
        ProvisionadorPerfilSistemaServico provisionador = Objects.requireNonNull(
                provisionadorPerfilSistemaServico,
                "provisionadorPerfilSistemaServico é obrigatório para o fluxo público"
        );
        try {
            ProvisionamentoPerfilSistemaRealizado provisionamento =
                    provisionador.provisionarCadastroConfirmado(cadastroConta, pessoaIdCentral);
            return new ResultadoProvisionamentoPerfilPublico(
                    provisionamento.perfilSistemaId(),
                    provisionamento.statusPerfilSistema()
            );
        } catch (FalhaProvisionamentoPerfilSistemaException ex) {
            if (!falhaProvisionamentoProdutoToleravel(ex)) {
                throw ex;
            }
            registrarPendenciaProvisionamentoPerfilSistema(cadastroConta, pessoaIdCentral, ex);
            registrarLog(NivelLogAplicacao.AVISO,
                    "provisionamento_perfil_sistema_pendente status={}",
                    ex.codigoResposta()
            );
            return new ResultadoProvisionamentoPerfilPublico(
                    null,
                    STATUS_PENDENTE_LIBERACAO_PRODUTO
            );
        }
    }

    private ConfirmacaoEmailCadastroPublicoRealizada montarRespostaConfirmacao(final CadastroConta cadastroConta,
                                                                               final String statusPerfilSistemaPadrao) {
        ContextoPessoaPerfilSistema contexto = buscarContextoProdutoPorSubTolerante(cadastroConta.getSubjectRemoto())
                .orElse(null);
        String perfilSistemaId = cadastroConta.getPerfilSistemaId();
        if ((perfilSistemaId == null || perfilSistemaId.isBlank()) && contexto != null) {
            perfilSistemaId = contexto.perfilSistemaId();
        }
        String statusPerfilSistema = contexto == null
                || contexto.statusPerfilSistema() == null
                || contexto.statusPerfilSistema().isBlank()
                ? statusPerfilSistemaPadrao
                : contexto.statusPerfilSistema();
        return new ConfirmacaoEmailCadastroPublicoRealizada(
                cadastroConta.getCadastroId(),
                cadastroConta.getSubjectRemoto(),
                cadastroConta.getEmailPrincipal(),
                Objects.requireNonNullElse(perfilSistemaId, ""),
                statusPerfilSistema,
                true,
                true,
                PROXIMO_PASSO_LOGIN
        );
    }

    private boolean falhaProvisionamentoProdutoToleravel(final FalhaProvisionamentoPerfilSistemaException ex) {
        return ex.tipo() == FalhaProvisionamentoPerfilSistemaException.Tipo.TRANSITORIA;
    }

    private void registrarPendenciaProvisionamentoPerfilSistema(final CadastroConta cadastroConta,
                                                                final Long pessoaIdCentral,
                                                                final FalhaProvisionamentoPerfilSistemaException ex) {
        RegistradorPendenciaIntegracaoProdutoService registrador = Objects.requireNonNull(
                registradorPendenciaIntegracaoProdutoService,
                "registradorPendenciaIntegracaoProdutoService é obrigatório para tolerar falha de provisionamento"
        );
        registrador.registrarProvisionamentoPerfilSistema(
                cadastroConta,
                pessoaIdCentral,
                "PROVISIONAMENTO_PERFIL_SISTEMA_HTTP_" + ex.codigoResposta(),
                Objects.requireNonNullElse(
                        ex.getMessage(),
                        "Falha toleravel ao provisionar o perfil do sistema."
                )
        );
    }

    private ContextoPessoaPerfilSistema mapearContextoCentralFallback(final CadastroConta cadastroConta) {
        String statusPerfilSistema = cadastroConta.getPerfilSistemaId() == null || cadastroConta.getPerfilSistemaId().isBlank()
                ? STATUS_PENDENTE_LIBERACAO_PRODUTO
                : "LIBERADO";
        return new ContextoPessoaPerfilSistema(
                cadastroConta.getPessoaIdPerfil(),
                cadastroConta.getSubjectRemoto(),
                cadastroConta.getEmailPrincipal(),
                cadastroConta.getNomeCompleto(),
                cadastroConta.getUsuario(),
                cadastroConta.getPerfilSistemaId(),
                statusPerfilSistema
        );
    }

    private boolean cadastroPossuiUsuarioMaterializado(final CadastroConta cadastroConta) {
        String usuario = cadastroConta.getUsuario();
        return usuario != null && !usuario.isBlank();
    }

    private void validarDuplicidadeUsuario(final String usuarioNormalizado,
                                           final String sistemaSolicitanteNormalizado) {
        if (usuarioNormalizado == null || usuarioNormalizado.isBlank()) {
            return;
        }
        if (!usuarioDisponivelNormalizado(usuarioNormalizado, sistemaSolicitanteNormalizado)) {
            throw FluxoPublicoException.conflito("usuario_indisponivel", "Este usuário não está disponível.");
        }
    }

    private boolean usuarioDisponivelNormalizado(final String usuarioNormalizado,
                                                 final String sistemaSolicitanteNormalizado) {
        if (disponibilidadeUsuarioSistemaService == null) {
            return !cadastroContaRepositorio.buscarPorUsuarioIgnorandoCaixa(usuarioNormalizado).isPresent();
        }
        return disponibilidadeUsuarioSistemaService.identificadorPublicoSistemaDisponivel(
                usuarioNormalizado,
                sistemaSolicitanteNormalizado
        );
    }

    private void validarDuplicidadeEmail(final String emailNormalizado) {
        Optional<CadastroConta> cadastroExistente = cadastroContaRepositorio.buscarPorEmailPrincipal(emailNormalizado);
        if (cadastroExistente.isPresent()) {
            throw FluxoPublicoException.conflito(
                    "cadastro_nao_disponivel",
                    "Não foi possível concluir o cadastro com os dados informados."
            );
        }
        buscarContextoProdutoPorEmailTolerante(emailNormalizado)
                .ifPresent(contexto -> {
                    notificarTentativaCadastroContaExistente(emailNormalizado);
                    throw FluxoPublicoException.conflito(
                            "cadastro_nao_disponivel",
                            "Não foi possível concluir o cadastro com os dados informados."
                    );
                });
    }

    private void notificarTentativaCadastroContaExistente(final String emailNormalizado) {
        try {
            canalNotificacaoTentativaCadastroEmail.notificar(emailNormalizado);
        } catch (RuntimeException ex) {
            registrarLog(NivelLogAplicacao.AVISO, "Falha ao enviar o aviso de tentativa de cadastro. tipoErro={}",
                    ex.getClass().getSimpleName());
        }
    }

    private boolean cadastroPendenteEmail(final CadastroConta cadastroConta) {
        return cadastroConta.getStatus() == StatusCadastroConta.PENDENTE_EMAIL;
    }

    private void removerCadastroPendente(final CadastroConta cadastroConta) {
        clienteAdministracaoCadastroKeycloak.removerUsuarioPendente(cadastroConta.getSubjectRemoto());
        cadastroContaRepositorio.remover(cadastroConta);
        removerCadastroSeConfigurado(cadastroConta.getCadastroId());
    }

    private void compensarUsuarioPendenteKeycloak(final CadastroKeycloakProvisionado cadastroKeycloak,
                                                  final String emailNormalizado,
                                                  final String sistemaNormalizado,
                                                  final RuntimeException causa) {
        if (cadastroKeycloak == null || normalizarOpcional(cadastroKeycloak.subjectRemoto()) == null) {
            return;
        }
        try {
            clienteAdministracaoCadastroKeycloak.removerUsuarioPendente(cadastroKeycloak.subjectRemoto());
            registrarLog(NivelLogAplicacao.AVISO,
                    "qa_cadastro_pendente_keycloak_compensado causa={}",
                    causa.getClass().getSimpleName()
            );
        } catch (RuntimeException ex) {
            registrarLog(NivelLogAplicacao.ERRO,
                    "qa_cadastro_pendente_keycloak_compensacao_falhou causaOriginal={} causaCompensacao={}",
                    causa.getClass().getSimpleName(),
                    ex.getClass().getSimpleName()
            );
        }
    }

    private boolean ehFluxoCadastroPublico(final CadastroConta cadastroConta) {
        return cadastroConta.getUsuario() != null && !cadastroConta.getUsuario().isBlank();
    }

    private String gerarCodigoNumerico() {
        int limite = (int) Math.pow(BASE_DECIMAL, dispositivoProperties.getCodigo().getTamanho());
        String formato = "%0" + dispositivoProperties.getCodigo().getTamanho() + "d";
        return formato.formatted(SECURE_RANDOM.nextInt(limite));
    }

    private String hashCodigoEmail(final String codigoClaro,
                                   final String emailPrincipal,
                                   final String subjectRemoto) {
        String material = obrigatorio(codigoClaro, "codigoClaro")
                + "|" + obrigatorio(emailPrincipal, "emailPrincipal")
                + "|" + obrigatorio(subjectRemoto, "subjectRemoto")
                + "|CADASTRO_EMAIL";
        try {
            return hexFormat.formatHex(hmacSha256.calcularHmacSha256(
                    dispositivoProperties.getCodigo().getSegredoHmac().getBytes(StandardCharsets.UTF_8),
                    material.getBytes(StandardCharsets.UTF_8)
            ));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao calcular o hash do código de confirmação do cadastro.", ex);
        }
    }

    private void registrarLog(final NivelLogAplicacao nivel, final String mensagem, final Object... argumentos) {
        logAplicacao.registrar(CadastroContaInternaServico.class, nivel, mensagem, argumentos);
    }

    private static CadastroContaInternaException falha(final Tipo tipo, final String mensagem) {
        return new CadastroContaInternaException(tipo, mensagem);
    }

    private static String obrigatorio(final String valor, final String campo) {
        String normalizado = Objects.requireNonNull(valor, campo + " é obrigatório").trim();
        if (normalizado.isBlank()) {
            throw falha(Tipo.SOLICITACAO_INVALIDA, campo + " é obrigatório.");
        }
        return normalizado;
    }

    private static String normalizarOpcional(final String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isBlank() ? null : normalizado;
    }

    private void sincronizarCadastroSeConfigurado(final CadastroConta cadastroConta) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarCadastro(cadastroConta);
        }
    }

    private void removerCadastroSeConfigurado(final UUID cadastroId) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.removerCadastro(cadastroId);
        }
    }

    private Optional<ContextoPessoaPerfilSistema> buscarContextoProdutoPorEmailTolerante(final String email) {
        try {
            return clienteContextoPessoaPerfilSistema.buscarPorEmail(email);
        } catch (RuntimeException ex) {
            registrarLog(NivelLogAplicacao.AVISO, "contexto_produto_indisponivel_busca_email tipoErro={}", ex.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private Optional<ContextoPessoaPerfilSistema> buscarContextoProdutoPorSubTolerante(final String sub) {
        try {
            return clienteContextoPessoaPerfilSistema.buscarPorSub(sub);
        } catch (RuntimeException ex) {
            registrarLog(NivelLogAplicacao.AVISO, "contexto_produto_indisponivel_busca_sub tipoErro={}", ex.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private static String normalizarUsuarioOpcional(final String valor) {
        String normalizado = normalizarOpcional(valor);
        return normalizado == null ? null : normalizado.toLowerCase(Locale.ROOT);
    }

    private record ResultadoProvisionamentoPerfilPublico(
            String perfilSistemaId,
            String statusPerfilSistema
    ) {
    }

}
