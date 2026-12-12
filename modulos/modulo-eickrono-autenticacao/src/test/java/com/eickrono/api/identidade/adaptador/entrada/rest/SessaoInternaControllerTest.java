package com.eickrono.api.identidade.adaptador.entrada.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eickrono.api.identidade.aplicacao.modelo.CadastroKeycloakProvisionado;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoIntegracaoInterna;
import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeFederadaKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.AutenticacaoSessaoInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.VinculosSociaisInternosServico;
import com.eickrono.api.identidade.adaptador.entrada.rest.request.sessao.VincularIdentidadeFederadaInternaApiRequest;
import com.eickrono.api.identidade.dominio.modelo.ProvedorVinculoSocial;
import java.util.List;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SessaoInternaControllerTest {

    @Mock
    private AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico;

    @Mock
    private VinculosSociaisInternosServico vinculosSociaisInternosServico;

    private ValidadorChamadaInterna validadorChamadaInterna;

    private SessaoInternaController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ConfiguracaoIntegracaoInterna configuracao = new ConfiguracaoIntegracaoInterna(
                "segredo", "cliente-auth", "thimisu", "autorizacao", List.of());
        validadorChamadaInterna = new ValidadorChamadaInterna(configuracao);
        controller = new SessaoInternaController(
                autenticacaoSessaoInternaServico,
                vinculosSociaisInternosServico,
                configuracao,
                validadorChamadaInterna
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void limparContextoSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveResolverAliasConhecidoAntesDeVincularIdentidade() {
        controller.vincularIdentidadeFederada(
                "segredo",
                jwt(),
                "subject",
                new VincularIdentidadeFederadaInternaApiRequest("google", "id-externo", "usuario")
        );

        verify(vinculosSociaisInternosServico).vincular(
                "subject",
                ProvedorVinculoSocial.GOOGLE,
                "id-externo",
                "usuario"
        );
    }

    @Test
    void deveCriarUsuarioPendentePelaRotaInterna() throws Exception {
        Jwt token = jwt();
        autenticar(token);
        when(autenticacaoSessaoInternaServico.criarUsuarioPendente(
                "Ana Souza",
                "ana.souza",
                "ana@example.com",
                "SenhaSegura123!"
        )).thenReturn(new CadastroKeycloakProvisionado("subject-123", "ana@example.com", "Ana Souza"));

        mockMvc.perform(post("/identidade/sessoes/interna/usuarios/pendentes")
                        .header("X-Eickrono-Internal-Secret", "segredo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "nomeCompleto": "Ana Souza",
                                  "usuarioAutenticacao": "ana.souza",
                                  "emailPrincipal": "ana@example.com",
                                  "senhaPura": "SenhaSegura123!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subjectRemoto").value("subject-123"))
                .andExpect(jsonPath("$.emailPrincipal").value("ana@example.com"))
                .andExpect(jsonPath("$.nomeCompleto").value("Ana Souza"));

        verify(autenticacaoSessaoInternaServico).criarUsuarioPendente(
                "Ana Souza",
                "ana.souza",
                "ana@example.com",
                "SenhaSegura123!"
        );
    }

    @Test
    void rejeitaClienteNaoAutorizadoNaCriacaoDeUsuarioPendente() throws Exception {
        autenticar(jwt("cliente-nao-autorizado"));

        mockMvc.perform(post("/identidade/sessoes/interna/usuarios/pendentes")
                        .header("X-Eickrono-Internal-Secret", "segredo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "nomeCompleto": "Ana Souza",
                                  "usuarioAutenticacao": "ana.souza",
                                  "emailPrincipal": "ana@example.com",
                                  "senhaPura": "SenhaSegura123!"
                                }
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(autenticacaoSessaoInternaServico);
    }

    @Test
    void ativaUsuarioPendentePelaRotaInterna() throws Exception {
        autenticar(jwt());

        mockMvc.perform(post("/identidade/sessoes/interna/usuarios/subject-123/ativacao")
                        .header("X-Eickrono-Internal-Secret", "segredo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "nomeCompleto": "Ana Souza",
                                  "dataNascimento": "1990-01-02"
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(autenticacaoSessaoInternaServico).confirmarEmailEAtivarUsuario(
                "subject-123",
                "Ana Souza",
                LocalDate.of(1990, 1, 2)
        );
    }

    @Test
    void removeUsuarioPendentePelaRotaInterna() throws Exception {
        autenticar(jwt());

        mockMvc.perform(delete("/identidade/sessoes/interna/usuarios/subject-123")
                        .header("X-Eickrono-Internal-Secret", "segredo"))
                .andExpect(status().isNoContent());

        verify(autenticacaoSessaoInternaServico).removerUsuarioPendente("subject-123");
    }

    @Test
    void vinculaListaERemoveIdentidadeFederadaPelasRotasInternas() throws Exception {
        autenticar(jwt());
        when(vinculosSociaisInternosServico.listar("subject-123")).thenReturn(List.of(
                new IdentidadeFederadaKeycloak(ProvedorVinculoSocial.GOOGLE, "google-id", "ana.souza")
        ));

        mockMvc.perform(post("/identidade/sessoes/interna/usuarios/subject-123/identidades-federadas")
                        .header("X-Eickrono-Internal-Secret", "segredo")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "aliasProvedor": "google",
                                  "identificadorExterno": "google-id",
                                  "nomeUsuarioExterno": "ana.souza"
                                }
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/identidade/sessoes/interna/usuarios/subject-123/identidades-federadas")
                        .header("X-Eickrono-Internal-Secret", "segredo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].aliasProvedor").value("google"))
                .andExpect(jsonPath("$[0].identificadorExterno").value("google-id"))
                .andExpect(jsonPath("$[0].nomeUsuarioExterno").value("ana.souza"));

        mockMvc.perform(delete(
                        "/identidade/sessoes/interna/usuarios/subject-123/identidades-federadas/google")
                        .header("X-Eickrono-Internal-Secret", "segredo"))
                .andExpect(status().isNoContent());

        verify(vinculosSociaisInternosServico).vincular(
                "subject-123",
                ProvedorVinculoSocial.GOOGLE,
                "google-id",
                "ana.souza"
        );
        verify(vinculosSociaisInternosServico).listar("subject-123");
        verify(vinculosSociaisInternosServico).remover("subject-123", ProvedorVinculoSocial.GOOGLE);
    }

    @Test
    void deveManterResposta400ParaAliasDesconhecido() {
        assertThatThrownBy(() -> controller.vincularIdentidadeFederada(
                "segredo",
                jwt(),
                "subject",
                new VincularIdentidadeFederadaInternaApiRequest("provedor-invalido", "id-externo", "usuario")
        ))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(exception.getReason()).isEqualTo("Provedor social inválido.");
                });
    }

    private Jwt jwt() {
        return jwt("cliente-auth");
    }

    private Jwt jwt(final String cliente) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(cliente)
                .claim("azp", cliente)
                .build();
    }

    private void autenticar(final Jwt token) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new JwtAuthenticationToken(token));
        SecurityContextHolder.setContext(context);
    }
}
