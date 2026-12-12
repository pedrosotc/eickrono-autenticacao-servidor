package com.eickrono.api.identidade.adaptador.saida.integracao;

import com.eickrono.api.identidade.adaptador.saida.integracao.PerfilDominioBackchannelProperties;
import java.util.Objects;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;

@Component
public final class ClienteTokenBackchannelPerfilKeycloak {

    private final ClienteTokenBackchannelKeycloak clienteToken;

    public ClienteTokenBackchannelPerfilKeycloak(final RestTemplateBuilder restTemplateBuilder,
                                                 final PerfilDominioBackchannelProperties properties) {
        PerfilDominioBackchannelProperties.JwtInterno jwtInterno = Objects.requireNonNull(
                Objects.requireNonNull(properties, "properties é obrigatório").getJwtInterno(),
                "jwtInterno é obrigatório");
        String prefixoPropriedades = "integracao.perfil.jwt-interno";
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
                "perfil"
        );
    }

    public String obterTokenBearer() {
        return clienteToken.obterTokenBearer();
    }
}
