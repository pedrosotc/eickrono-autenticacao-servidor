package com.eickrono.servidor.autorizacao.aplicacao.caso_uso;

import com.eickrono.servidor.autorizacao.aplicacao.porta.entrada.ConsultarEstadoRuntimePortaEntrada;
import com.eickrono.servidor.autorizacao.aplicacao.porta.saida.EstadoRuntimePortaSaida;
import com.eickrono.servidor.autorizacao.dominio.modelo.EstadoRuntime;
import java.util.Objects;

/**
 * Orquestra a consulta do estado operacional publicada pelo módulo.
 *
 * <p>A classe implementa a porta de entrada e delega o acesso externo à porta
 * de saída, preservando a direção de dependência da arquitetura hexagonal.</p>
 */
public final class ConsultarEstadoRuntimeCasoUso
        implements ConsultarEstadoRuntimePortaEntrada {

    private final EstadoRuntimePortaSaida estadoRuntimePortaSaida;

    /**
     * Cria o caso de uso com sua dependência de saída explícita.
     *
     * @param estadoRuntimePortaSaida contrato usado para carregar o estado do runtime.
     * @throws NullPointerException quando a porta de saída for nula.
     */
    public ConsultarEstadoRuntimeCasoUso(
            final EstadoRuntimePortaSaida estadoRuntimePortaSaida) {
        this.estadoRuntimePortaSaida = Objects.requireNonNull(
                estadoRuntimePortaSaida,
                "A porta de saída de estado do runtime não pode ser nula.");
    }

    /**
     * Consulta e retorna o estado disponível na borda de saída configurada.
     *
     * @return estado de runtime não nulo.
     */
    @Override
    public EstadoRuntime consultar() {
        return estadoRuntimePortaSaida.carregar();
    }
}
