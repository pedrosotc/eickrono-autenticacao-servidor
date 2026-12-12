package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorLoginSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorPerfilSistemaProjetoPorEmailPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.excecao.AtestacaoAppInvalidaException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.excecao.SegurancaAplicativoReprovadaException;
import com.eickrono.api.identidade.aplicacao.comando.AvaliacaoSegurancaAplicativoComando;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.modelo.AvatarCadastroConfirmado;
import com.eickrono.api.identidade.aplicacao.modelo.CadastroInternoRealizado;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoCodigoRecuperacaoSenhaRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.ConfirmacaoEmailCadastroPublicoRealizada;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarRegistroDispositivoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialDeclarada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoSessaoRegistrado;
import com.eickrono.api.identidade.aplicacao.modelo.LoginSocialProjetoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.RecuperacaoSenhaIniciada;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.StatusCadastroPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import com.eickrono.api.identidade.aplicacao.porta.entrada.AtestarAplicativoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.servico.AvaliacaoSegurancaAplicativoService;
import com.eickrono.api.identidade.aplicacao.porta.entrada.AutenticarSessaoInternaPortaEntrada;
import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.RecuperacaoSenhaService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorContextoAutenticacaoService;
import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoLoginSilenciosoService;
import com.eickrono.api.identidade.aplicacao.servico.ResultadoValidacaoTokenDispositivo;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarCredencialSocialNativaPortaEntrada;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.RegistroDispositivoResponse;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.AvatarCadastroConfirmadoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.CadastroApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.CadastroApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.ConfirmacaoCodigoRecuperacaoSenhaApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.ConfirmacaoEmailCadastroApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.ConfirmarCodigoRecuperacaoSenhaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.ConfirmarEmailCadastroApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.CriarSessaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.CriarSessaoSocialApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.DisponibilidadeUsuarioCadastroApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.IniciarRecuperacaoSenhaApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.RecuperacaoSenhaApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.RenovarSessaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.RedefinirSenhaRecuperacaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.SessaoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.SegurancaAplicativoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.StatusCadastroPublicoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.VinculoSocialConfirmadoApiRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/publica")
public class FluxoPublicoController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FluxoPublicoController.class);

    private static final String ERRO_KEYCLOAK_CONTA_DESABILITADA = "Account disabled";
    private static final String ERRO_KEYCLOAK_CONTA_INCOMPLETA = "Account is not fully set up";
    private static final String ERRO_KEYCLOAK_CREDENCIAIS_INVALIDAS = "Invalid user credentials";
    private static final String STATUS_PENDENTE_EMAIL = "PENDENTE_EMAIL";
    private static final String STATUS_LIBERADO = "LIBERADO";
    private static final String STATUS_PENDENTE_LIBERACAO_PRODUTO = "PENDENTE_LIBERACAO_PRODUTO";
    private static final String PROXIMO_PASSO_LOGIN = "LOGIN";

    private final CadastroContaInternaServico cadastroContaInternaServico;
    private final AtestarAplicativoPortaEntrada atestacaoAppServico;
    private final AvaliacaoSegurancaAplicativoService avaliacaoSegurancaAplicativoService;
    private final AutenticarSessaoInternaPortaEntrada autenticacaoSessaoInternaServico;
    private final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService;
    private final LocalizadorLoginSocialProjetoPortaSaida localizadorLoginSocialProjeto;
    private final LocalizadorPerfilSistemaProjetoPorEmailPortaSaida localizadorPerfilSistemaProjetoPorEmail;
    private final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico;
    private final RecuperacaoSenhaService recuperacaoSenhaService;
    private final GerenciarRegistroDispositivoPortaEntrada registroDispositivoService;
    private final RegistroDispositivoLoginSilenciosoService registroDispositivoLoginSilenciosoService;
    private final TokenDispositivoService tokenDispositivoService;
    private final ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService;
    private final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc;
    private final JwtDecoder jwtDecoder;

    public FluxoPublicoController(final CadastroContaInternaServico cadastroContaInternaServico,
                                  final AtestarAplicativoPortaEntrada atestacaoAppServico,
                                  final AvaliacaoSegurancaAplicativoService avaliacaoSegurancaAplicativoService,
                                  final AutenticarSessaoInternaPortaEntrada autenticacaoSessaoInternaServico,
                                  final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService,
                                  final LocalizadorLoginSocialProjetoPortaSaida localizadorLoginSocialProjeto,
                                  final LocalizadorPerfilSistemaProjetoPorEmailPortaSaida localizadorPerfilSistemaProjetoPorEmail,
                                  final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
                                  final RecuperacaoSenhaService recuperacaoSenhaService,
                                  final GerenciarRegistroDispositivoPortaEntrada registroDispositivoService,
                                  final RegistroDispositivoLoginSilenciosoService registroDispositivoLoginSilenciosoService,
                                  final TokenDispositivoService tokenDispositivoService,
                                  final ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService,
                                  final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
                                  final JwtDecoder jwtDecoder) {
        this.cadastroContaInternaServico = Objects.requireNonNull(
                cadastroContaInternaServico, "cadastroContaInternaServico é obrigatório");
        this.atestacaoAppServico = Objects.requireNonNull(atestacaoAppServico, "atestacaoAppServico é obrigatório");
        this.avaliacaoSegurancaAplicativoService = Objects.requireNonNull(
                avaliacaoSegurancaAplicativoService, "avaliacaoSegurancaAplicativoService é obrigatório");
        this.autenticacaoSessaoInternaServico = Objects.requireNonNull(
                autenticacaoSessaoInternaServico, "autenticacaoSessaoInternaServico é obrigatório");
        this.resolvedorContextoAutenticacaoService = Objects.requireNonNull(
                resolvedorContextoAutenticacaoService, "resolvedorContextoAutenticacaoService é obrigatório");
        this.localizadorLoginSocialProjeto = Objects.requireNonNull(
                localizadorLoginSocialProjeto, "localizadorLoginSocialProjeto é obrigatório");
        this.localizadorPerfilSistemaProjetoPorEmail = Objects.requireNonNull(
                localizadorPerfilSistemaProjetoPorEmail, "localizadorPerfilSistemaProjetoPorEmail é obrigatório");
        this.resolvedorProjetoFluxoPublico = Objects.requireNonNull(
                resolvedorProjetoFluxoPublico, "resolvedorProjetoFluxoPublico é obrigatório");
        this.recuperacaoSenhaService = Objects.requireNonNull(
                recuperacaoSenhaService, "recuperacaoSenhaService é obrigatório");
        this.registroDispositivoService = Objects.requireNonNull(
                registroDispositivoService, "registroDispositivoService é obrigatório");
        this.registroDispositivoLoginSilenciosoService = Objects.requireNonNull(
                registroDispositivoLoginSilenciosoService, "registroDispositivoLoginSilenciosoService é obrigatório");
        this.tokenDispositivoService = Objects.requireNonNull(
                tokenDispositivoService, "tokenDispositivoService é obrigatório");
        this.validadorCredencialSocialNativaService = Objects.requireNonNull(
                validadorCredencialSocialNativaService, "validadorCredencialSocialNativaService é obrigatório");
        this.avatarSocialProjetoJdbc = Objects.requireNonNull(
                avatarSocialProjetoJdbc, "avatarSocialProjetoJdbc é obrigatório");
        this.jwtDecoder = Objects.requireNonNull(jwtDecoder, "jwtDecoder é obrigatório");
    }

    @PostMapping("/cadastros")
    @ResponseStatus(HttpStatus.CREATED)
    public CadastroApiResposta criarCadastro(@Valid @RequestBody final CadastroApiRequest requisicao,
                                             final HttpServletRequest servletRequest) {
        LOGGER.info(
                "qa_cadastro_publico_recebido plataforma={} vinculosSociaisConfirmados={} avataresCadastroConfirmados={}",
                requisicao.plataformaApp(),
                requisicao.vinculosSociaisConfirmados() == null ? 0 : requisicao.vinculosSociaisConfirmados().size(),
                requisicao.avataresCadastroConfirmados() == null ? 0 : requisicao.avataresCadastroConfirmados().size()
        );
        validarRegrasCadastro(requisicao);
        atestacaoAppServico.validarComprovante(requisicao.atestacao().paraEntrada());
        avaliarSegurancaAplicativo(
                "CADASTRO",
                requisicao.aplicacaoId(),
                requisicao.plataformaApp().name(),
                requisicao.segurancaAplicativo(),
                requisicao.emailPrincipal()
        );
        List<VinculoSocialConfirmadoCadastro> vinculosSociaisConfirmados =
                resolverVinculosSociaisConfirmadosDoCadastro(requisicao);
        List<AvatarCadastroConfirmado> avataresConfirmados =
                resolverAvataresConfirmadosDoCadastro(requisicao);
        LOGGER.info(
                "qa_cadastro_publico_normalizado vinculosSociaisConfirmados={} avataresConfirmados={} avatarPreferidoTotal={}",
                vinculosSociaisConfirmados.size(),
                avataresConfirmados.size(),
                vinculosSociaisConfirmados.stream().filter(VinculoSocialConfirmadoCadastro::avatarPreferido).count()
                        + avataresConfirmados.stream().filter(AvatarCadastroConfirmado::preferido).count()
        );
        CadastroInternoRealizado cadastro = cadastroContaInternaServico.cadastrarPublico(
                requisicao.tipoPessoa(),
                requisicao.nomeCompleto(),
                requisicao.nomeFantasia(),
                requisicao.usuario(),
                requisicao.sexo(),
                requisicao.paisNascimento(),
                requisicao.dataNascimento(),
                requisicao.emailPrincipal(),
                requisicao.telefone(),
                requisicao.tipoValidacaoTelefone(),
                requisicao.senha(),
                requisicao.aplicacaoId(),
                extrairIp(servletRequest),
                servletRequest.getHeader("User-Agent"),
                vinculosSociaisConfirmados,
                avataresConfirmados
        );
        return new CadastroApiResposta(
                cadastro.cadastroId().toString(),
                "",
                STATUS_PENDENTE_EMAIL,
                cadastro.emailPrincipal(),
                Objects.requireNonNullElse(requisicao.telefone(), ""),
                cadastro.verificacaoEmailObrigatoria(),
                "VALIDAR_CONTATOS"
        );
    }

    @GetMapping("/cadastros/usuarios/disponibilidade")
    public DisponibilidadeUsuarioCadastroApiResposta consultarDisponibilidadeUsuario(
            @RequestParam final String usuario,
            @RequestParam(required = false) final String aplicacaoId) {
        String usuarioNormalizado = Objects.requireNonNull(usuario, "usuario é obrigatório")
                .trim()
                .toLowerCase(Locale.ROOT);
        if (usuarioNormalizado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "usuario é obrigatório.");
        }
        return new DisponibilidadeUsuarioCadastroApiResposta(
                usuarioNormalizado,
                aplicacaoId == null || aplicacaoId.isBlank()
                        ? cadastroContaInternaServico.identificadorPublicoSistemaDisponivelPublico(usuarioNormalizado)
                        : cadastroContaInternaServico.identificadorPublicoSistemaDisponivelPublico(
                                usuarioNormalizado,
                                aplicacaoId
                        )
        );
    }

    @GetMapping("/cadastros/{cadastroId}/status")
    public StatusCadastroPublicoApiResposta consultarStatusCadastro(@PathVariable final String cadastroId) {
        StatusCadastroPublicoResolvido status = cadastroContaInternaServico.consultarStatusCadastroPublico(
                parseCadastroId(cadastroId)
        );
        return new StatusCadastroPublicoApiResposta(
                status.cadastroId().toString(),
                status.emailPrincipal(),
                status.telefonePrincipal(),
                status.emailConfirmado(),
                status.telefoneConfirmado(),
                status.telefoneObrigatorio(),
                status.liberadoParaLogin(),
                status.proximoPasso()
        );
    }

    @PostMapping("/cadastros/{cadastroId}/confirmacoes/email")
    public ConfirmacaoEmailCadastroApiResposta confirmarEmailCadastro(@PathVariable final String cadastroId,
                                                                     @Valid @RequestBody
                                                                     final ConfirmarEmailCadastroApiRequest requisicao) {
        ConfirmacaoEmailCadastroPublicoRealizada confirmacao = cadastroContaInternaServico.confirmarEmailPublico(
                parseCadastroId(cadastroId),
                requisicao.codigo()
        );
        return new ConfirmacaoEmailCadastroApiResposta(
                confirmacao.cadastroId().toString(),
                confirmacao.perfilSistemaId(),
                confirmacao.statusPerfilSistema(),
                confirmacao.emailPrincipal(),
                confirmacao.emailConfirmado(),
                confirmacao.podeAutenticar(),
                confirmacao.proximoPasso().isBlank()
                        ? PROXIMO_PASSO_LOGIN
                        : confirmacao.proximoPasso()
        );
    }

    @PostMapping("/cadastros/{cadastroId}/confirmacoes/email/reenvio")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void reenviarConfirmacaoEmailCadastro(@PathVariable final String cadastroId) {
        cadastroContaInternaServico.reenviarCodigoEmail(parseCadastroId(cadastroId));
    }

    @DeleteMapping("/cadastros/{cadastroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarCadastro(@PathVariable final String cadastroId) {
        cadastroContaInternaServico.cancelarCadastroPendentePublico(parseCadastroId(cadastroId));
    }

    @PostMapping("/sessoes")
    public SessaoApiResposta criarSessao(@Valid @RequestBody final CriarSessaoApiRequest requisicao,
                                         final HttpServletRequest servletRequest) {
        String loginNormalizado = requisicao.login().trim().toLowerCase(Locale.ROOT);
        LOGGER.info("login_publico_recebido");

        try {
            atestacaoAppServico.validarComprovante(requisicao.atestacao().paraEntrada());
            LOGGER.info(
                    "login_publico_atestacao_validada provedor={} tipoComprovante={}",
                    requisicao.atestacao().provedor(),
                    requisicao.atestacao().tipoComprovante()
            );
        } catch (AtestacaoAppInvalidaException exception) {
            LOGGER.warn(
                    "login_publico_atestacao_rejeitada provedor={} tipoComprovante={}",
                    requisicao.atestacao().provedor(),
                    requisicao.atestacao().tipoComprovante()
            );
            throw exception;
        }
        try {
            avaliarSegurancaAplicativo(
                    "LOGIN",
                    requisicao.aplicacaoId(),
                    requisicao.dispositivo().plataforma(),
                    requisicao.segurancaAplicativo(),
                    loginNormalizado
            );
            LOGGER.info(
                    "login_publico_seguranca_aprovada scoreRiscoLocal={} assinaturaValida={} identidadeAplicativoValida={} sinaisRisco={}",
                    requisicao.segurancaAplicativo().scoreRiscoLocal(),
                    requisicao.segurancaAplicativo().assinaturaValida(),
                    requisicao.segurancaAplicativo().identidadeAplicativoValida(),
                    requisicao.segurancaAplicativo().sinaisRisco() == null ? 0 : requisicao.segurancaAplicativo().sinaisRisco().size()
            );
        } catch (SegurancaAplicativoReprovadaException exception) {
            LOGGER.warn(
                    "login_publico_seguranca_rejeitada scoreRiscoLocal={}",
                    requisicao.segurancaAplicativo().scoreRiscoLocal()
            );
            throw exception;
        }
        SessaoInternaAutenticada sessao;
        String loginAutenticacaoNormalizado = resolverLoginAutenticacao(
                loginNormalizado,
                requisicao.aplicacaoId()
        );
        if (!Objects.equals(loginNormalizado, loginAutenticacaoNormalizado)) {
            LOGGER.info("login_publico_identificador_resolvido");
        }
        try {
            sessao = autenticacaoSessaoInternaServico.autenticar(
                    loginAutenticacaoNormalizado,
                    requisicao.senha()
            );
        } catch (ResponseStatusException exception) {
            FluxoPublicoException erroMapeado = mapearErroLoginPublico(loginAutenticacaoNormalizado, exception);
            LOGGER.warn(
                    "login_publico_autenticacao_rejeitada codigo={} status={}",
                    erroMapeado.getCodigo(),
                    erroMapeado.getStatusCode()
            );
            throw erroMapeado;
        }
        LOGGER.info(
                "login_publico_credenciais_validadas autenticado={} expiresIn={}",
                sessao.autenticado(),
                sessao.expiresIn()
        );
        ContextoPessoaPerfilSistema contexto = resolvedorContextoAutenticacaoService
                .buscarPorEmailPublico(loginAutenticacaoNormalizado)
                .orElseThrow(() -> {
                    LOGGER.warn(
                            "login_publico_contexto_ausente motivo=conta_nao_liberada"
                    );
                    return new FluxoPublicoException(
                            HttpStatus.FORBIDDEN.value(),
                            "conta_nao_liberada",
                            "A conta ainda não está liberada para utilizar o aplicativo."
                    );
                });
        String statusPerfilSistema = Objects.requireNonNullElse(contexto.statusPerfilSistema(), STATUS_LIBERADO);
        if (!statusPerfilSistemaPermiteLoginCentral(statusPerfilSistema)) {
            LOGGER.warn(
                    "login_publico_contexto_bloqueado statusPerfilSistema={}",
                    statusPerfilSistema
            );
            throw new FluxoPublicoException(
                    HttpStatus.FORBIDDEN.value(),
                    "conta_nao_liberada",
                    "A conta ainda não está liberada para utilizar o aplicativo."
            );
        }
        return concluirSessaoPublica(
                sessao,
                contexto,
                requisicao.dispositivo(),
                statusPerfilSistema,
                requisicao.aplicacaoId()
        );
    }

    private boolean statusPerfilSistemaPermiteLoginCentral(final String statusPerfilSistema) {
        return STATUS_LIBERADO.equalsIgnoreCase(statusPerfilSistema)
                || STATUS_PENDENTE_LIBERACAO_PRODUTO.equalsIgnoreCase(statusPerfilSistema);
    }

    private String resolverLoginAutenticacao(final String loginNormalizado, final String aplicacaoId) {
        if (loginNormalizado.indexOf('@') > 0) {
            return loginNormalizado;
        }
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(aplicacaoId);
        return localizadorPerfilSistemaProjetoPorEmail
                .localizarPorIdentificadorPublico(projeto.clienteEcossistemaId(), loginNormalizado)
                .map(PerfilSistemaProjetoPorEmailResolvido::emailNormalizado)
                .filter(StringUtils::hasText)
                .orElse(loginNormalizado);
    }

    @PostMapping("/sessoes/sociais")
    public SessaoApiResposta criarSessaoSocial(@Valid @RequestBody final CriarSessaoSocialApiRequest requisicao,
                                               final HttpServletRequest servletRequest) {
        String provedorNormalizado = requisicao.provedor().trim().toLowerCase(Locale.ROOT);
        LOGGER.info(
                "qa_login_social_backend_recebido"
        );
        LOGGER.info("login_social_publico_recebido");

        try {
            atestacaoAppServico.validarComprovante(requisicao.atestacao().paraEntrada());
            LOGGER.info(
                    "login_social_publico_atestacao_validada tipoComprovante={}",
                    requisicao.atestacao().tipoComprovante()
            );
        } catch (AtestacaoAppInvalidaException exception) {
            LOGGER.warn(
                    "login_social_publico_atestacao_rejeitada tipoComprovante={}",
                    requisicao.atestacao().tipoComprovante()
            );
            throw exception;
        }

        try {
            avaliarSegurancaAplicativo(
                    "LOGIN_SOCIAL",
                    requisicao.aplicacaoId(),
                    requisicao.dispositivo().plataforma(),
                    requisicao.segurancaAplicativo(),
                    provedorNormalizado
            );
            LOGGER.info(
                    "login_social_publico_seguranca_aprovada scoreRiscoLocal={} assinaturaValida={} identidadeAplicativoValida={} sinaisRisco={}",
                    requisicao.segurancaAplicativo().scoreRiscoLocal(),
                    requisicao.segurancaAplicativo().assinaturaValida(),
                    requisicao.segurancaAplicativo().identidadeAplicativoValida(),
                    requisicao.segurancaAplicativo().sinaisRisco() == null ? 0 : requisicao.segurancaAplicativo().sinaisRisco().size()
            );
        } catch (SegurancaAplicativoReprovadaException exception) {
            LOGGER.warn(
                    "login_social_publico_seguranca_rejeitada scoreRiscoLocal={}",
                    requisicao.segurancaAplicativo().scoreRiscoLocal()
            );
            throw exception;
        }

        CredencialSocialValidada credencialSocial = validadorCredencialSocialNativaService.validar(
                provedorNormalizado,
                requisicao.tokenExterno(),
                extrairCredencialSocialDeclarada(requisicao),
                requisicao.atestacao().desafioBase64()
        );
        LOGGER.info(
                "qa_login_social_credencial_validada identificadorExternoPresente={} emailPresente={} avatarUrlPresente={}",
                StringUtils.hasText(credencialSocial.identificadorExterno()),
                StringUtils.hasText(credencialSocial.email()),
                StringUtils.hasText(credencialSocial.urlAvatarExterno())
        );
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(requisicao.aplicacaoId());
        Optional<LoginSocialProjetoResolvido> loginSocialDefinitivo = localizadorLoginSocialProjeto.localizar(
                projeto.clienteEcossistemaId(),
                provedorNormalizado,
                credencialSocial.identificadorExterno()
        );
        if (loginSocialDefinitivo.isEmpty()) {
            LOGGER.info(
                    "qa_login_social_sem_vinculo_definitivo emailPresente={} avatarUrlPresente={}",
                    StringUtils.hasText(credencialSocial.email()),
                    StringUtils.hasText(credencialSocial.urlAvatarExterno())
            );
            throw montarErroSocialSemContaLocal(credencialSocial, projeto);
        }
        LOGGER.info(
                "qa_login_social_vinculo_definitivo_encontrado subRemotoPresente={}",
                StringUtils.hasText(loginSocialDefinitivo.orElseThrow().subRemoto())
        );

        SessaoInternaAutenticada sessao = autenticacaoSessaoInternaServico.autenticarSocial(
                provedorNormalizado,
                requisicao.tokenExterno()
        );
        LOGGER.info(
                "login_social_publico_sessao_emitida autenticado={} expiresIn={}",
                sessao.autenticado(),
                sessao.expiresIn()
        );
        Jwt jwtSessaoCentral = decodificarSessaoCentral(sessao.accessToken());
        if (!Objects.equals(loginSocialDefinitivo.orElseThrow().subRemoto(), jwtSessaoCentral.getSubject())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Sessao social emitida para usuario diferente do vinculo social definitivo."
            );
        }
        Optional<ContextoPessoaPerfilSistema> contextoDireto = buscarContextoParaSessao(jwtSessaoCentral);
        if (contextoDireto.isEmpty()) {
            throw new FluxoPublicoException(
                    HttpStatus.FORBIDDEN.value(),
                    "conta_nao_liberada",
                    "A conta ainda não está liberada para utilizar o aplicativo."
            );
        }
        String statusPerfilSistema = Objects.requireNonNullElse(
                contextoDireto.orElseThrow().statusPerfilSistema(),
                STATUS_LIBERADO
        );
        if (!statusPerfilSistemaPermiteLoginCentral(statusPerfilSistema)) {
            throw new FluxoPublicoException(
                    HttpStatus.FORBIDDEN.value(),
                    "conta_nao_liberada",
                    "A conta ainda não está liberada para utilizar o aplicativo."
            );
        }
        return concluirSessaoPublica(
                sessao,
                contextoDireto.orElseThrow(),
                requisicao.dispositivo(),
                statusPerfilSistema,
                requisicao.aplicacaoId()
        );
    }

    @PostMapping("/sessoes/refresh")
    public SessaoApiResposta renovarSessao(@Valid @RequestBody final RenovarSessaoApiRequest requisicao) {
        LOGGER.debug(
                "refresh_publico_recebido tokenDispositivoInformado={} dispositivoInformado={}",
                StringUtils.hasText(requisicao.tokenDispositivo()),
                requisicao.dispositivo() != null
        );
        SessaoInternaAutenticada sessao = autenticacaoSessaoInternaServico.renovar(
                requisicao.refreshToken(),
                requisicao.tokenDispositivo()
        );
        if (!StringUtils.hasText(requisicao.tokenDispositivo())
                && requisicao.dispositivo() != null
                && StringUtils.hasText(requisicao.aplicacaoId())) {
            LOGGER.debug("refresh_publico_branch=recompor_sessao_local");
            return recomporSessaoLocalNaRenovacao(sessao, requisicao);
        }
        if (StringUtils.hasText(requisicao.tokenDispositivo())) {
            LOGGER.debug("refresh_publico_branch=renovar_sessao_local_existente");
            return renovarSessaoLocalExistente(sessao, requisicao.tokenDispositivo(), requisicao.aplicacaoId());
        }
        LOGGER.debug("refresh_publico_branch=sessao_central_sem_dispositivo");
        return new SessaoApiResposta(
                sessao.autenticado(),
                sessao.tipoToken(),
                sessao.accessToken(),
                sessao.refreshToken(),
                sessao.expiresIn(),
                null,
                null,
                null,
                null,
                null,
                null,
                STATUS_LIBERADO,
                null,
                false,
                true,
                true
        );
    }

    private SessaoApiResposta renovarSessaoLocalExistente(final SessaoInternaAutenticada sessao,
                                                          final String tokenDispositivo,
                                                          final String aplicacaoId) {
        Optional<TokenDispositivoService.TokenDispositivoValidado> tokenAtivo = tokenDispositivoService
                .renovarExpiracaoTokenAtivoSemUsuario(tokenDispositivo);
        if (tokenAtivo.isPresent()) {
            TokenDispositivoService.TokenDispositivoValidado tokenValidado = tokenAtivo.orElseThrow();
            ContextoPessoaPerfilSistema contexto = buscarContextoParaSessao(tokenValidado.usuarioSub()).orElseThrow(() ->
                    new FluxoPublicoException(
                            HttpStatus.FORBIDDEN.value(),
                            "conta_nao_liberada",
                            "A conta ainda não está liberada para utilizar o aplicativo."
                    ));
            String statusPerfilSistema = Objects.requireNonNullElse(contexto.statusPerfilSistema(), STATUS_LIBERADO);
            if (!statusPerfilSistemaPermiteLoginCentral(statusPerfilSistema)) {
                throw new FluxoPublicoException(
                        HttpStatus.FORBIDDEN.value(),
                        "conta_nao_liberada",
                        "A conta ainda não está liberada para utilizar o aplicativo."
                );
            }
            LOGGER.debug(
                    "refresh_publico_contexto_local statusPerfilSistema={} tokenValido=true tokenExpiraEm={}",
                    statusPerfilSistema,
                    tokenValidado.expiraEm()
            );
            AvatarSessaoPublica avatar = resolverAvatarPreferido(contexto, aplicacaoId);
            return new SessaoApiResposta(
                    sessao.autenticado(),
                    sessao.tipoToken(),
                    sessao.accessToken(),
                    sessao.refreshToken(),
                    sessao.expiresIn(),
                    tokenDispositivo,
                    tokenValidado.expiraEm(),
                    null,
                    null,
                    null,
                    null,
                    statusPerfilSistema,
                    contexto.emailPrincipal(),
                    contexto.sub(),
                    contexto.usuario(),
                    avatar.url(),
                    avatar.origem(),
                    avatar.versao(),
                    avatar.atualizadoEm(),
                    false,
                    true,
                    true
            );
        }
        Jwt jwtSessaoCentral = decodificarSessaoCentral(sessao.accessToken());
        ContextoPessoaPerfilSistema contexto = buscarContextoParaSessao(jwtSessaoCentral).orElseThrow(() ->
                new FluxoPublicoException(
                        HttpStatus.FORBIDDEN.value(),
                        "conta_nao_liberada",
                        "A conta ainda não está liberada para utilizar o aplicativo."
                ));
        String statusPerfilSistema = Objects.requireNonNullElse(contexto.statusPerfilSistema(), STATUS_LIBERADO);
        if (!statusPerfilSistemaPermiteLoginCentral(statusPerfilSistema)) {
            throw new FluxoPublicoException(
                    HttpStatus.FORBIDDEN.value(),
                    "conta_nao_liberada",
                    "A conta ainda não está liberada para utilizar o aplicativo."
            );
        }
        ResultadoValidacaoTokenDispositivo validacaoToken = tokenDispositivoService.validarToken(
                jwtSessaoCentral.getSubject(),
                tokenDispositivo
        );
        LOGGER.debug(
                "refresh_publico_contexto_local statusPerfilSistema={} tokenValido={} tokenExpiraEm={}",
                statusPerfilSistema,
                validacaoToken.valido(),
                validacaoToken.expiraEm()
        );
        AvatarSessaoPublica avatar = resolverAvatarPreferido(contexto, aplicacaoId);
        return new SessaoApiResposta(
                sessao.autenticado(),
                sessao.tipoToken(),
                sessao.accessToken(),
                sessao.refreshToken(),
                sessao.expiresIn(),
                validacaoToken.valido() ? tokenDispositivo : null,
                validacaoToken.valido() ? validacaoToken.expiraEm() : null,
                null,
                null,
                null,
                null,
                statusPerfilSistema,
                contexto.emailPrincipal(),
                contexto.sub(),
                contexto.usuario(),
                avatar.url(),
                avatar.origem(),
                avatar.versao(),
                avatar.atualizadoEm(),
                false,
                true,
                true
        );
    }

    private SessaoApiResposta recomporSessaoLocalNaRenovacao(final SessaoInternaAutenticada sessao,
                                                             final RenovarSessaoApiRequest requisicao) {
        Jwt jwtSessaoCentral = decodificarSessaoCentral(sessao.accessToken());
        Optional<ContextoPessoaPerfilSistema> contextoOpt = buscarContextoParaSessao(jwtSessaoCentral);
        ContextoPessoaPerfilSistema contexto = contextoOpt.orElseThrow(() -> new FluxoPublicoException(
                HttpStatus.FORBIDDEN.value(),
                "conta_nao_liberada",
                "A conta ainda não está liberada para utilizar o aplicativo."
        ));
        String statusPerfilSistema = Objects.requireNonNullElse(contexto.statusPerfilSistema(), STATUS_LIBERADO);
        if (!statusPerfilSistemaPermiteLoginCentral(statusPerfilSistema)) {
            throw new FluxoPublicoException(
                    HttpStatus.FORBIDDEN.value(),
                    "conta_nao_liberada",
                    "A conta ainda não está liberada para utilizar o aplicativo."
            );
        }
        return concluirSessaoPublica(
                sessao,
                contexto,
                requisicao.dispositivo(),
                statusPerfilSistema,
                requisicao.aplicacaoId()
        );
    }

    private SessaoApiResposta concluirSessaoPublica(final SessaoInternaAutenticada sessao,
                                                    final ContextoPessoaPerfilSistema contexto,
                                                    final com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.DispositivoSessaoApiRequest dispositivo,
                                                    final String statusPerfilSistema,
                                                    final String aplicacaoId) {
        DispositivoSessaoComando comandoDispositivo = MapeadorResultadosRest.paraComando(dispositivo);
        AvatarSessaoPublica avatar = resolverAvatarPreferido(contexto, aplicacaoId);
        LOGGER.info(
                "qa_sessao_publica_avatar_resolvido usuarioPresente={} avatarUrlPresente={} avatarAusente={} avatarOrigemPresente={} avatarVersaoPresente={} avatarAtualizadoEmPresente={}",
                StringUtils.hasText(contexto.usuario()),
                StringUtils.hasText(avatar.url()),
                !StringUtils.hasText(avatar.url()),
                StringUtils.hasText(avatar.origem()),
                StringUtils.hasText(avatar.versao()),
                avatar.atualizadoEm() != null
        );
        try {
            DispositivoSessaoRegistrado dispositivoRegistrado = registroDispositivoLoginSilenciosoService.registrar(
                    contexto,
                    comandoDispositivo
            );
            LOGGER.info(
                    "login_publico_sucesso statusPerfilSistema={} tokenDispositivoEmitido={} tokenDispositivoExpiraEm={}",
                    statusPerfilSistema,
                    dispositivoRegistrado.tokenDispositivo() != null && !dispositivoRegistrado.tokenDispositivo().isBlank(),
                    dispositivoRegistrado.tokenDispositivoExpiraEm()
            );
            return new SessaoApiResposta(
                    sessao.autenticado(),
                    sessao.tipoToken(),
                    sessao.accessToken(),
                    sessao.refreshToken(),
                    sessao.expiresIn(),
                    dispositivoRegistrado.tokenDispositivo(),
                    dispositivoRegistrado.tokenDispositivoExpiraEm(),
                    null,
                    null,
                    null,
                    null,
                    statusPerfilSistema,
                    contexto.emailPrincipal(),
                    contexto.sub(),
                    contexto.usuario(),
                    avatar.url(),
                    avatar.origem(),
                    avatar.versao(),
                    avatar.atualizadoEm(),
                    false,
                    true,
                    true
            );
        } catch (FluxoPublicoException exception) {
            return responderComRegistroInterativo(exception, sessao, contexto, comandoDispositivo,
                    statusPerfilSistema, avatar).orElseThrow(() -> exception);
        } catch (RegistroDispositivoException exception) {
            return responderComRegistroInterativo(exception, sessao, contexto, comandoDispositivo,
                    statusPerfilSistema, avatar).orElseThrow(() -> exception);
        }
    }

    private Optional<SessaoApiResposta> responderComRegistroInterativo(
            final RuntimeException exception,
            final SessaoInternaAutenticada sessao,
            final ContextoPessoaPerfilSistema contexto,
            final DispositivoSessaoComando comandoDispositivo,
            final String statusPerfilSistema,
            final AvatarSessaoPublica avatar) {
        RegistroDispositivoResponse registroInterativo = abrirRegistroInterativoSeNecessario(
                exception,
                contexto,
                comandoDispositivo
        );
        if (registroInterativo == null) {
            return Optional.empty();
        }
        LOGGER.info(
                "login_publico_dispositivo_pendente perfilSistemaInformado={} statusPerfilSistema={} registroDispositivoInformado={} expiraEm={} canais={}",
                StringUtils.hasText(contexto.perfilSistemaId()),
                statusPerfilSistema,
                registroInterativo.registroId() != null,
                registroInterativo.expiraEm(),
                registroInterativo.canaisConfirmacao()
        );
        return Optional.of(new SessaoApiResposta(
                sessao.autenticado(),
                sessao.tipoToken(),
                sessao.accessToken(),
                sessao.refreshToken(),
                sessao.expiresIn(),
                null,
                null,
                registroInterativo.registroId(),
                registroInterativo.expiraEm(),
                registroInterativo.status(),
                registroInterativo.canaisConfirmacao(),
                statusPerfilSistema,
                contexto.emailPrincipal(),
                contexto.sub(),
                contexto.usuario(),
                avatar.url(),
                avatar.origem(),
                avatar.versao(),
                avatar.atualizadoEm(),
                false,
                false,
                false
        ));
    }

    private RegistroDispositivoResponse abrirRegistroInterativoSeNecessario(
            final RuntimeException exception,
            final ContextoPessoaPerfilSistema contexto,
            final DispositivoSessaoComando dispositivo) {
        boolean dispositivoNaoLiberado = (exception instanceof FluxoPublicoException fluxoPublicoException
                && "dispositivo_nao_liberado".equalsIgnoreCase(fluxoPublicoException.getCodigo()))
                || (exception instanceof RegistroDispositivoException registroDispositivoException
                && registroDispositivoException.tipo()
                == RegistroDispositivoException.Tipo.DISPOSITIVO_NAO_LIBERADO);
        if (!dispositivoNaoLiberado) {
            return null;
        }
        return MapeadorResultadosRest.paraDto(
                registroDispositivoService.solicitarRegistroParaSessao(contexto, dispositivo));
    }

    private AvatarSessaoPublica resolverAvatarPreferido(final ContextoPessoaPerfilSistema contexto,
                                                        final String aplicacaoId) {
        if (contexto == null || !StringUtils.hasText(contexto.sub()) || !StringUtils.hasText(aplicacaoId)) {
            return AvatarSessaoPublica.vazio();
        }
        ProjetoFluxoPublicoResolvido projeto = resolvedorProjetoFluxoPublico.resolverAtivo(aplicacaoId);
        if (projeto == null || projeto.clienteEcossistemaId() == null) {
            return AvatarSessaoPublica.vazio();
        }
        PreferenciaAvatarProjeto preferencia =
                avatarSocialProjetoJdbc.buscarPreferencia(contexto.sub(), projeto.clienteEcossistemaId());
        if (preferencia == null || !StringUtils.hasText(preferencia.url())) {
            return AvatarSessaoPublica.vazio();
        }
        return new AvatarSessaoPublica(
                preferencia.url(),
                resolverOrigemAvatar(preferencia),
                preferencia.versao(),
                preferencia.atualizadoEm());
    }

    private String resolverOrigemAvatar(final PreferenciaAvatarProjeto preferencia) {
        if ("SOCIAL".equalsIgnoreCase(preferencia.origem()) && StringUtils.hasText(preferencia.provedorSocial())) {
            return preferencia.provedorSocial().trim().toUpperCase(Locale.ROOT);
        }
        if ("URL_EXTERNA".equalsIgnoreCase(preferencia.origem())) {
            return "THIMISU";
        }
        return StringUtils.hasText(preferencia.origem()) ? preferencia.origem().trim().toUpperCase(Locale.ROOT) : null;
    }

    private Jwt decodificarSessaoCentral(final String accessToken) {
        if (!StringUtils.hasText(accessToken)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Nao foi possivel recompor a sessao local durante a renovacao."
            );
        }
        try {
            return jwtDecoder.decode(accessToken);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Nao foi possivel recompor a sessao local durante a renovacao.",
                    exception
            );
        }
    }

    private Optional<ContextoPessoaPerfilSistema> buscarContextoParaSessao(final Jwt jwtSessaoCentral) {
        Optional<ContextoPessoaPerfilSistema> contextoPorSub = Optional.ofNullable(jwtSessaoCentral.getSubject())
                .flatMap(resolvedorContextoAutenticacaoService::buscarPorSubPublico);
        if (contextoPorSub.isPresent()) {
            return contextoPorSub;
        }
        String email = jwtSessaoCentral.getClaimAsString("email");
        if (!StringUtils.hasText(email)) {
            return Optional.empty();
        }
        return resolvedorContextoAutenticacaoService.buscarPorEmailPublico(email);
    }

    private Optional<ContextoPessoaPerfilSistema> buscarContextoParaSessao(final String usuarioSub) {
        if (!StringUtils.hasText(usuarioSub)) {
            return Optional.empty();
        }
        return resolvedorContextoAutenticacaoService.buscarPorSubPublico(usuarioSub);
    }

    private CredencialSocialDeclarada extrairCredencialSocialDeclarada(final CriarSessaoSocialApiRequest requisicao) {
        return new CredencialSocialDeclarada(
                requisicao.nomeUsuarioExterno(),
                requisicao.nomeCompleto(),
                requisicao.urlAvatarExterno()
        );
    }

    private FluxoPublicoException montarErroSocialSemContaLocal(final CredencialSocialValidada credencial,
                                                                final ProjetoFluxoPublicoResolvido projeto) {
        Optional<String> emailSocial = Optional.ofNullable(credencial.email())
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .map(valor -> valor.toLowerCase(Locale.ROOT));
        Optional<PerfilSistemaProjetoPorEmailResolvido> contaExistente =
                resolverPerfilSistemaNoProjetoAtual(projeto, emailSocial);
        Map<String, Object> detalhes = new java.util.LinkedHashMap<>();
        detalhes.put("sub", credencial.identificadorExterno());
        detalhes.put("provedor", credencial.provedor());
        detalhes.put("identificadorExterno", credencial.identificadorExterno());
        emailSocial.ifPresent(email -> detalhes.put("email", email));
        if (StringUtils.hasText(credencial.nomeUsuarioExterno())) {
            detalhes.put("nomeUsuarioExterno", credencial.nomeUsuarioExterno());
        }
        if (StringUtils.hasText(credencial.nomeCompleto())) {
            detalhes.put("nomeExibicaoExterno", credencial.nomeCompleto());
        }
        if (StringUtils.hasText(credencial.urlAvatarExterno())) {
            detalhes.put("urlAvatarExterno", credencial.urlAvatarExterno());
        }
        if (contaExistente.isPresent()) {
            detalhes.put("acaoSugerida", "ENTRAR_E_VINCULAR");
            detalhes.put("emailContaExistente", contaExistente.get().emailNormalizado());
            detalhes.put("loginSugerido", contaExistente.get().identificadorPublicoSistemaSugerido());
            return new FluxoPublicoException(
                    HttpStatus.CONFLICT.value(),
                    "social_sem_conta_local",
                    "Ja existe uma conta neste projeto com o mesmo e-mail desta rede social. Deseja entrar e vincular agora?",
                    detalhes
            );
        }
        detalhes.put("acaoSugerida", "ABRIR_CADASTRO");
        return new FluxoPublicoException(
                HttpStatus.CONFLICT.value(),
                "social_sem_conta_local",
                "Esta rede social foi autenticada com sucesso, mas ainda nao esta ligada a uma conta local. Deseja abrir o cadastro com os dados recebidos?",
                detalhes
        );
    }

    private Optional<PerfilSistemaProjetoPorEmailResolvido> resolverPerfilSistemaNoProjetoAtual(
            final ProjetoFluxoPublicoResolvido projeto,
            final Optional<String> emailSocial) {
        if (projeto == null || emailSocial.isEmpty()) {
            return Optional.empty();
        }
        try {
            return localizadorPerfilSistemaProjetoPorEmail.localizar(
                    projeto.clienteEcossistemaId(),
                    emailSocial.get());
        } catch (RuntimeException ignored) {
            return Optional.empty();
        }
    }

    private String normalizarTexto(final String... valores) {
        for (String valor : valores) {
            if (StringUtils.hasText(valor)) {
                return valor.trim();
            }
        }
        return null;
    }

    private void avaliarSegurancaAplicativo(final String operacao,
                                            final String aplicacaoId,
                                            final String plataformaEsperada,
                                            final SegurancaAplicativoApiRequest requisicao,
                                            final String sujeitoAuditoria) {
        SegurancaAplicativoApiRequest dados = Objects.requireNonNull(
                requisicao,
                "requisicao de seguranca do aplicativo é obrigatória");
        avaliacaoSegurancaAplicativoService.avaliar(
                operacao,
                aplicacaoId,
                plataformaEsperada,
                new AvaliacaoSegurancaAplicativoComando(
                        dados.plataforma(),
                        dados.provedorAtestacao(),
                        dados.rootOuJailbreak(),
                        dados.debuggerDetectado(),
                        dados.hookingSuspeito(),
                        dados.tamperSuspeito(),
                        dados.riscoCapturaTela(),
                        dados.assinaturaValida(),
                        dados.identidadeAplicativoValida(),
                        dados.sinaisRisco(),
                        dados.scoreRiscoLocal(),
                        dados.packageName(),
                        dados.bundleIdentifier(),
                        dados.teamIdentifier()),
                sujeitoAuditoria);
    }

    @PostMapping("/recuperacoes-senha")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public RecuperacaoSenhaApiResposta iniciarRecuperacaoSenha(
            @Valid @RequestBody final IniciarRecuperacaoSenhaApiRequest requisicao) {
        RecuperacaoSenhaIniciada recuperacao = recuperacaoSenhaService.iniciar(requisicao.emailPrincipal());
        return new RecuperacaoSenhaApiResposta(
                recuperacao.fluxoId().toString(),
                "Se este e-mail estiver cadastrado, enviaremos um código de verificação."
        );
    }

    @PostMapping("/recuperacoes-senha/{fluxoId}/confirmacoes/email")
    public ConfirmacaoCodigoRecuperacaoSenhaApiResposta confirmarCodigoRecuperacaoSenha(
            @PathVariable final String fluxoId,
            @Valid @RequestBody final ConfirmarCodigoRecuperacaoSenhaApiRequest requisicao) {
        ConfirmacaoCodigoRecuperacaoSenhaRealizada confirmacao =
                recuperacaoSenhaService.confirmarCodigo(parseCadastroId(fluxoId), requisicao.codigo());
        return new ConfirmacaoCodigoRecuperacaoSenhaApiResposta(
                confirmacao.fluxoId().toString(),
                confirmacao.codigoConfirmado(),
                confirmacao.podeDefinirSenha()
        );
    }

    @PostMapping("/recuperacoes-senha/{fluxoId}/confirmacoes/email/reenvio")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void reenviarCodigoRecuperacaoSenha(@PathVariable final String fluxoId) {
        recuperacaoSenhaService.reenviarCodigo(parseCadastroId(fluxoId));
    }

    @PostMapping("/recuperacoes-senha/{fluxoId}/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redefinirSenhaRecuperacaoSenha(
            @PathVariable final String fluxoId,
            @Valid @RequestBody final RedefinirSenhaRecuperacaoApiRequest requisicao) {
        recuperacaoSenhaService.redefinirSenha(
                parseCadastroId(fluxoId),
                requisicao.senha(),
                requisicao.confirmacaoSenha()
        );
    }

    private static void validarRegrasCadastro(final CadastroApiRequest requisicao) {
        if (!Objects.equals(requisicao.senha(), requisicao.confirmacaoSenha())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "A confirmação de senha não confere.");
        }
        if (requisicao.tipoPessoa() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipoPessoa é obrigatório.");
        }
        if (requisicao.tipoPessoa().name().equals("FISICA")) {
            validarFisica(requisicao.sexo(), requisicao.paisNascimento(), requisicao.dataNascimento());
            return;
        }
        if (requisicao.dataNascimento() != null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Pessoa jurídica não deve informar data de nascimento.");
        }
    }

    private List<VinculoSocialConfirmadoCadastro> resolverVinculosSociaisConfirmadosDoCadastro(
            final CadastroApiRequest requisicao) {
        LinkedHashMap<String, VinculoSocialConfirmadoCadastro> vinculos = new LinkedHashMap<>();
        if (requisicao.vinculosSociaisConfirmados() != null) {
            requisicao.vinculosSociaisConfirmados()
                    .forEach(vinculo -> adicionarVinculoSocialConfirmado(vinculos, vinculo));
        }
        return List.copyOf(vinculos.values());
    }

    private void adicionarVinculoSocialConfirmado(
            final Map<String, VinculoSocialConfirmadoCadastro> vinculos,
            final VinculoSocialConfirmadoApiRequest vinculo) {
        if (vinculo == null) {
            return;
        }
        String provedor = normalizarTexto(vinculo.provedor());
        String tokenExterno = normalizarTexto(vinculo.tokenExterno());
        if (!StringUtils.hasText(provedor) || !StringUtils.hasText(tokenExterno)) {
            return;
        }
        CredencialSocialValidada credencial = validadorCredencialSocialNativaService.validar(
                provedor,
                tokenExterno,
                new CredencialSocialDeclarada(
                        normalizarTexto(vinculo.nomeUsuarioExterno()),
                        normalizarTexto(vinculo.nomeCompleto()),
                        normalizarTexto(vinculo.urlAvatarExterno())),
                vinculo.nonceEsperado());
        String identificadorExterno = credencial.identificadorExterno();
        vinculos.put(
                (credencial.provedor() + "::" + identificadorExterno).toLowerCase(Locale.ROOT),
                new VinculoSocialConfirmadoCadastro(
                        credencial.provedor(),
                        identificadorExterno,
                        credencial.nomeUsuarioExterno(),
                        credencial.email(),
                        credencial.nomeCompleto(),
                        credencial.urlAvatarExterno(),
                        Boolean.TRUE.equals(vinculo.avatarPreferido())
                )
        );
    }

    private List<AvatarCadastroConfirmado> resolverAvataresConfirmadosDoCadastro(
            final CadastroApiRequest requisicao) {
        Map<String, AvatarCadastroConfirmado> avatares = new LinkedHashMap<>();
        if (requisicao.avataresCadastroConfirmados() != null) {
            requisicao.avataresCadastroConfirmados()
                    .forEach(avatar -> adicionarAvatarConfirmado(avatares, avatar));
        }
        return List.copyOf(avatares.values());
    }

    private void adicionarAvatarConfirmado(final Map<String, AvatarCadastroConfirmado> avatares,
                                           final AvatarCadastroConfirmadoApiRequest avatar) {
        if (avatar == null) {
            return;
        }
        String origem = normalizarTexto(avatar.origem());
        String urlAvatar = normalizarTexto(avatar.urlAvatar());
        String conteudoBase64 = normalizarTexto(avatar.conteudoBase64());
        if (!StringUtils.hasText(origem)
                || (!StringUtils.hasText(urlAvatar) && !StringUtils.hasText(conteudoBase64))) {
            return;
        }
        String chaveAvatar = StringUtils.hasText(urlAvatar)
                ? urlAvatar
                : "conteudo:" + hashTexto(conteudoBase64);
        avatares.put(
                (origem + "::" + chaveAvatar).toLowerCase(Locale.ROOT),
                new AvatarCadastroConfirmado(
                        origem,
                        urlAvatar,
                        normalizarTexto(avatar.storageKey()),
                        normalizarTexto(avatar.nomeArquivo()),
                        normalizarTexto(avatar.contentType()),
                        avatar.tamanhoBytes(),
                        normalizarTexto(avatar.hashConteudo()),
                        normalizarTexto(avatar.versao()),
                        conteudoBase64,
                        Boolean.TRUE.equals(avatar.preferido())
                )
        );
    }

    private static String hashTexto(final String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 indisponivel no runtime Java.", ex);
        }
    }

    private static void validarFisica(final Object sexo, final String paisNascimento, final LocalDate dataNascimento) {
        if (sexo == null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "sexo é obrigatório para pessoa física.");
        }
        if (paisNascimento == null || paisNascimento.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "paisNascimento é obrigatório para pessoa física."
            );
        }
        if (dataNascimento == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "dataNascimento é obrigatória para pessoa física."
            );
        }
    }

    private static UUID parseCadastroId(final String cadastroId) {
        try {
            return UUID.fromString(Objects.requireNonNull(cadastroId, "cadastroId é obrigatório"));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cadastroId inválido.");
        }
    }

    private FluxoPublicoException mapearErroLoginPublico(final String loginNormalizado,
                                                         final ResponseStatusException exception) {
        String motivo = Objects.requireNonNullElse(exception.getReason(), "").trim();
        if (ERRO_KEYCLOAK_CONTA_DESABILITADA.equalsIgnoreCase(motivo)
                || ERRO_KEYCLOAK_CONTA_INCOMPLETA.equalsIgnoreCase(motivo)) {
            UUID cadastroPendenteId = cadastroContaInternaServico
                    .buscarCadastroPendenteEmailPublico(loginNormalizado)
                    .orElse(null);
            if (cadastroPendenteId != null) {
                return new FluxoPublicoException(
                        HttpStatus.FORBIDDEN.value(),
                        "conta_nao_liberada",
                        "A conta ainda não está liberada para utilizar o aplicativo.",
                        Map.of("cadastroId", cadastroPendenteId.toString())
                );
            }
            if (ERRO_KEYCLOAK_CONTA_INCOMPLETA.equalsIgnoreCase(motivo)) {
                return new FluxoPublicoException(
                        HttpStatus.FORBIDDEN.value(),
                        "conta_incompleta",
                        "A conta nao esta completamente configurada para autenticacao."
                );
            }
            return new FluxoPublicoException(
                    HttpStatus.FORBIDDEN.value(),
                    "conta_desabilitada",
                    "A conta está desabilitada para autenticação."
            );
        }
        if (ERRO_KEYCLOAK_CREDENCIAIS_INVALIDAS.equalsIgnoreCase(motivo)
                || "Credenciais invalidas.".equalsIgnoreCase(motivo)) {
            return new FluxoPublicoException(
                    HttpStatus.UNAUTHORIZED.value(),
                    "credenciais_invalidas",
                    "Credenciais inválidas."
            );
        }
        return new FluxoPublicoException(
                HttpStatus.BAD_GATEWAY.value(),
                "falha_autenticacao",
                "Não foi possível autenticar a sessão agora."
        );
    }

    private static String extrairIp(final HttpServletRequest servletRequest) {
        String forwardedFor = servletRequest.getHeader("X-Forwarded-For");
        if (forwardedFor == null || forwardedFor.isBlank()) {
            return servletRequest.getRemoteAddr();
        }
        return forwardedFor.split(",")[0].trim();
    }

    private record AvatarSessaoPublica(String url, String origem, String versao, OffsetDateTime atualizadoEm) {
        static AvatarSessaoPublica vazio() {
            return new AvatarSessaoPublica(null, null, null, null);
        }
    }
}
