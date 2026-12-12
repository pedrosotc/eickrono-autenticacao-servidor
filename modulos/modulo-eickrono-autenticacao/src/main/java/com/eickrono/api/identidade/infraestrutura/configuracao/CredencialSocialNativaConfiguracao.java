package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarCredencialSocialNativaPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.CredencialSocialNativaPortaSaida;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoCredenciaisSociaisNativas;
import com.eickrono.api.identidade.aplicacao.servico.ValidadorCredencialSocialNativaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra o caso de uso de validação social com o adaptador dos provedores. */
@Configuration
public class CredencialSocialNativaConfiguracao {

    @Bean
    public ValidarCredencialSocialNativaPortaEntrada validadorCredencialSocialNativaService(
            final CredencialSocialNativaPortaSaida credencialSocialNativaPortaSaida,
            final ConfiguracaoCredenciaisSociaisNativas properties) {
        return new ValidadorCredencialSocialNativaService(credencialSocialNativaPortaSaida, properties);
    }
}
