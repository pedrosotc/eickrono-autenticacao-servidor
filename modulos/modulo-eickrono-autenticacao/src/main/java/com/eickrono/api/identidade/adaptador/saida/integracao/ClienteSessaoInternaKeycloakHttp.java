package com.eickrono.api.identidade.adaptador.saida.integracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSessaoInternaKeycloak;
import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;
import com.eickrono.api.identidade.aplicacao.porta.saida.AutenticacaoSessaoKeycloakPortaSaida;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.util.Locale;
import java.util.Objects;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

/** Realiza as chamadas HTTP do fluxo de sessão interna ao Keycloak. */
@Component
public final class ClienteSessaoInternaKeycloakHttp implements AutenticacaoSessaoKeycloakPortaSaida {

    private static final String GRANT_TYPE_PASSWORD = "password";
    private static final String GRANT_TYPE_REFRESH_TOKEN = "refresh_token";
    private static final String GRANT_TYPE_TOKEN_EXCHANGE = "urn:ietf:params:oauth:grant-type:token-exchange";
    private static final String TOKEN_TYPE_ACCESS_TOKEN = "urn:ietf:params:oauth:token-type:access_token";
    private static final String TOKEN_TYPE_REFRESH_TOKEN = "urn:ietf:params:oauth:token-type:refresh_token";
    private static final String TOKEN_TYPE_ID_TOKEN = "urn:ietf:params:oauth:token-type:id_token";
    private static final String CAMINHO_TOKEN = "/realms/%s/protocol/openid-connect/token";
    private static final DefaultResponseErrorHandler NO_OP_ERROR_HANDLER = new NoOpResponseErrorHandler();

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ConfiguracaoSessaoInternaKeycloak properties;

    public ClienteSessaoInternaKeycloakHttp(final RestTemplateBuilder restTemplateBuilder,
                                            final ObjectMapper objectMapper,
                                            final ConfiguracaoSessaoInternaKeycloak properties) {
        this.properties = Objects.requireNonNull(properties, "properties é obrigatório");
        this.restTemplate = Objects.requireNonNull(restTemplateBuilder, "restTemplateBuilder é obrigatório")
                .setConnectTimeout(this.properties.getTimeout())
                .setReadTimeout(this.properties.getTimeout())
                .errorHandler(NO_OP_ERROR_HANDLER)
                .build();
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper é obrigatório");
    }

    @Override
    public SessaoInternaAutenticada autenticar(final String login, final String senha) {
        LinkedMultiValueMap<String, String> form = novoFormulario(GRANT_TYPE_PASSWORD);
        form.add("username", Objects.requireNonNull(login, "login é obrigatório"));
        form.add("password", Objects.requireNonNull(senha, "senha é obrigatória"));
        adicionarCredencialOpcional(form);
        adicionarScopeOpcional(form);
        return enviarFormulario(form);
    }

    @Override
    public SessaoInternaAutenticada renovar(final String refreshToken, final String tokenDispositivo) {
        LinkedMultiValueMap<String, String> form = novoFormulario(GRANT_TYPE_REFRESH_TOKEN);
        form.add("refresh_token", Objects.requireNonNull(refreshToken, "refreshToken é obrigatório"));
        adicionarCredencialOpcional(form);
        if (StringUtils.hasText(tokenDispositivo)) {
            form.add("device_token", tokenDispositivo);
        }
        return enviarFormulario(form);
    }

    @Override
    public SessaoInternaAutenticada autenticarSocial(final String provedor, final String tokenExterno) {
        ParametrosTrocaTokenSocial parametros = resolverParametrosTrocaTokenSocial(provedor);
        LinkedMultiValueMap<String, String> form = novoFormulario(GRANT_TYPE_TOKEN_EXCHANGE);
        form.set("client_id", resolverClientIdTokenExchange());
        adicionarClientSecretTokenExchange(form);
        adicionarAudienceTokenExchange(form);
        adicionarScopeTokenExchange(form);
        form.add("requested_token_type", TOKEN_TYPE_REFRESH_TOKEN);
        if (StringUtils.hasText(parametros.issuer())) {
            form.add("subject_issuer", parametros.issuer());
        }
        form.add("subject_token_type", parametros.subjectTokenType());
        form.add("subject_token", Objects.requireNonNull(tokenExterno, "tokenExterno é obrigatório"));
        return enviarFormulario(form);
    }

    private LinkedMultiValueMap<String, String> novoFormulario(final String grantType) {
        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", grantType);
        form.add("client_id", properties.getClientId());
        return form;
    }

    private void adicionarCredencialOpcional(final LinkedMultiValueMap<String, String> form) {
        if (StringUtils.hasText(properties.getClientSecret())) {
            form.add("client_secret", properties.getClientSecret());
        }
    }

    private void adicionarScopeOpcional(final LinkedMultiValueMap<String, String> form) {
        if (StringUtils.hasText(properties.getScope())) {
            form.add("scope", properties.getScope());
        }
    }

    private String resolverClientIdTokenExchange() {
        return StringUtils.hasText(properties.getTokenExchangeClientId())
                ? properties.getTokenExchangeClientId()
                : properties.getClientId();
    }

    private void adicionarClientSecretTokenExchange(final LinkedMultiValueMap<String, String> form) {
        if (StringUtils.hasText(properties.getTokenExchangeClientSecret())) {
            form.add("client_secret", properties.getTokenExchangeClientSecret());
        } else {
            adicionarCredencialOpcional(form);
        }
    }

    private void adicionarAudienceTokenExchange(final LinkedMultiValueMap<String, String> form) {
        String audience = StringUtils.hasText(properties.getTokenExchangeAudience())
                ? properties.getTokenExchangeAudience()
                : properties.getClientId();
        if (StringUtils.hasText(audience)) {
            form.add("audience", audience);
        }
    }

    private void adicionarScopeTokenExchange(final LinkedMultiValueMap<String, String> form) {
        String scope = StringUtils.hasText(properties.getTokenExchangeScope())
                ? properties.getTokenExchangeScope()
                : properties.getScope();
        if (StringUtils.hasText(scope)) {
            form.add("scope", scope);
        }
    }

    private ParametrosTrocaTokenSocial resolverParametrosTrocaTokenSocial(final String provedor) {
        String provedorNormalizado = Objects.requireNonNull(provedor, "provedor é obrigatório")
                .trim()
                .toLowerCase(Locale.ROOT);
        return switch (provedorNormalizado) {
            case "google" -> new ParametrosTrocaTokenSocial("google", TOKEN_TYPE_ACCESS_TOKEN);
            case "apple" -> new ParametrosTrocaTokenSocial("apple", TOKEN_TYPE_ID_TOKEN);
            default -> throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Provedor social não suportado para autenticação nativa."
            );
        };
    }

    private SessaoInternaAutenticada enviarFormulario(final LinkedMultiValueMap<String, String> form) {
        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(properties.getUrlBase() + CAMINHO_TOKEN.formatted(properties.getRealm())),
                HttpMethod.POST,
                new HttpEntity<>(form, cabecalhosFormulario()),
                String.class
        );
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw traduzirErro(response);
        }
        return lerSessaoAutenticada(response.getBody());
    }

    private SessaoInternaAutenticada lerSessaoAutenticada(final String body) {
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(body, "{}"));
            JsonNode accessToken = payload == null ? null : payload.get("access_token");
            JsonNode refreshToken = payload == null ? null : payload.get("refresh_token");
            JsonNode tokenType = payload == null ? null : payload.get("token_type");
            JsonNode expiresIn = payload == null ? null : payload.get("expires_in");
            if (accessToken == null || !accessToken.isTextual() || !StringUtils.hasText(accessToken.asText())
                    || (refreshToken != null && !refreshToken.isNull()
                    && (!refreshToken.isTextual() || !StringUtils.hasText(refreshToken.asText())))
                    || (tokenType != null && !tokenType.isNull()
                    && (!tokenType.isTextual() || !StringUtils.hasText(tokenType.asText())))
                    || expiresIn == null || !expiresIn.isIntegralNumber() || !expiresIn.canConvertToLong()
                    || expiresIn.asLong() <= 0) {
                throw new ResponseStatusException(BAD_GATEWAY, "Resposta inválida do servidor de autorização.");
            }
            return new SessaoInternaAutenticada(
                    true,
                    tokenType == null || tokenType.isNull() ? "Bearer" : tokenType.asText(),
                    accessToken.asText(),
                    refreshToken == null || refreshToken.isNull() ? null : refreshToken.asText(),
                    expiresIn.asLong()
            );
        } catch (JsonProcessingException ex) {
            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "Falha ao interpretar a resposta do servidor de autorizacao.",
                    ex
            );
        }
    }

    private ResponseStatusException traduzirErro(final ResponseEntity<String> response) {
        try {
            JsonNode payload = objectMapper.readTree(Objects.requireNonNullElse(response.getBody(), "{}"));
            String error = payload.path("error").asText("");
            String description = payload.path("error_description").asText("");
            if ("invalid_grant".equals(error) || response.getStatusCode().value() == UNAUTHORIZED.value()) {
                return new ResponseStatusException(
                        UNAUTHORIZED,
                        description.isBlank() ? "Credenciais invalidas." : description
                );
            }
        } catch (JsonProcessingException ignored) {
            return erroAutenticacaoGenerico();
        }
        return erroAutenticacaoGenerico();
    }

    private ResponseStatusException erroAutenticacaoGenerico() {
        return new ResponseStatusException(
                BAD_GATEWAY,
                "Nao foi possivel autenticar a sessao no servidor de autorizacao."
        );
    }

    private static HttpHeaders cabecalhosFormulario() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return headers;
    }

    private static final class NoOpResponseErrorHandler extends DefaultResponseErrorHandler {
        @Override
        public boolean hasError(@NonNull final ClientHttpResponse response) {
            return false;
        }
    }

    private record ParametrosTrocaTokenSocial(String issuer, String subjectTokenType) {
    }
}
