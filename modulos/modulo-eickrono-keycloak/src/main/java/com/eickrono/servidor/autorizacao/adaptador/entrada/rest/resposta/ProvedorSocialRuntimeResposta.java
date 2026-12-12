package com.eickrono.servidor.autorizacao.adaptador.entrada.rest.resposta;

/**
 * Representa o estado de disponibilidade de um provedor social na API REST.
 *
 * @param alias identificador público e canônico do provedor.
 * @param habilitado indica se o provedor pode ser apresentado ao cliente.
 */
public record ProvedorSocialRuntimeResposta(
        String alias,
        boolean habilitado) {
}
