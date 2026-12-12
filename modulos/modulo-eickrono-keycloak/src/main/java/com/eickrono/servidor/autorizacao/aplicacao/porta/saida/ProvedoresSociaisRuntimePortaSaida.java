package com.eickrono.servidor.autorizacao.aplicacao.porta.saida;

import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedoresSociaisRuntime;

/**
 * Define a necessidade de saída para consultar provedores sociais configurados.
 */
public interface ProvedoresSociaisRuntimePortaSaida {

    /**
     * Carrega a disponibilidade dos provedores sociais na tecnologia externa.
     *
     * @return estado imutável dos provedores sociais.
     */
    ProvedoresSociaisRuntime carregar();
}
