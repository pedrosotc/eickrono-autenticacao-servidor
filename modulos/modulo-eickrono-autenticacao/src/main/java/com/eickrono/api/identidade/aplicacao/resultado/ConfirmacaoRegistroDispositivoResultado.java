package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Expõe o token gerado depois da confirmação de um registro de dispositivo.
 *
 * @param tokenDispositivo token opaco emitido para a instalação.
 * @param tokenExpiraEm instante de expiração do token.
 * @param registroId identificador do registro confirmado.
 * @param emitidoEm instante de emissão do token.
 */
public record ConfirmacaoRegistroDispositivoResultado(
        String tokenDispositivo,
        OffsetDateTime tokenExpiraEm,
        UUID registroId,
        OffsetDateTime emitidoEm) {
}
