package com.eickrono.api.identidade.adaptador.saida.integracao;

import com.eickrono.api.identidade.adaptador.saida.integracao.IdentidadeBackchannelProperties;
import java.util.Objects;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;

@Component
public final class ClienteTokenBackchannelIdentidadeKeycloak {

    private final ClienteTokenBackchannelKeycloak clienteToken;

    public ClienteTokenBackchannelIdentidadeKeycloak(final RestTemplateBuilder restTemplateBuilder,
                                                     final IdentidadeBackchannelProperties properties) {
        IdentidadeBackchannelProperties.JwtInterno jwtInterno = Objects.requireNonNull(
                Objects.requireNonNull(properties, "properties é obrigatório").getJwtInterno(),
                "jwtInterno é obrigatório");
        String prefixoPropriedades = "integracao.identidade.jwt-interno";
        this.clienteToken = new ClienteTokenBackchannelKeycloak(
                restTemplateBuilder,
                ClienteTokenBackchannelKeycloak.montarUrlToken(
                        jwtInterno.getUrlBase(),
                        jwtInterno.getRealm(),
                        prefixoPropriedades),
                jwtInterno.getClientId(),
                jwtInterno.getClientSecret(),
                jwtInterno.getTimeout(),
                prefixoPropriedades,
                "identidade"
        );
    }

    public String obterTokenBearer() {
        return clienteToken.obterTokenBearer();
    }
}
