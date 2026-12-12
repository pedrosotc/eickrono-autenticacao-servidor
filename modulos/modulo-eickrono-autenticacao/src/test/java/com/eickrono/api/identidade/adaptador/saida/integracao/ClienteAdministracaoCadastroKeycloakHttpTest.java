package com.eickrono.api.identidade.adaptador.saida.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Objects;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

class ClienteAdministracaoCadastroKeycloakHttpTest {

    private static final String URL_BASE = "http://keycloak.test";
    private static final String URL_TOKEN = URL_BASE + "/realms/eickrono/protocol/openid-connect/token";
    private static final String URL_USUARIOS = URL_BASE + "/admin/realms/eickrono/users";
    private static final String ID_USUARIO = "sub-ana";
    private static final String URL_USUARIO = URL_USUARIOS + "/" + ID_USUARIO;

    private final CadastroInternoKeycloakProperties properties = new CadastroInternoKeycloakProperties();

    private ClienteAdministracaoCadastroKeycloakHttp cliente;
    private MockRestServiceServer servidor;

    @BeforeEach
    void setUp() {
        properties.setUrlBase(URL_BASE);
        properties.setAdminRealm("eickrono");
        properties.setRealm("eickrono");
        properties.setClientId("eickrono-autenticacao-admin");
        properties.setClientSecret("segredo-teste");
        properties.setPasswordPepper("pepper-local");

        cliente = new ClienteAdministracaoCadastroKeycloakHttp(
                new RestTemplateBuilder(),
                new com.fasterxml.jackson.databind.ObjectMapper(),
                properties
        );
        RestTemplate restTemplate = Objects.requireNonNull(
                (RestTemplate) ReflectionTestUtils.getField(cliente, "restTemplate"));
        servidor = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    @DisplayName("preserva status e causa ao falhar o reset de senha e compensar o usuário remoto")
    void preservaStatusECausaNaFalhaDoResetDeSenha() {
        prepararUsuarioPendenteRemoto();
        servidor.expect(requestTo(URL_USUARIO + "/reset-password"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));
        servidor.expect(requestTo(URL_USUARIO))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        assertThatThrownBy(() -> cliente.criarUsuarioPendente("Ana Souza", "ana@eickrono.com", "senha-segura"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(erro -> {
                    ResponseStatusException falhaTraduzida = (ResponseStatusException) erro;
                    assertThat(falhaTraduzida.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
                    assertThat(falhaTraduzida.getReason())
                            .isEqualTo("Não foi possível definir a senha inicial do usuário pendente.");
                    assertThat(falhaTraduzida.getCause())
                            .isInstanceOf(ResponseStatusException.class)
                            .satisfies(causa -> assertThat(causa.getSuppressed()).hasSize(1));
                });

        servidor.verify();
    }

    @Test
    @DisplayName("usa erro interno tipado e conserva a causa quando a derivação da senha falha")
    void traduzFalhaDeDerivacaoParaErroInternoComCausa() {
        properties.setPasswordPepper(" ");
        prepararUsuarioPendenteRemoto();
        servidor.expect(requestTo(URL_USUARIO))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        assertThatThrownBy(() -> cliente.criarUsuarioPendente("Ana Souza", "ana@eickrono.com", "senha-segura"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(erro -> {
                    ResponseStatusException falhaTraduzida = (ResponseStatusException) erro;
                    assertThat(falhaTraduzida.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    assertThat(falhaTraduzida.getCause())
                            .isInstanceOf(IllegalStateException.class)
                            .hasMessage("EICKRONO_PASSWORD_PEPPER é obrigatório para derivar a senha.");
                });

        servidor.verify();
    }

    @Test
    @DisplayName("nega a obtenção de token administrativo quando o segredo do cliente não está configurado")
    void negaTokenAdministrativoSemSegredoDoCliente() {
        properties.setClientSecret(" ");

        assertThatThrownBy(() -> cliente.criarUsuarioPendente("Ana Souza", "ana@eickrono.com", "senha-segura"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Segredo do cliente de administração do Keycloak é obrigatório.");
    }

    private void prepararUsuarioPendenteRemoto() {
        servidor.expect(requestTo(URL_TOKEN))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(Matchers.allOf(
                        Matchers.containsString("grant_type=client_credentials"),
                        Matchers.containsString("client_id=eickrono-autenticacao-admin"),
                        Matchers.containsString("client_secret=segredo-teste"),
                        Matchers.not(Matchers.containsString("username=")),
                        Matchers.not(Matchers.containsString("password=")))))
                .andRespond(withSuccess("""
                        {"access_token":"token-administrador"}
                        """, MediaType.APPLICATION_JSON));
        servidor.expect(requestTo(URL_USUARIOS))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .header("Location", URL_USUARIO));
        servidor.expect(requestTo(URL_USUARIO))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                          "id": "sub-ana",
                          "username": "ana@eickrono.com",
                          "email": "ana@eickrono.com",
                          "enabled": false,
                          "emailVerified": false,
                          "createdTimestamp": 1774513396823
                        }
                        """, MediaType.APPLICATION_JSON));
    }
}
