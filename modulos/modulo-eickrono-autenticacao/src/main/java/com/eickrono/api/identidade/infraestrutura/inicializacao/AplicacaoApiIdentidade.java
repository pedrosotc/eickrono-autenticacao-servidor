package com.eickrono.api.identidade.infraestrutura.inicializacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Aplicação principal da API de Identidade da Eickrono.
 */
@SpringBootApplication(scanBasePackages = "com.eickrono.api.identidade")
@EntityScan(basePackages = "com.eickrono.api.identidade.adaptador.saida.persistencia")
@EnableJpaRepositories(basePackages = "com.eickrono.api.identidade.adaptador.saida.persistencia")
public class AplicacaoApiIdentidade {

    protected AplicacaoApiIdentidade() {
    }

    public static void main(String[] args) {
        SpringApplication.run(AplicacaoApiIdentidade.class, args);
    }
}
