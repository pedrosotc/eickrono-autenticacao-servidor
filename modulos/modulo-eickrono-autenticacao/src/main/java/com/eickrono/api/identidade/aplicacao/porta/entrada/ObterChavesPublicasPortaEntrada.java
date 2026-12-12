package com.eickrono.api.identidade.aplicacao.porta.entrada;

/**
 * Define o contrato de entrada para consultar o documento JWKS autorizado.
 *
 * <p>Adaptadores HTTP dependem desta abstração sem conhecer a estratégia usada
 * para consultar ou armazenar temporariamente as chaves públicas.</p>
 */
public interface ObterChavesPublicasPortaEntrada {

    /**
     * Obtém a representação JSON atual das chaves públicas do provedor.
     *
     * @return documento JWKS não nulo.
     */
    String obterChavesPublicas();
}
