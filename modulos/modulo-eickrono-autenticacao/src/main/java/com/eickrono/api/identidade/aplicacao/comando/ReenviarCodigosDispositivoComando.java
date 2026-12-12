package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Indica quais canais devem receber nova tentativa de código de registro.
 *
 * @param reenviarSms escolha explícita de reenviar SMS, ou {@code null} para usar o padrão.
 * @param reenviarEmail escolha explícita de reenviar e-mail, ou {@code null} para usar o padrão.
 */
public record ReenviarCodigosDispositivoComando(Boolean reenviarSms, Boolean reenviarEmail) {

    /**
     * Informa se o canal SMS deve ser usado, preservando o padrão quando não informado.
     *
     * @return {@code true} quando SMS deve receber novo código.
     */
    public boolean deveReenviarSms() {
        return reenviarSms == null || Boolean.TRUE.equals(reenviarSms);
    }

    /**
     * Informa se o canal de e-mail deve ser usado, preservando o padrão quando não informado.
     *
     * @return {@code true} quando o e-mail deve receber novo código.
     */
    public boolean deveReenviarEmail() {
        return reenviarEmail == null || Boolean.TRUE.equals(reenviarEmail);
    }
}
