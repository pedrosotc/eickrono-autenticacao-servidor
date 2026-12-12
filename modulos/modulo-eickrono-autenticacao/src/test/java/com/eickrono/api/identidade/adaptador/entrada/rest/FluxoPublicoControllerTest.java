package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorLoginSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LocalizadorPerfilSistemaProjetoPorEmailPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.PreferenciaAvatarProjeto;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.eickrono.api.identidade.aplicacao.excecao.FluxoPublicoException;
import com.eickrono.api.identidade.aplicacao.excecao.RegistroDispositivoException;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialDeclarada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;
import com.eickrono.api.identidade.aplicacao.modelo.DispositivoSessaoRegistrado;
import com.eickrono.api.identidade.aplicacao.modelo.LoginSocialProjetoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.PerfilSistemaProjetoPorEmailResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.modelo.StatusCadastroPublicoResolvido;
import com.eickrono.api.identidade.aplicacao.modelo.VinculoSocialConfirmadoCadastro;
import com.eickrono.api.identidade.aplicacao.resultado.RegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.porta.entrada.AtestarAplicativoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.servico.AutenticacaoSessaoInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.AvaliacaoSegurancaAplicativoService;
import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.RecuperacaoSenhaService;
import com.eickrono.api.identidade.aplicacao.porta.entrada.GerenciarRegistroDispositivoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoLoginSilenciosoService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorContextoAutenticacaoService;
import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarCredencialSocialNativaPortaEntrada;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.AtestacaoOperacaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.CadastroApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.CriarSessaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.CriarSessaoSocialApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.DispositivoSessaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.RenovarSessaoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.SegurancaAplicativoApiRequest;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.SessaoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo.StatusCadastroPublicoApiResposta;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.fluxo.VinculoSocialConfirmadoApiRequest;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.CanalValidacaoTelefoneCadastro;
import com.eickrono.api.identidade.dominio.modelo.TipoPessoaCadastro;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoComprovanteAtestacaoApp;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@ExtendWith(MockitoExtension.class)
class FluxoPublicoControllerTest {

    @Mock
    private CadastroContaInternaServico cadastroContaInternaServico;

    @Mock
    private AtestarAplicativoPortaEntrada atestacaoAppServico;

    @Mock
    private AvaliacaoSegurancaAplicativoService avaliacaoSegurancaAplicativoService;

    @Mock
    private AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico;

    @Mock
    private ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService;

    @Mock
    private LocalizadorLoginSocialProjetoPortaSaida localizadorLoginSocialProjeto;

    @Mock
    private LocalizadorPerfilSistemaProjetoPorEmailPortaSaida localizadorPerfilSistemaProjetoPorEmail;

    @Mock
    private ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico;

    @Mock
    private RecuperacaoSenhaService recuperacaoSenhaService;

    @Mock
    private GerenciarRegistroDispositivoPortaEntrada registroDispositivoService;

    @Mock
    private RegistroDispositivoLoginSilenciosoService registroDispositivoLoginSilenciosoService;

    @Mock
    private TokenDispositivoService tokenDispositivoService;

    @Mock
    private ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService;

    @Mock
    private AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc;

    @Mock
    private JwtDecoder jwtDecoder;

    @Mock
    private HttpServletRequest servletRequest;

    @InjectMocks
    private FluxoPublicoController controller;

    @Test
    void deveConsultarStatusDoCadastroPendente() {
        UUID cadastroId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        when(cadastroContaInternaServico.consultarStatusCadastroPublico(cadastroId))
                .thenReturn(new StatusCadastroPublicoResolvido(
                        cadastroId,
                        "ana@eickrono.com",
                        "+5511999999999",
                        false,
                        false,
                        false,
                        false,
                        "VALIDAR_CONTATOS"
                ));

        StatusCadastroPublicoApiResposta resposta = controller.consultarStatusCadastro(cadastroId.toString());

        assertThat(resposta.cadastroId()).isEqualTo(cadastroId.toString());
        assertThat(resposta.emailPrincipal()).isEqualTo("ana@eickrono.com");
        assertThat(resposta.telefonePrincipal()).isEqualTo("+5511999999999");
        assertThat(resposta.emailConfirmado()).isFalse();
        assertThat(resposta.telefoneConfirmado()).isFalse();
        assertThat(resposta.telefoneObrigatorio()).isFalse();
        assertThat(resposta.liberadoParaLogin()).isFalse();
        assertThat(resposta.proximoPasso()).isEqualTo("VALIDAR_CONTATOS");
    }

    @Test
    void deveAceitarVinculosSociaisConfirmadosSemCriarContextoPendenteAoCriarCadastro() {
        CadastroApiRequest request = novoCadastroApiRequest(
                List.of(
                        new VinculoSocialConfirmadoApiRequest(
                                "google",
                                "token-google-123",
                                null,
                                "cliente.google",
                                "Nome declarado pelo cliente",
                                "https://cdn.test/avatar-declarado.png",
                                true
                        ),
                        new VinculoSocialConfirmadoApiRequest(
                                "apple",
                                "token-apple-456",
                                "nonce-apple-456",
                                "cliente.apple",
                                "Outro nome declarado",
                                "https://cdn.test/outro-avatar.png",
                                false
                        )
                )
        );
        List<VinculoSocialConfirmadoCadastro> vinculosEsperados = List.of(
                new VinculoSocialConfirmadoCadastro(
                        "google",
                        "google-user-123",
                        "ana.google",
                        "ana.social@example.com",
                        "Ana Social",
                        "https://cdn.test/avatar-google.png",
                        true
                ),
                new VinculoSocialConfirmadoCadastro(
                        "apple",
                        "apple-user-456",
                        "ana.apple",
                        null,
                        null,
                        "https://cdn.test/avatar-apple.png",
                        false
                )
        );
        when(validadorCredencialSocialNativaService.validar(
                eq("google"),
                eq("token-google-123"),
                any(CredencialSocialDeclarada.class),
                eq(null)))
                .thenReturn(new CredencialSocialValidada(
                        "google",
                        "google-user-123",
                        "ana.social@example.com",
                        "ana.google",
                        "Ana Social",
                        "https://cdn.test/avatar-google.png"));
        when(validadorCredencialSocialNativaService.validar(
                eq("apple"),
                eq("token-apple-456"),
                any(CredencialSocialDeclarada.class),
                eq("nonce-apple-456")))
                .thenReturn(new CredencialSocialValidada(
                        "apple",
                        "apple-user-456",
                        null,
                        "ana.apple",
                        null,
                        "https://cdn.test/avatar-apple.png"));
        when(servletRequest.getHeader("X-Forwarded-For")).thenReturn(null);
        when(servletRequest.getHeader("User-Agent")).thenReturn("JUnit");
        when(cadastroContaInternaServico.cadastrarPublico(
                TipoPessoaCadastro.FISICA,
                "Ana Souza",
                null,
                "ana.souza",
                SexoPessoaCadastro.FEMININO,
                "BR",
                LocalDate.parse("1994-08-17"),
                "ana@eickrono.com",
                "+5511999999999",
                CanalValidacaoTelefoneCadastro.SMS,
                "SenhaForte123",
                "eickrono-thimisu-app",
                null,
                "JUnit",
                vinculosEsperados,
                List.of()))
                .thenReturn(new com.eickrono.api.identidade.aplicacao.modelo.CadastroInternoRealizado(
                        UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                        "sub-ana",
                        "ana@eickrono.com",
                        true
                ));

        controller.criarCadastro(request, servletRequest);
    }

    private CadastroApiRequest novoCadastroApiRequest(
            final List<VinculoSocialConfirmadoApiRequest> vinculosSociaisConfirmados) {
        return new CadastroApiRequest(
                "eickrono-thimisu-app",
                TipoPessoaCadastro.FISICA,
                "Ana Souza",
                null,
                "ana.souza",
                SexoPessoaCadastro.FEMININO,
                "BR",
                LocalDate.parse("1994-08-17"),
                "ana@eickrono.com",
                "+5511999999999",
                CanalValidacaoTelefoneCadastro.SMS,
                "SenhaForte123",
                "SenhaForte123",
                true,
                true,
                PlataformaAtestacaoApp.IOS,
                vinculosSociaisConfirmados,
                null,
                new AtestacaoOperacaoApiRequest(
                        PlataformaAtestacaoApp.IOS,
                        ProvedorAtestacaoApp.APPLE_APP_ATTEST,
                        TipoComprovanteAtestacaoApp.OBJETO_ASSERCAO,
                        "desafio",
                        "ZGVzYWZpbw==",
                        "Y29tcHJvdmFudGU=",
                        OffsetDateTime.parse("2026-03-26T20:00:00Z"),
                        "chave"
                ),
                new SegurancaAplicativoApiRequest(
                        "IOS",
                        "APPLE_APP_ATTEST",
                        false,
                        false,
                        false,
                        false,
                        false,
                        true,
                        true,
                        List.<String>of(),
                        0,
                        null,
                        "com.eickrono.thimisu",
                        "TEAM123",
                        null
                )
        );
    }

    @Test
    void deveRecomporSessaoLocalNaRenovacaoQuandoNaoHouverTokenDispositivo() {
        RenovarSessaoApiRequest request = new RenovarSessaoApiRequest(
                "refresh-token",
                null,
                "eickrono-thimisu-app",
                new DispositivoSessaoApiRequest(
                        "IOS",
                        "eickrono-thimisu-app",
                        "instalacao-1",
                        "iphone17,1",
                        "apple",
                        "ios",
                        "18.0",
                        "1.0.0"
                )
        );
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-jwt",
                "refresh-token-novo",
                1800L
        );
        Jwt jwtSessaoCentral = Jwt.withTokenValue("access-jwt")
                .header("alg", "none")
                .subject("usuario-xyz")
                .claim("email", "teste@eickrono.com")
                .build();
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                123L,
                "usuario-xyz",
                "teste@eickrono.com",
                "Usuario Teste",
                "usuario.teste",
                null,
                "LIBERADO"
        );
        DispositivoSessaoRegistrado dispositivoRegistrado = new DispositivoSessaoRegistrado(
                "device-token",
                OffsetDateTime.parse("2026-05-05T18:00:00Z")
        );
        when(autenticacaoSessaoInternaServico.renovar("refresh-token", null)).thenReturn(sessao);
        when(jwtDecoder.decode("access-jwt")).thenReturn(jwtSessaoCentral);
        when(resolvedorContextoAutenticacaoService.buscarPorSubPublico("usuario-xyz"))
                .thenReturn(Optional.of(contexto));
        when(registroDispositivoLoginSilenciosoService.registrar(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenReturn(dispositivoRegistrado);

        SessaoApiResposta resposta = controller.renovarSessao(request);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.accessToken()).isEqualTo("access-jwt");
        assertThat(resposta.refreshToken()).isEqualTo("refresh-token-novo");
        assertThat(resposta.tokenDispositivo()).isEqualTo("device-token");
        assertThat(resposta.tokenDispositivoExpiraEm()).isEqualTo(OffsetDateTime.parse("2026-05-05T18:00:00Z"));
        assertThat(resposta.statusPerfilSistema()).isEqualTo("LIBERADO");
        assertThat(resposta.emailPrincipal()).isEqualTo("teste@eickrono.com");
        assertThat(resposta.usuario()).isEqualTo("usuario.teste");
        assertThat(resposta.podeOferecerBiometria()).isTrue();
    }

    @Test
    void devePreservarContextoDaSessaoNaRenovacaoQuandoTokenDispositivoJaForInformado() {
        RenovarSessaoApiRequest request = new RenovarSessaoApiRequest(
                "refresh-token",
                "device-token-atual",
                null,
                null
        );
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-jwt",
                "refresh-token-novo",
                1800L
        );
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                123L,
                "usuario-xyz",
                "teste@eickrono.com",
                "Usuario Teste",
                null,
                "PENDENTE_LIBERACAO_PRODUTO"
        );
        when(autenticacaoSessaoInternaServico.renovar("refresh-token", "device-token-atual")).thenReturn(sessao);
        when(tokenDispositivoService.renovarExpiracaoTokenAtivoSemUsuario("device-token-atual"))
                .thenReturn(Optional.of(new TokenDispositivoService.TokenDispositivoValidado(
                        "usuario-xyz",
                        OffsetDateTime.parse("2026-05-05T18:00:00Z")
                )));
        when(resolvedorContextoAutenticacaoService.buscarPorSubPublico("usuario-xyz"))
                .thenReturn(Optional.of(contexto));

        SessaoApiResposta resposta = controller.renovarSessao(request);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.tokenDispositivo()).isEqualTo("device-token-atual");
        assertThat(resposta.tokenDispositivoExpiraEm()).isEqualTo(OffsetDateTime.parse("2026-05-05T18:00:00Z"));
        assertThat(resposta.statusPerfilSistema()).isEqualTo("PENDENTE_LIBERACAO_PRODUTO");
        assertThat(resposta.emailPrincipal()).isEqualTo("teste@eickrono.com");
        verifyNoInteractions(jwtDecoder);
        verifyNoInteractions(registroDispositivoLoginSilenciosoService);
    }

    @Test
    void devePropagarDispositivoNaoLiberadoNaRenovacaoQuandoBootstrapNaoConseguirRecomporSessao() {
        RenovarSessaoApiRequest request = new RenovarSessaoApiRequest(
                "refresh-token",
                null,
                "eickrono-thimisu-app",
                new DispositivoSessaoApiRequest(
                        "IOS",
                        "eickrono-thimisu-app",
                        "instalacao-1",
                        "iphone17,1",
                        "apple",
                        "ios",
                        "18.0",
                        "1.0.0"
                )
        );
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-jwt",
                "refresh-token-novo",
                1800L
        );
        Jwt jwtSessaoCentral = Jwt.withTokenValue("access-jwt")
                .header("alg", "none")
                .subject("usuario-xyz")
                .claim("email", "teste@eickrono.com")
                .build();
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                123L,
                "usuario-xyz",
                "teste@eickrono.com",
                "Usuario Teste",
                null,
                "LIBERADO"
        );
        when(autenticacaoSessaoInternaServico.renovar("refresh-token", null)).thenReturn(sessao);
        when(jwtDecoder.decode("access-jwt")).thenReturn(jwtSessaoCentral);
        when(resolvedorContextoAutenticacaoService.buscarPorSubPublico("usuario-xyz"))
                .thenReturn(Optional.of(contexto));
        when(registroDispositivoLoginSilenciosoService.registrar(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenThrow(new FluxoPublicoException(
                        org.springframework.http.HttpStatus.LOCKED.value(),
                        "dispositivo_nao_liberado",
                        "Este dispositivo não está liberado para uso com a conta."
                ));
        when(registroDispositivoService.solicitarRegistroParaSessao(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenReturn(new RegistroDispositivoResultado(
                        UUID.fromString("11111111-1111-1111-1111-111111111111"),
                        OffsetDateTime.parse("2026-05-05T18:15:00Z"),
                        StatusRegistroDispositivo.PENDENTE,
                        java.util.List.of(CanalVerificacao.EMAIL)
                ));

        SessaoApiResposta resposta = controller.renovarSessao(request);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.tokenDispositivo()).isNull();
        assertThat(resposta.registroDispositivoId())
                .isEqualTo(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        assertThat(resposta.registroDispositivoExpiraEm())
                .isEqualTo(OffsetDateTime.parse("2026-05-05T18:15:00Z"));
        assertThat(resposta.statusRegistroDispositivo()).isEqualTo(StatusRegistroDispositivo.PENDENTE.name());
        assertThat(resposta.canaisConfirmacao()).containsExactly(CanalVerificacao.EMAIL.name());
        assertThat(resposta.podeOferecerBiometria()).isFalse();
        assertThat(resposta.podeOferecerVinculacaoSocial()).isFalse();
    }

    @Test
    void deveConcluirSessaoLocalNoLoginSocialQuandoPerfilLocalExistir() {
        CriarSessaoSocialApiRequest request = criarSessaoSocialRequest();
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-social",
                "refresh-social",
                1800L
        );
        Jwt jwtSessaoCentral = Jwt.withTokenValue("access-social")
                .header("alg", "none")
                .subject("usuario-social")
                .claim("email", "social@eickrono.com")
                .build();
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                87L,
                "usuario-social",
                "social@eickrono.com",
                "Usuario Social",
                "usuario.social",
                null,
                "LIBERADO"
        );
        ProjetoFluxoPublicoResolvido projeto = new ProjetoFluxoPublicoResolvido(
                77L,
                "THIMISU",
                "Thimisu",
                "APP",
                "Thimisu",
                "MOBILE",
                false
        );
        DispositivoSessaoRegistrado dispositivoRegistrado = new DispositivoSessaoRegistrado(
                "device-social",
                OffsetDateTime.parse("2026-05-05T19:00:00Z")
        );
        when(validadorCredencialSocialNativaService.validar(
                eq("google"),
                eq("google-token"),
                any(CredencialSocialDeclarada.class),
                anyString()
        )).thenReturn(credencialGoogleValidada());
        when(resolvedorProjetoFluxoPublico.resolverAtivo("eickrono-thimisu-app")).thenReturn(projeto);
        when(localizadorLoginSocialProjeto.localizar(77L, "google", "google-sub-123"))
                .thenReturn(Optional.of(new LoginSocialProjetoResolvido(
                        UUID.fromString("81818181-8181-8181-8181-818181818181"),
                        "usuario-social"
                )));
        when(autenticacaoSessaoInternaServico.autenticarSocial("google", "google-token")).thenReturn(sessao);
        when(jwtDecoder.decode("access-social")).thenReturn(jwtSessaoCentral);
        when(resolvedorContextoAutenticacaoService.buscarPorSubPublico("usuario-social"))
                .thenReturn(Optional.of(contexto));
        when(avatarSocialProjetoJdbc.buscarPreferencia("usuario-social", 77L))
                .thenReturn(new PreferenciaAvatarProjeto(
                        "SOCIAL",
                        "https://cdn.eickrono.test/google.png",
                        "google",
                        "avatar-v-google",
                        OffsetDateTime.parse("2026-05-05T18:30:00Z")
                ));
        when(registroDispositivoLoginSilenciosoService.registrar(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenReturn(dispositivoRegistrado);
        SessaoApiResposta resposta = controller.criarSessaoSocial(request, servletRequest);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.accessToken()).isEqualTo("access-social");
        assertThat(resposta.refreshToken()).isEqualTo("refresh-social");
        assertThat(resposta.tokenDispositivo()).isEqualTo("device-social");
        assertThat(resposta.statusPerfilSistema()).isEqualTo("LIBERADO");
        assertThat(resposta.emailPrincipal()).isEqualTo("social@eickrono.com");
        assertThat(resposta.usuario()).isEqualTo("usuario.social");
        assertThat(resposta.avatarPreferidoUrl()).isEqualTo("https://cdn.eickrono.test/google.png");
        assertThat(resposta.avatarPreferidoOrigem()).isEqualTo("GOOGLE");
        assertThat(resposta.avatarPreferidoVersao()).isEqualTo("avatar-v-google");
        assertThat(resposta.avatarPreferidoAtualizadoEm()).isEqualTo(OffsetDateTime.parse("2026-05-05T18:30:00Z"));
        assertThat(resposta.podeOferecerBiometria()).isTrue();
    }

    @Test
    void devePropagarDispositivoNaoLiberadoNoLoginSocialQuandoSessaoLocalNaoPuderSerConcluida() {
        CriarSessaoSocialApiRequest request = criarSessaoSocialRequest();
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-social",
                "refresh-social",
                1800L
        );
        Jwt jwtSessaoCentral = Jwt.withTokenValue("access-social")
                .header("alg", "none")
                .subject("usuario-social")
                .claim("email", "social@eickrono.com")
                .build();
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                87L,
                "usuario-social",
                "social@eickrono.com",
                "Usuario Social",
                null,
                "LIBERADO"
        );
        ProjetoFluxoPublicoResolvido projeto = new ProjetoFluxoPublicoResolvido(
                77L,
                "THIMISU",
                "Thimisu",
                "APP",
                "Thimisu",
                "MOBILE",
                false
        );
        when(validadorCredencialSocialNativaService.validar(
                eq("google"),
                eq("google-token"),
                any(CredencialSocialDeclarada.class),
                anyString()
        )).thenReturn(credencialGoogleValidada());
        when(resolvedorProjetoFluxoPublico.resolverAtivo("eickrono-thimisu-app")).thenReturn(projeto);
        when(localizadorLoginSocialProjeto.localizar(77L, "google", "google-sub-123"))
                .thenReturn(Optional.of(new LoginSocialProjetoResolvido(
                        UUID.fromString("81818181-8181-8181-8181-818181818181"),
                        "usuario-social"
                )));
        when(autenticacaoSessaoInternaServico.autenticarSocial("google", "google-token")).thenReturn(sessao);
        when(jwtDecoder.decode("access-social")).thenReturn(jwtSessaoCentral);
        when(resolvedorContextoAutenticacaoService.buscarPorSubPublico("usuario-social"))
                .thenReturn(Optional.of(contexto));
        when(registroDispositivoLoginSilenciosoService.registrar(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenThrow(new FluxoPublicoException(
                        org.springframework.http.HttpStatus.LOCKED.value(),
                        "dispositivo_nao_liberado",
                        "Este dispositivo não está liberado para uso com a conta."
                ));
        when(registroDispositivoService.solicitarRegistroParaSessao(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenReturn(new RegistroDispositivoResultado(
                        UUID.fromString("22222222-2222-2222-2222-222222222222"),
                        OffsetDateTime.parse("2026-05-05T19:15:00Z"),
                        StatusRegistroDispositivo.PENDENTE,
                        java.util.List.of(CanalVerificacao.EMAIL)
                ));
        SessaoApiResposta resposta = controller.criarSessaoSocial(request, servletRequest);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.tokenDispositivo()).isNull();
        assertThat(resposta.registroDispositivoId())
                .isEqualTo(UUID.fromString("22222222-2222-2222-2222-222222222222"));
        assertThat(resposta.statusRegistroDispositivo()).isEqualTo(StatusRegistroDispositivo.PENDENTE.name());
        assertThat(resposta.canaisConfirmacao()).containsExactly(CanalVerificacao.EMAIL.name());
        assertThat(resposta.podeOferecerBiometria()).isFalse();
        assertThat(resposta.podeOferecerVinculacaoSocial()).isFalse();
    }

    @Test
    void deveAbrirRegistroInterativoNoLoginPorSenhaQuandoSessaoLocalNaoPuderSerConcluida() {
        CriarSessaoApiRequest request = new CriarSessaoApiRequest(
                "eickrono-thimisu-app",
                "teste@eickrono.com",
                "Senha#123",
                new DispositivoSessaoApiRequest(
                        "IOS",
                        "eickrono-thimisu-app",
                        "instalacao-login",
                        "iphone17,1",
                        "apple",
                        "ios",
                        "18.0",
                        "1.0.0"
                ),
                new AtestacaoOperacaoApiRequest(
                        PlataformaAtestacaoApp.IOS,
                        ProvedorAtestacaoApp.APPLE_APP_ATTEST,
                        TipoComprovanteAtestacaoApp.OBJETO_ATESTACAO,
                        "desafio",
                        "ZGVzYWZpbw==",
                        "dG9rZW0=",
                        OffsetDateTime.parse("2026-05-05T18:00:00Z"),
                        null
                ),
                new SegurancaAplicativoApiRequest(
                        "IOS",
                        "APPLE_APP_ATTEST",
                        false,
                        false,
                        false,
                        false,
                        false,
                        true,
                        true,
                        java.util.List.of(),
                        0,
                        "store.eickrono.thimisu",
                        null,
                        null,
                        null
                )
        );
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-login",
                "refresh-login",
                1800L
        );
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                123L,
                "usuario-xyz",
                "teste@eickrono.com",
                "Usuario Teste",
                null,
                "LIBERADO"
        );
        when(autenticacaoSessaoInternaServico.autenticar("teste@eickrono.com", "Senha#123")).thenReturn(sessao);
        when(resolvedorContextoAutenticacaoService.buscarPorEmailPublico("teste@eickrono.com"))
                .thenReturn(Optional.of(contexto));
        when(registroDispositivoLoginSilenciosoService.registrar(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenThrow(new RegistroDispositivoException(
                        RegistroDispositivoException.Tipo.DISPOSITIVO_NAO_LIBERADO,
                        "Este dispositivo não está liberado para uso com a conta."
                ));
        when(registroDispositivoService.solicitarRegistroParaSessao(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenReturn(new RegistroDispositivoResultado(
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        OffsetDateTime.parse("2026-05-05T18:20:00Z"),
                        StatusRegistroDispositivo.PENDENTE,
                        java.util.List.of(CanalVerificacao.EMAIL)
                ));

        SessaoApiResposta resposta = controller.criarSessao(request, servletRequest);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.accessToken()).isEqualTo("access-login");
        assertThat(resposta.refreshToken()).isEqualTo("refresh-login");
        assertThat(resposta.tokenDispositivo()).isNull();
        assertThat(resposta.registroDispositivoId())
                .isEqualTo(UUID.fromString("33333333-3333-3333-3333-333333333333"));
        assertThat(resposta.statusRegistroDispositivo()).isEqualTo(StatusRegistroDispositivo.PENDENTE.name());
        assertThat(resposta.canaisConfirmacao()).containsExactly(CanalVerificacao.EMAIL.name());
        assertThat(resposta.podeOferecerBiometria()).isFalse();
        assertThat(resposta.podeOferecerVinculacaoSocial()).isFalse();
    }

    @Test
    void deveResolverIdentificadorPublicoParaEmailAntesDoLoginPorSenha() {
        CriarSessaoApiRequest request = new CriarSessaoApiRequest(
                "eickrono-thimisu-app",
                "pedroso_tc",
                "Senha#123",
                new DispositivoSessaoApiRequest(
                        "IOS",
                        "eickrono-thimisu-app",
                        "instalacao-login",
                        "iphone17,1",
                        "apple",
                        "ios",
                        "18.0",
                        "1.0.0"
                ),
                new AtestacaoOperacaoApiRequest(
                        PlataformaAtestacaoApp.IOS,
                        ProvedorAtestacaoApp.APPLE_APP_ATTEST,
                        TipoComprovanteAtestacaoApp.OBJETO_ATESTACAO,
                        "desafio",
                        "ZGVzYWZpbw==",
                        "dG9rZW0=",
                        OffsetDateTime.parse("2026-05-05T18:00:00Z"),
                        null
                ),
                new SegurancaAplicativoApiRequest(
                        "IOS",
                        "APPLE_APP_ATTEST",
                        false,
                        false,
                        false,
                        false,
                        false,
                        true,
                        true,
                        java.util.List.of(),
                        0,
                        "store.eickrono.thimisu",
                        null,
                        null,
                        null
                )
        );
        ProjetoFluxoPublicoResolvido projeto = new ProjetoFluxoPublicoResolvido(
                1L,
                "eickrono-thimisu-app",
                "Thimisu",
                "APP",
                "Thimisu",
                "MOBILE",
                false
        );
        SessaoInternaAutenticada sessao = new SessaoInternaAutenticada(
                true,
                "Bearer",
                "access-login",
                "refresh-login",
                1800L
        );
        ContextoPessoaPerfilSistema contexto = new ContextoPessoaPerfilSistema(
                123L,
                "usuario-xyz",
                "pedroso_tc@hotmail.com",
                "Pedro",
                "pedroso_tc",
                "perfil-001",
                "LIBERADO"
        );
        when(resolvedorProjetoFluxoPublico.resolverAtivo("eickrono-thimisu-app")).thenReturn(projeto);
        when(localizadorPerfilSistemaProjetoPorEmail.localizarPorIdentificadorPublico(1L, "pedroso_tc"))
                .thenReturn(Optional.of(new PerfilSistemaProjetoPorEmailResolvido(
                        UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                        "pedroso_tc@hotmail.com",
                        "pedroso_tc"
                )));
        when(autenticacaoSessaoInternaServico.autenticar("pedroso_tc@hotmail.com", "Senha#123"))
                .thenReturn(sessao);
        when(resolvedorContextoAutenticacaoService.buscarPorEmailPublico("pedroso_tc@hotmail.com"))
                .thenReturn(Optional.of(contexto));
        when(registroDispositivoLoginSilenciosoService.registrar(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenThrow(new FluxoPublicoException(
                        org.springframework.http.HttpStatus.LOCKED.value(),
                        "dispositivo_nao_liberado",
                        "Este dispositivo não está liberado para uso com a conta."
                ));
        when(registroDispositivoService.solicitarRegistroParaSessao(contexto, MapeadorResultadosRest.paraComando(request.dispositivo())))
                .thenReturn(new RegistroDispositivoResultado(
                        UUID.fromString("33333333-3333-3333-3333-333333333333"),
                        OffsetDateTime.parse("2026-05-05T18:20:00Z"),
                        StatusRegistroDispositivo.PENDENTE,
                        java.util.List.of(CanalVerificacao.EMAIL)
                ));

        SessaoApiResposta resposta = controller.criarSessao(request, servletRequest);

        assertThat(resposta.autenticado()).isTrue();
        assertThat(resposta.emailPrincipal()).isEqualTo("pedroso_tc@hotmail.com");
        assertThat(resposta.usuario()).isEqualTo("pedroso_tc");
        verify(autenticacaoSessaoInternaServico).autenticar("pedroso_tc@hotmail.com", "Senha#123");
        verify(resolvedorContextoAutenticacaoService).buscarPorEmailPublico("pedroso_tc@hotmail.com");
    }

    @Test
    void deveRetornarSocialSemContaLocalComEntrarEVincularNoLoginSocialQuandoContaLocalExistirPorEmail() {
        CriarSessaoSocialApiRequest request = criarSessaoSocialRequest();
        ProjetoFluxoPublicoResolvido projeto = new ProjetoFluxoPublicoResolvido(
                1L,
                "eickrono-thimisu-app",
                "Thimisu",
                "APP",
                "Thimisu",
                "MOBILE",
                false
        );
        when(validadorCredencialSocialNativaService.validar(
                eq("google"),
                eq("google-token"),
                any(CredencialSocialDeclarada.class),
                anyString()
        )).thenReturn(credencialGoogleValidada());
        when(resolvedorProjetoFluxoPublico.resolverAtivo("eickrono-thimisu-app")).thenReturn(projeto);
        when(localizadorLoginSocialProjeto.localizar(1L, "google", "google-sub-123"))
                .thenReturn(Optional.empty());
        when(localizadorPerfilSistemaProjetoPorEmail.localizar(1L, "social@eickrono.com"))
                .thenReturn(Optional.of(new PerfilSistemaProjetoPorEmailResolvido(
                        UUID.fromString("92929292-9292-9292-9292-929292929292"),
                        "social@eickrono.com",
                        "pedrosotc"
                )));
        assertThatThrownBy(() -> controller.criarSessaoSocial(request, servletRequest))
                .isInstanceOf(FluxoPublicoException.class)
                .satisfies(excecao -> {
                    FluxoPublicoException erro = (FluxoPublicoException) excecao;
                    assertThat(erro.getCodigo()).isEqualTo("social_sem_conta_local");
                    assertThat(erro.getDetalhes())
                            .containsEntry("acaoSugerida", "ENTRAR_E_VINCULAR")
                            .containsEntry("loginSugerido", "pedrosotc")
                            .containsEntry("emailContaExistente", "social@eickrono.com")
                            .containsEntry("provedor", "google")
                            .containsEntry("identificadorExterno", "google-sub-123")
                            .containsEntry("nomeExibicaoExterno", "Social User")
                            .containsEntry("urlAvatarExterno", "https://cdn.eickrono.store/avatar-social.png");
                });
        verifyNoInteractions(autenticacaoSessaoInternaServico);
        verifyNoInteractions(jwtDecoder);
    }

    @Test
    void deveRetornarSocialSemContaLocalComAbrirCadastroSemTokenExchangeQuandoNaoExistirContaPorEmail() {
        CriarSessaoSocialApiRequest request = criarSessaoSocialRequest();
        ProjetoFluxoPublicoResolvido projeto = new ProjetoFluxoPublicoResolvido(
                1L,
                "eickrono-thimisu-app",
                "Thimisu",
                "APP",
                "Thimisu",
                "MOBILE",
                false
        );
        when(validadorCredencialSocialNativaService.validar(
                eq("google"),
                eq("google-token"),
                any(CredencialSocialDeclarada.class),
                anyString()
        )).thenReturn(credencialGoogleValidada());
        when(resolvedorProjetoFluxoPublico.resolverAtivo("eickrono-thimisu-app")).thenReturn(projeto);
        when(localizadorLoginSocialProjeto.localizar(1L, "google", "google-sub-123"))
                .thenReturn(Optional.empty());
        when(localizadorPerfilSistemaProjetoPorEmail.localizar(1L, "social@eickrono.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.criarSessaoSocial(request, servletRequest))
                .isInstanceOf(FluxoPublicoException.class)
                .satisfies(excecao -> {
                    FluxoPublicoException erro = (FluxoPublicoException) excecao;
                    assertThat(erro.getCodigo()).isEqualTo("social_sem_conta_local");
                    assertThat(erro.getDetalhes())
                            .containsEntry("acaoSugerida", "ABRIR_CADASTRO")
                            .containsEntry("provedor", "google")
                            .containsEntry("identificadorExterno", "google-sub-123")
                            .containsEntry("nomeExibicaoExterno", "Social User")
                            .containsEntry("urlAvatarExterno", "https://cdn.eickrono.store/avatar-social.png");
                });
        verifyNoInteractions(autenticacaoSessaoInternaServico);
        verifyNoInteractions(jwtDecoder);
    }

    private CriarSessaoSocialApiRequest criarSessaoSocialRequest() {
        return new CriarSessaoSocialApiRequest(
                "eickrono-thimisu-app",
                "google",
                "google-token",
                "social.user",
                "Social User",
                "https://cdn.eickrono.store/avatar-social.png",
                new DispositivoSessaoApiRequest(
                        "ANDROID",
                        null,
                        "instalacao-social",
                        "pixel",
                        "google",
                        "android",
                        "15",
                        "1.0.0"
                ),
                new AtestacaoOperacaoApiRequest(
                        PlataformaAtestacaoApp.ANDROID,
                        ProvedorAtestacaoApp.GOOGLE_PLAY_INTEGRITY,
                        TipoComprovanteAtestacaoApp.TOKEN_INTEGRIDADE,
                        "desafio",
                        "ZGVzYWZpbw==",
                        "dG9rZW0=",
                        OffsetDateTime.parse("2026-05-05T18:00:00Z"),
                        null
                ),
                new SegurancaAplicativoApiRequest(
                        "ANDROID",
                        "GOOGLE_PLAY_INTEGRITY",
                        false,
                        false,
                        false,
                        false,
                        false,
                        true,
                        true,
                        java.util.List.of(),
                        0,
                        "store.eickrono.thimisu",
                        null,
                        null,
                        null
                )
        );
    }

    private CredencialSocialValidada credencialGoogleValidada() {
        return new CredencialSocialValidada(
                "google",
                "google-sub-123",
                "social@eickrono.com",
                "social.user",
                "Social User",
                "https://cdn.eickrono.store/avatar-social.png"
        );
    }
}
