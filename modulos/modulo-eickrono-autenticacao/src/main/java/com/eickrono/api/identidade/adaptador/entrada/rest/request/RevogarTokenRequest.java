package com.eickrono.api.identidade.adaptador.entrada.rest.request;

import jakarta.validation.constraints.Size;

/**
 * Payload para revogar o token do dispositivo atual.
 */
public class RevogarTokenRequest {

    private static final int COMPRIMENTO_MAXIMO_TOKEN = 128;

    @Size(max = COMPRIMENTO_MAXIMO_TOKEN)
    private String motivo;

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
