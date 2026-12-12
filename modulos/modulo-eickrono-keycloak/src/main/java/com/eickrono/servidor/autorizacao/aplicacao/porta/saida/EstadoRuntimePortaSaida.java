package com.eickrono.servidor.autorizacao.aplicacao.porta.saida;

import com.eickrono.servidor.autorizacao.dominio.modelo.EstadoRuntime;

/**
 * Define a necessidade da aplicação de obter metadados do runtime.
 *
 * <p>A aplicação declara este contrato sem depender do classpath, de arquivos
 * de propriedades ou de APIs específicas do Keycloak.</p>
 */
public interface EstadoRuntimePortaSaida {

    /**
     * Carrega o estado de runtime a partir da borda técnica disponível.
     *
     * @return estado de runtime normalizado e não nulo.
     */
    EstadoRuntime carregar();
}
