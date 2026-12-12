package com.eickrono.api.identidade.adaptador.entrada.rest.resposta;

import java.time.OffsetDateTime;

public record RegistroDispositivoSessaoResponse(
        String tokenDispositivo,
        OffsetDateTime tokenDispositivoExpiraEm
) {
}
