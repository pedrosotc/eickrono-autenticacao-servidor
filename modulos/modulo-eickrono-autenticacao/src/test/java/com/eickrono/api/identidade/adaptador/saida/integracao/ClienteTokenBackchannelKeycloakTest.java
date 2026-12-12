package com.eickrono.api.identidade.adaptador.saida.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.ResourceAccessException;

class ClienteTokenBackchannelKeycloakTest {

    private MockWebServer servidor;

    @BeforeEach
    void setUp() throws IOException {
        servidor = new MockWebServer();
        servidor.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        servidor.shutdown();
    }

    @Test
    @DisplayName("reutiliza o token e remove a barra final da URL base")
    void deveReutilizarTokenEManterUrlSemBarraDuplicada() throws Exception {
        servidor.enqueue(respostaToken("token-cache", null));
        ClienteTokenBackchannelKeycloak cliente = criarCliente("cliente-teste", Duration.ofSeconds(1));

        assertThat(cliente.obterTokenBearer()).isEqualTo("token-cache");
        assertThat(cliente.obterTokenBearer()).isEqualTo("token-cache");

        assertThat(servidor.getRequestCount()).isEqualTo(1);
        RecordedRequest requisicao = servidor.takeRequest();
        assertThat(requisicao.getMethod()).isEqualTo("POST");
        assertThat(requisicao.getPath()).isEqualTo("/realms/realm-teste/protocol/openid-connect/token");
        assertThat(requisicao.getHeader("Content-Type")).contains("application/x-www-form-urlencoded");
        assertThat(requisicao.getBody().readUtf8())
                .contains("grant_type=client_credentials")
                .contains("client_id=cliente-teste")
                .contains("client_secret=segredo-teste");
    }

    @Test
    @DisplayName("renova o token quando entra na janela de trinta segundos")
    void deveRenovarTokenNoInicioDaJanelaAntecipada() {
        servidor.enqueue(respostaToken("token-curto", 30));
        servidor.enqueue(respostaToken("token-renovado", 60));
        ClienteTokenBackchannelKeycloak cliente = criarCliente("cliente-teste", Duration.ofSeconds(1));

        assertThat(cliente.obterTokenBearer()).isEqualTo("token-curto");
        assertThat(cliente.obterTokenBearer()).isEqualTo("token-renovado");
        assertThat(servidor.getRequestCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("mantem cache separado por cliente backchannel")
    void deveManterCacheIndependentePorCliente() throws Exception {
        servidor.enqueue(respostaToken("token-identidade", 300));
        servidor.enqueue(respostaToken("token-perfil", 300));
        ClienteTokenBackchannelKeycloak identidade = criarCliente("cliente-identidade", Duration.ofSeconds(1));
        ClienteTokenBackchannelKeycloak perfil = criarCliente("cliente-perfil", Duration.ofSeconds(1));

        assertThat(identidade.obterTokenBearer()).isEqualTo("token-identidade");
        assertThat(identidade.obterTokenBearer()).isEqualTo("token-identidade");
        assertThat(perfil.obterTokenBearer()).isEqualTo("token-perfil");
        assertThat(perfil.obterTokenBearer()).isEqualTo("token-perfil");

        assertThat(servidor.getRequestCount()).isEqualTo(2);
        assertThat(servidor.takeRequest().getBody().readUtf8()).contains("client_id=cliente-identidade");
        assertThat(servidor.takeRequest().getBody().readUtf8()).contains("client_id=cliente-perfil");
    }

    @Test
    @DisplayName("serializa chamadas concorrentes para obter um unico token")
    void deveCompartilharUmaRequisicaoEntreChamadasConcorrentes() throws Exception {
        servidor.enqueue(respostaToken("token-concorrente", 300)
                .setBodyDelay(100, TimeUnit.MILLISECONDS));
        ClienteTokenBackchannelKeycloak cliente = criarCliente("cliente-teste", Duration.ofSeconds(1));
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(8);
        List<Future<String>> resultados = new ArrayList<>();

        try {
            for (int indice = 0; indice < 8; indice++) {
                resultados.add(executor.submit(() -> {
                    inicio.await();
                    return cliente.obterTokenBearer();
                }));
            }
            inicio.countDown();

            for (Future<String> resultado : resultados) {
                assertThat(resultado.get(3, TimeUnit.SECONDS)).isEqualTo("token-concorrente");
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(servidor.getRequestCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("rejeita tokens ausentes e expiracoes fora do formato valido")
    void deveRejeitarRespostaDeTokenInvalida() {
        ClienteTokenBackchannelKeycloak cliente = criarCliente("cliente-teste", Duration.ofSeconds(1));
        servidor.enqueue(respostaJson("{\"expires_in\":60}"));
        servidor.enqueue(respostaJson("{\"access_token\":\" \",\"expires_in\":60}"));
        servidor.enqueue(respostaJson("{\"access_token\":\"token\",\"expires_in\":\"60\"}"));
        servidor.enqueue(respostaJson("{\"access_token\":\"token\",\"expires_in\":0}"));

        for (int tentativa = 0; tentativa < 4; tentativa++) {
            assertThatThrownBy(cliente::obterTokenBearer)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Falha ao obter access token interno para o backchannel de identidade.");
        }

        assertThat(servidor.getRequestCount()).isEqualTo(4);
    }

    @Test
    @DisplayName("aplica timeout ao aguardar resposta do Keycloak")
    void deveInterromperRespostaQueExcedeTimeout() {
        servidor.enqueue(respostaToken("token-atrasado", 60)
                .setBodyDelay(500, TimeUnit.MILLISECONDS));
        ClienteTokenBackchannelKeycloak cliente = criarCliente("cliente-teste", Duration.ofMillis(100));

        assertThatThrownBy(cliente::obterTokenBearer)
                .isInstanceOf(ResourceAccessException.class);
        assertThat(servidor.getRequestCount()).isEqualTo(1);
    }

    private ClienteTokenBackchannelKeycloak criarCliente(final String clientId, final Duration timeout) {
        String prefixoPropriedades = "integracao.teste.jwt-interno";
        return new ClienteTokenBackchannelKeycloak(
                new RestTemplateBuilder(),
                ClienteTokenBackchannelKeycloak.montarUrlToken(
                        servidor.url("/").toString(),
                        "realm-teste",
                        prefixoPropriedades),
                clientId,
                "segredo-teste",
                timeout,
                prefixoPropriedades,
                "identidade"
        );
    }

    private static MockResponse respostaToken(final String token, final Integer expiresIn) {
        String validade = expiresIn == null ? "" : ",\"expires_in\":" + expiresIn;
        return respostaJson("{\"access_token\":\"" + token + "\"" + validade + "}");
    }

    private static MockResponse respostaJson(final String corpo) {
        return new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(corpo);
    }
}
