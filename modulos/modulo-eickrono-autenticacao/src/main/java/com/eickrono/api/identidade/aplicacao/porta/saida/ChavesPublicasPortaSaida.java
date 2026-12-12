package com.eickrono.api.identidade.aplicacao.porta.saida;

/**
 * Define a necessidade da aplicação de carregar chaves públicas externas.
 */
public interface ChavesPublicasPortaSaida {

    /**
     * Carrega o documento JWKS da fonte técnica configurada.
     *
     * @return documento JWKS não nulo.
     */
    String carregarChavesPublicas();
}
