package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.Duration;
import java.util.Objects;

/**
 * Agrupa os parâmetros necessários para negociar sessões internas com o Keycloak.
 *
 * @param urlBase endereço base do servidor de autorização.
 * @param realm realm que emite os tokens.
 * @param clientId cliente padrão de autenticação.
 * @param clientSecret segredo do cliente padrão.
 * @param scope escopo solicitado na autenticação padrão.
 * @param tokenExchangeClientId cliente usado na troca de token.
 * @param tokenExchangeClientSecret segredo usado na troca de token.
 * @param tokenExchangeAudience audiência solicitada na troca.
 * @param tokenExchangeScope escopo solicitado na troca.
 * @param passwordPepper sufixo secreto empregado na derivação de senha legada.
 * @param timeout prazo máximo das chamadas remotas.
 */
public record PoliticaSessaoInternaKeycloak(
        String urlBase,
        String realm,
        String clientId,
        String clientSecret,
        String scope,
        String tokenExchangeClientId,
        String tokenExchangeClientSecret,
        String tokenExchangeAudience,
        String tokenExchangeScope,
        String passwordPepper,
        Duration timeout) {

    /**
     * Valida os campos obrigatórios para montar a URL e o cliente da sessão.
     *
     * @param urlBase endereço do Keycloak.
     * @param realm realm de autenticação.
     * @param clientId cliente padrão.
     * @param clientSecret segredo padrão.
     * @param scope escopo padrão.
     * @param tokenExchangeClientId cliente de troca.
     * @param tokenExchangeClientSecret segredo de troca.
     * @param tokenExchangeAudience audiência de troca.
     * @param tokenExchangeScope escopo de troca.
     * @param passwordPepper pepper de senha.
     * @param timeout prazo de rede.
     */
    public PoliticaSessaoInternaKeycloak {
        urlBase = Objects.requireNonNull(urlBase, "urlBase é obrigatória");
        realm = Objects.requireNonNull(realm, "realm é obrigatório");
        clientId = Objects.requireNonNull(clientId, "clientId é obrigatório");
        timeout = Objects.requireNonNull(timeout, "timeout é obrigatório");
    }
}
