package com.eickrono.api.identidade.aplicacao.caso_uso;

import com.eickrono.api.identidade.aplicacao.porta.entrada.ObterChavesPublicasPortaEntrada;
import com.eickrono.api.identidade.aplicacao.porta.saida.ChavesPublicasPortaSaida;
import java.util.Objects;

/**
 * Orquestra a consulta das chaves públicas por meio de uma porta de saída.
 */
public final class ObterChavesPublicasCasoUso implements ObterChavesPublicasPortaEntrada {

    private final ChavesPublicasPortaSaida chavesPublicasPortaSaida;

    /**
     * Cria o caso de uso com o contrato que fornece as chaves públicas.
     *
     * @param chavesPublicasPortaSaida porta técnica usada para carregar o JWKS.
     * @throws NullPointerException quando a porta de saída for nula.
     */
    public ObterChavesPublicasCasoUso(final ChavesPublicasPortaSaida chavesPublicasPortaSaida) {
        this.chavesPublicasPortaSaida = Objects.requireNonNull(
                chavesPublicasPortaSaida,
                "A porta de saída de chaves públicas não pode ser nula.");
    }

    /**
     * Obtém o documento JWKS através da borda configurada.
     *
     * @return documento JWKS não nulo.
     */
    @Override
    public String obterChavesPublicas() {
        return chavesPublicasPortaSaida.carregarChavesPublicas();
    }
}
