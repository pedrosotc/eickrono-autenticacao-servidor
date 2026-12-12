package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.caso_uso.ObterChavesPublicasCasoUso;
import com.eickrono.api.identidade.aplicacao.porta.entrada.ObterChavesPublicasPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ChavesPublicasPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChavesPublicasConfiguracao {

    @Bean
    public ObterChavesPublicasPortaEntrada obterChavesPublicasCasoUso(ChavesPublicasPortaSaida portaSaida) {
        return new ObterChavesPublicasCasoUso(portaSaida);
    }
}
