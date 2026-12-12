package com.eickrono.api.identidade.adaptador.saida.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Objects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class ChavesPublicasHttpAdaptadorTest {

    private static final String JWKS_URI = "https://sso.eickrono.dev/realms/dev/protocol/openid-connect/certs";

    private ChavesPublicasHttpAdaptador adaptador;
    private MockRestServiceServer mockServer;

    /**
     * Monta o adaptador HTTP com RestTemplate e cache em memória para controlar as respostas.
     */
    private void inicializarAdaptador() {
        RestTemplateBuilder builder = new RestTemplateBuilder();
        OAuth2ResourceServerProperties properties = new OAuth2ResourceServerProperties();
        properties.getJwt().setJwkSetUri(JWKS_URI);
        CacheManager cacheManager = new ConcurrentMapCacheManager("jwks-cache");

        adaptador = new ChavesPublicasHttpAdaptador(builder, properties, cacheManager);
        RestTemplate restTemplate = Objects.requireNonNull(
                (RestTemplate) ReflectionTestUtils.getField(adaptador, "restTemplate"));
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    /**
     * Valida a primeira chamada ao endpoint remoto quando o cache ainda está vazio.
     * Esperamos que a URI configurada seja chamada e o corpo retornado seja propagado.
     */
    @Test
    @DisplayName("deve buscar JWKS remotamente quando cache estiver vazio")
    void deveBuscarRemotamenteQuandoCacheVazio() {
        inicializarAdaptador();
        mockServer.expect(requestTo(JWKS_URI))
                .andRespond(withSuccess("{\"keys\":[]}", MediaType.APPLICATION_JSON));

        String resposta = adaptador.carregarChavesPublicas();

        assertThat(resposta).isEqualTo("{\"keys\":[]}");
        mockServer.verify();
    }

    /**
     * Após a primeira consulta, o valor deve ficar armazenado e ser reutilizado sem novo request.
     */
    @Test
    @DisplayName("deve reutilizar valor armazenado em cache")
    void deveUsarCacheQuandoDisponivel() {
        inicializarAdaptador();
        mockServer.expect(requestTo(JWKS_URI))
                .andRespond(withSuccess("{\"keys\":[1]}", MediaType.APPLICATION_JSON));

        String primeira = adaptador.carregarChavesPublicas();
        assertThat(primeira).isEqualTo("{\"keys\":[1]}");
        mockServer.verify();

        String segunda = adaptador.carregarChavesPublicas();
        assertThat(segunda).isEqualTo("{\"keys\":[1]}");
    }
}
