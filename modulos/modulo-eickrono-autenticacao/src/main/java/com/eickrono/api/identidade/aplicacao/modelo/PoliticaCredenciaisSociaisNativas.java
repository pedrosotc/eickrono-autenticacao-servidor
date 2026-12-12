package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Define os endpoints e as validações aceitas para credenciais sociais nativas.
 *
 * @param timeout prazo máximo das chamadas aos provedores.
 * @param google parâmetros de consulta do provedor Google.
 * @param apple parâmetros de validação do provedor Apple.
 */
public record PoliticaCredenciaisSociaisNativas(
        Duration timeout,
        Google google,
        Apple apple) {

    /**
     * Garante que todos os grupos de configuração foram fornecidos.
     *
     * @param timeout prazo de chamadas remotas.
     * @param google política do Google.
     * @param apple política da Apple.
     */
    public PoliticaCredenciaisSociaisNativas {
        timeout = Objects.requireNonNull(timeout, "timeout é obrigatório");
        google = Objects.requireNonNull(google, "google é obrigatório");
        apple = Objects.requireNonNull(apple, "apple é obrigatório");
    }

    /**
     * Define o endpoint de user info consultado no Google.
     *
     * @param userInfoUrl URL do recurso de perfil Google.
     */
    public record Google(String userInfoUrl) {

        /**
         * Garante que a URL do Google esteja disponível.
         *
         * @param userInfoUrl endpoint de user info.
         */
        public Google {
            userInfoUrl = Objects.requireNonNull(userInfoUrl, "userInfoUrl é obrigatória");
        }
    }

    /**
     * Define o emissor, chaves e audiências aceitos para tokens Apple.
     *
     * @param issuer emissor esperado do token.
     * @param jwkSetUri URL do conjunto de chaves públicas Apple.
     * @param audiences audiências permitidas.
     */
    public record Apple(String issuer, String jwkSetUri, List<String> audiences) {

        /**
         * Copia as audiências e valida os valores obrigatórios.
         *
         * @param issuer emissor esperado.
         * @param jwkSetUri endpoint de chaves públicas.
         * @param audiences audiências permitidas.
         */
        public Apple {
            issuer = Objects.requireNonNull(issuer, "issuer é obrigatório");
            jwkSetUri = Objects.requireNonNull(jwkSetUri, "jwkSetUri é obrigatória");
            audiences = List.copyOf(Objects.requireNonNull(audiences, "audiences são obrigatórias"));
        }
    }
}
