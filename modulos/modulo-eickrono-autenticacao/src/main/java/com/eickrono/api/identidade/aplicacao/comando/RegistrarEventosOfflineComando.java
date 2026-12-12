package com.eickrono.api.identidade.aplicacao.comando;

import java.util.List;

/**
 * Agrupa os eventos que uma instalação deseja reconciliar com o servidor.
 *
 * @param eventos eventos coletados pelo aplicativo no modo offline.
 */
public record RegistrarEventosOfflineComando(List<EventoOfflineDispositivoComando> eventos) {

    /**
     * Normaliza a lista para uma coleção imutável, preservando uma lista vazia para entradas nulas.
     */
    public RegistrarEventosOfflineComando {
        eventos = eventos == null ? List.of() : List.copyOf(eventos);
    }
}
