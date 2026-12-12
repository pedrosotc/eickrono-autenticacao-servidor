package com.eickrono.servidor.autorizacao.aplicacao.caso_uso;

import com.eickrono.servidor.autorizacao.aplicacao.porta.entrada.ConsultarProvedoresSociaisRuntimePortaEntrada;
import com.eickrono.servidor.autorizacao.aplicacao.porta.saida.ProvedoresSociaisRuntimePortaSaida;
import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedoresSociaisRuntime;
import java.util.Objects;

/**
 * Orquestra a consulta de provedores sociais por meio de uma porta de saída.
 */
public final class ConsultarProvedoresSociaisRuntimeCasoUso
        implements ConsultarProvedoresSociaisRuntimePortaEntrada {

    private final ProvedoresSociaisRuntimePortaSaida provedoresSociaisRuntimePortaSaida;

    /**
     * Cria o caso de uso com a dependência de saída declarada pela aplicação.
     *
     * @param provedoresSociaisRuntimePortaSaida porta usada para acessar o provedor externo.
     * @throws NullPointerException quando a porta de saída for nula.
     */
    public ConsultarProvedoresSociaisRuntimeCasoUso(
            final ProvedoresSociaisRuntimePortaSaida provedoresSociaisRuntimePortaSaida) {
        this.provedoresSociaisRuntimePortaSaida = Objects.requireNonNull(
                provedoresSociaisRuntimePortaSaida,
                "A porta de saída de provedores sociais não pode ser nula.");
    }

    /**
     * Consulta os provedores sociais disponíveis na borda configurada.
     *
     * @return estado de provedores sociais não nulo.
     */
    @Override
    public ProvedoresSociaisRuntime consultar() {
        return provedoresSociaisRuntimePortaSaida.carregar();
    }
}
