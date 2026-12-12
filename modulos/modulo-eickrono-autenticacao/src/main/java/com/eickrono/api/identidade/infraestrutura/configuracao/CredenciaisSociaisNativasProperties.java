package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoCredenciaisSociaisNativas;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "identidade.social.credenciais")
public record CredenciaisSociaisNativasProperties(Duration timeout, Google google, Apple apple)
        implements ConfiguracaoCredenciaisSociaisNativas {

    private static final Duration TIMEOUT_PADRAO = Duration.ofSeconds(5);

    public CredenciaisSociaisNativasProperties {
        timeout = timeout == null ? TIMEOUT_PADRAO : timeout;
        google = google == null ? new Google(null) : google;
        apple = apple == null ? new Apple(null, null, null) : apple;
    }

    @Override
    public Duration getTimeout() {
        return timeout;
    }

    @Override
    public Google getGoogle() {
        return google;
    }

    @Override
    public Apple getApple() {
        return apple;
    }

    public record Google(String userInfoUrl) implements ConfiguracaoCredenciaisSociaisNativas.Google {

        public Google {
            userInfoUrl = userInfoUrl == null ? "https://www.googleapis.com/oauth2/v3/userinfo" : userInfoUrl;
        }

        @Override
        public String getUserInfoUrl() {
            return userInfoUrl;
        }
    }

    public record Apple(String issuer, String jwkSetUri, List<String> audiences)
            implements ConfiguracaoCredenciaisSociaisNativas.Apple {

        public Apple {
            issuer = issuer == null ? "https://appleid.apple.com" : issuer;
            jwkSetUri = jwkSetUri == null ? "https://appleid.apple.com/auth/keys" : jwkSetUri;
            audiences = audiences == null ? List.of() : List.copyOf(audiences);
        }

        @Override
        public String getIssuer() {
            return issuer;
        }

        @Override
        public String getJwkSetUri() {
            return jwkSetUri;
        }

        @Override
        public List<String> getAudiences() {
            return audiences;
        }
    }
}
