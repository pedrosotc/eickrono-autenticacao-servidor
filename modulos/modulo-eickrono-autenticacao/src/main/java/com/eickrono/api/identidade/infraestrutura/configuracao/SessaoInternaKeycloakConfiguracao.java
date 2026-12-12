package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSessaoInternaKeycloak;
import com.eickrono.api.identidade.aplicacao.porta.saida.AutenticacaoSessaoKeycloakPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.AutenticacaoSessaoInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra o caso de uso de sessão interna com seus adaptadores. */
@Configuration
public class SessaoInternaKeycloakConfiguracao {

    @Bean
    public AutenticacaoSessaoInternaServico autenticacaoSessaoInternaServico(
            final AutenticacaoSessaoKeycloakPortaSaida autenticacaoSessaoKeycloak,
            final ConfiguracaoSessaoInternaKeycloak properties,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak) {
        return new AutenticacaoSessaoInternaServico(
                autenticacaoSessaoKeycloak,
                properties,
                clienteAdministracaoCadastroKeycloak
        );
    }
}
