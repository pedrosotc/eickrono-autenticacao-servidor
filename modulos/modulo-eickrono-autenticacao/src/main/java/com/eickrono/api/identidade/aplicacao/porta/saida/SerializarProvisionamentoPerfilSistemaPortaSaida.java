package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.ProvisionamentoPerfilSistemaProdutoRequestPayload;

/** Define a serialização do payload enviado ao provisionamento de perfil do produto. */
public interface SerializarProvisionamentoPerfilSistemaPortaSaida {

    /**
     * Converte o payload para a representação JSON persistida na pendência.
     *
     * @param payload dados do provisionamento.
     * @return JSON compatível com o contrato de provisionamento.
     */
    String serializar(ProvisionamentoPerfilSistemaProdutoRequestPayload payload);
}
