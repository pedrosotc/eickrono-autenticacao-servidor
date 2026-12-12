package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.EventoOfflineDispositivo;

public interface EventoOfflineDispositivoRepositorioPortaSaida {

    void registrar(EventoOfflineDispositivo evento);
}
