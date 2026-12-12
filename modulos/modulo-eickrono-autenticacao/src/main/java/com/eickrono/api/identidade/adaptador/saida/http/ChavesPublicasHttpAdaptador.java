package com.eickrono.api.identidade.adaptador.saida.http;

import com.eickrono.api.identidade.aplicacao.porta.saida.ChavesPublicasPortaSaida;
import java.util.Objects;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Adaptador HTTP que carrega e mantém em cache o documento JWKS remoto.
 *
 * <p>Spring, HTTP e cache ficam confinados a esta borda. A aplicação recebe
 * apenas o contrato {@link ChavesPublicasPortaSaida} definido internamente.</p>
 */
@Component
public final class ChavesPublicasHttpAdaptador implements ChavesPublicasPortaSaida {

    private static final String CACHE_JWKS = "jwks-cache";

    private final RestTemplate restTemplate;
    private final String jwkSetUri;
    private final Cache cache;

    /**
     * Cria o adaptador com transporte e configurações fornecidos pelo Spring.
     *
     * @param builder construtor de clientes HTTP configurado pela infraestrutura.
     * @param properties propriedades que contêm a URI remota do JWKS.
     * @param cacheManager gerenciador de cache usado para evitar chamadas repetidas.
     * @throws NullPointerException quando propriedades ou URI obrigatórias forem nulas.
     */
    public ChavesPublicasHttpAdaptador(
            final RestTemplateBuilder builder,
            final OAuth2ResourceServerProperties properties,
            final CacheManager cacheManager) {
        this.restTemplate = Objects.requireNonNull(builder, "O builder HTTP é obrigatório.").build();
        this.jwkSetUri = Objects.requireNonNull(
                Objects.requireNonNull(
                        Objects.requireNonNull(properties, "As propriedades são obrigatórias.").getJwt(),
                        "As propriedades JWT são obrigatórias.")
                        .getJwkSetUri(),
                "A URI do conjunto JWK é obrigatória.");
        this.cache = Objects.requireNonNull(cacheManager, "O gerenciador de cache é obrigatório.")
                .getCache(CACHE_JWKS);
    }

    /**
     * Retorna o JWKS em cache ou carrega sua versão atual do provedor remoto.
     *
     * @return documento JWKS não nulo.
     * @throws IllegalStateException quando a fonte remota devolver corpo nulo.
     */
    @Override
    public String carregarChavesPublicas() {
        if (cache != null) {
            final String emCache = cache.get("jwks", String.class);
            if (emCache != null) {
                return emCache;
            }
        }
        final String resposta = restTemplate.getForObject(jwkSetUri, String.class);
        if (resposta == null) {
            throw new IllegalStateException("A resposta JWKS é obrigatória.");
        }
        if (cache != null) {
            cache.put("jwks", resposta);
        }
        return resposta;
    }
}
