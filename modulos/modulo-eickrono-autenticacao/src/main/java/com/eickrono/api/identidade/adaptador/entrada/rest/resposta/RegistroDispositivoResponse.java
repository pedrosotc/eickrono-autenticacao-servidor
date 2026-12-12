package com.eickrono.api.identidade.adaptador.entrada.rest.resposta;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Resposta enviada após registrar um dispositivo.
 */
public record RegistroDispositivoResponse(UUID registroId,
                                          OffsetDateTime expiraEm,
                                          String status,
                                          List<String> canaisConfirmacao) {

    public RegistroDispositivoResponse {
        canaisConfirmacao = List.copyOf(canaisConfirmacao);
    }
}
