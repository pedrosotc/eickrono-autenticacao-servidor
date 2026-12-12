package com.eickrono.api.identidade.adaptador.saida.integracao;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * Mantem o cache e a renovacao de um token de client credentials para um backchannel Keycloak.
 */
final class ClienteTokenBackchannelKeycloak {

    private static final Duration TIMEOUT_PADRAO = Duration.ofSeconds(5);
    private static final long VALIDADE_TOKEN_PADRAO_SEGUNDOS = 60L;
    private static final Duration ANTECEDENCIA_RENOVACAO = Duration.ofSeconds(30);

    private final RestTemplate restTemplate;
    private final String urlToken;
    private final String clientId;
    private final String clientSecret;
    private final String mensagemFalhaToken;

    private volatile String tokenAtual;
    private volatile Instant tokenExpiraEm;

    ClienteTokenBackchannelKeycloak(final RestTemplateBuilder restTemplateBuilder,
                                    final String urlToken,
                                    final String clientId,
                                    final String clientSecret,
                                    final Duration timeout,
                                    final String prefixoPropriedades,
                                    final String contexto) {
        Duration timeoutEfetivo = Objects.requireNonNullElse(timeout, TIMEOUT_PADRAO);
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(timeoutEfetivo)
                .setReadTimeout(timeoutEfetivo)
                .build();
        this.urlToken = Objects.requireNonNull(urlToken, "urlToken é obrigatório");
        this.clientId = obrigatorio(clientId, prefixoPropriedades + ".client-id");
        this.clientSecret = obrigatorio(clientSecret, prefixoPropriedades + ".client-secret");
        this.mensagemFalhaToken = "Falha ao obter access token interno para o backchannel de "
                + contexto + ".";
    }

    static String montarUrlToken(final String urlBase,
                                 final String realm,
                                 final String prefixoPropriedades) {
        return normalizarUrlBase(urlBase, prefixoPropriedades + ".url-base")
                + "/realms/" + obrigatorio(realm, prefixoPropriedades + ".realm")
                + "/protocol/openid-connect/token";
    }

    String obterTokenBearer() {
        Instant agora = Instant.now();
        if (tokenValido(agora)) {
            return tokenAtual;
        }
        synchronized (this) {
            Instant referencia = Instant.now();
            if (tokenValido(referencia)) {
                return tokenAtual;
            }
            JsonNode payload = restTemplate.postForObject(
                    urlToken,
                    new HttpEntity<>(corpoRequisicao(), cabecalhosFormulario()),
                    JsonNode.class
            );
            if (payload == null) {
                throw new IllegalStateException(mensagemFalhaToken);
            }
            JsonNode accessToken = payload.get("access_token");
            if (accessToken == null || !accessToken.isTextual() || !StringUtils.hasText(accessToken.asText())) {
                throw new IllegalStateException(mensagemFalhaToken);
            }
            JsonNode expiresInNode = payload.get("expires_in");
            long expiresIn = VALIDADE_TOKEN_PADRAO_SEGUNDOS;
            if (expiresInNode != null) {
                if (!expiresInNode.isIntegralNumber() || !expiresInNode.canConvertToLong()) {
                    throw new IllegalStateException(mensagemFalhaToken);
                }
                expiresIn = expiresInNode.asLong();
            }
            if (expiresIn <= 0) {
                throw new IllegalStateException(mensagemFalhaToken);
            }
            Instant instanteExpiracaoToken = Instant.now().plusSeconds(expiresIn);
            this.tokenAtual = accessToken.asText();
            this.tokenExpiraEm = instanteExpiracaoToken;
            return tokenAtual;
        }
    }

    private boolean tokenValido(final Instant referencia) {
        return StringUtils.hasText(tokenAtual)
                && tokenExpiraEm != null
                && referencia.isBefore(tokenExpiraEm.minus(ANTECEDENCIA_RENOVACAO));
    }

    private MultiValueMap<String, String> corpoRequisicao() {
        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        return form;
    }

    private static HttpHeaders cabecalhosFormulario() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return headers;
    }

    private static String normalizarUrlBase(final String urlBase, final String propriedade) {
        String valor = obrigatorio(urlBase, propriedade);
        return valor.endsWith("/") ? valor.substring(0, valor.length() - 1) : valor;
    }

    private static String obrigatorio(final String valor, final String propriedade) {
        String valorNormalizado = valor == null ? "" : valor.trim();
        if (!StringUtils.hasText(valorNormalizado)
                || "CHANGE_ME".equalsIgnoreCase(valorNormalizado)
                || "local-client-secret".equalsIgnoreCase(valorNormalizado)) {
            throw new IllegalStateException(propriedade + " é obrigatório e não pode usar valor de exemplo.");
        }
        return valorNormalizado;
    }
}
