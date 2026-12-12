package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Contém os códigos apresentados para confirmar um registro de dispositivo.
 *
 * @param codigoSms código enviado por SMS, quando o registro possui esse canal.
 * @param codigoEmail código obrigatório enviado por e-mail.
 */
public record ConfirmarRegistroDispositivoComando(String codigoSms, String codigoEmail) {
}
