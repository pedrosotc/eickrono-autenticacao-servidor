package com.eickrono.api.identidade.adaptador.saida.http;

import com.eickrono.api.identidade.aplicacao.excecao.CredencialSocialProvedorException;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoCredenciaisSociaisNativas;
import com.eickrono.api.identidade.aplicacao.modelo.TokenAppleDecodificado;
import com.eickrono.api.identidade.aplicacao.porta.saida.CredencialSocialNativaPortaSaida;
import java.net.URI;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** Adaptador dos protocolos HTTP do Google e JWT da Apple. */
@Component
public final class CredencialSocialNativaHttpAdaptador implements CredencialSocialNativaPortaSaida {

    private static final ParameterizedTypeReference<Map<String, Object>> MAPA_RESPOSTA =
            new ParameterizedTypeReference<>() {
            };

    private final RestTemplate restTemplate;
    private final ConfiguracaoCredenciaisSociaisNativas properties;

    public CredencialSocialNativaHttpAdaptador(final RestTemplateBuilder restTemplateBuilder,
                                               final ConfiguracaoCredenciaisSociaisNativas properties) {
        this.properties = Objects.requireNonNull(properties, "properties é obrigatório");
        this.restTemplate = Objects.requireNonNull(restTemplateBuilder, "restTemplateBuilder é obrigatório")
                .setConnectTimeout(this.properties.getTimeout())
                .setReadTimeout(this.properties.getTimeout())
                .build();
    }

    @Override
    public Optional<Map<String, Object>> buscarPerfilGoogle(final String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    URI.create(properties.getGoogle().getUserInfoUrl()),
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    MAPA_RESPOSTA
            );
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return Optional.empty();
            }
            return Optional.of(response.getBody());
        } catch (RestClientException exception) {
            throw new CredencialSocialProvedorException(exception);
        }
    }

    @Override
    public TokenAppleDecodificado decodificarTokenApple(final String identityToken) {
        try {
            Jwt jwt = NimbusJwtDecoder.withJwkSetUri(properties.getApple().getJwkSetUri())
                    .build()
                    .decode(identityToken);
            return new TokenAppleDecodificado(
                    jwt.getSubject(),
                    jwt.getIssuer() == null ? null : jwt.getIssuer().toString(),
                    jwt.getAudience(),
                    jwt.getClaims().get("nonce"),
                    jwt.getClaims().get("email")
            );
        } catch (JwtException exception) {
            throw new CredencialSocialProvedorException(exception);
        }
    }
}
