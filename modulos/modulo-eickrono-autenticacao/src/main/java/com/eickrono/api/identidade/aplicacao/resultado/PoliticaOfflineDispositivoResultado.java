package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Expõe a política offline calculada pela aplicação sem acoplamento com HTTP.
 *
 * @param permitido informa se o uso offline está liberado.
 * @param tempoMaximoMinutos limite temporal de uso offline.
 * @param exigeReconciliacao informa se os eventos devem retornar ao servidor.
 * @param condicoesBloqueio condições que impedem a operação offline.
 * @param eventosPermitidos nomes dos eventos aceitos na reconciliação.
 */
public record PoliticaOfflineDispositivoResultado(
        boolean permitido,
        long tempoMaximoMinutos,
        boolean exigeReconciliacao,
        List<String> condicoesBloqueio,
        List<String> eventosPermitidos) {

    /**
     * Garante que as listas devolvidas ao adaptador sejam imutáveis.
     */
    public PoliticaOfflineDispositivoResultado {
        condicoesBloqueio = condicoesBloqueio == null ? List.of() : List.copyOf(condicoesBloqueio);
        eventosPermitidos = eventosPermitidos == null ? List.of() : List.copyOf(eventosPermitidos);
    }
}
