package com.eickrono.servidor.autorizacao.aplicacao.porta.entrada;

import com.eickrono.servidor.autorizacao.dominio.modelo.EstadoRuntime;

/**
 * Define o contrato de entrada para consultar o estado operacional do módulo.
 *
 * <p>Adaptadores de entrada podem depender somente desta abstração, sem
 * conhecer a implementação do caso de uso nem detalhes do ambiente.</p>
 */
public interface ConsultarEstadoRuntimePortaEntrada {

    /**
     * Obtém o retrato imutável do runtime atual.
     *
     * @return estado de runtime disponibilizado pela aplicação.
     */
    EstadoRuntime consultar();
}
