package com.eickrono.api.identidade.aplicacao.comando;

import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
import java.time.OffsetDateTime;

/**
 * Evento offline recebido para reconciliação pelo servidor.
 *
 * @param tipoEvento tipo de evento reportado pelo aplicativo
 * @param ocorridoEm instante em que o evento ocorreu no dispositivo
 * @param detalhes dados descritivos do evento
 */
public record EventoOfflineDispositivoComando(
        TipoEventoOfflineDispositivo tipoEvento,
        OffsetDateTime ocorridoEm,
        String detalhes) {
}
