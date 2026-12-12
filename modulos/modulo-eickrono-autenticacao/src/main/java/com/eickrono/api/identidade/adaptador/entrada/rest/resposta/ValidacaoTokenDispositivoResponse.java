package com.eickrono.api.identidade.adaptador.entrada.rest.resposta;

import java.time.OffsetDateTime;

/**
 * Payload padronizado para informar o estado de um token de dispositivo.
 */
public record ValidacaoTokenDispositivoResponse(
        boolean valido,
        String codigo,
        String mensagem,
        OffsetDateTime expiraEm) {
}
