package com.eickrono.servidor.autorizacao.aplicacao.porta.entrada;

import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedoresSociaisRuntime;

/**
 * Define o contrato de entrada para consultar provedores sociais disponíveis.
 */
public interface ConsultarProvedoresSociaisRuntimePortaEntrada {

    /**
     * Obtém os provedores sociais visíveis para o runtime atual.
     *
     * @return estado imutável dos provedores sociais.
     */
    ProvedoresSociaisRuntime consultar();
}
