package com.eickrono.api.identidade.adaptador.entrada.rest.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload recebido ao iniciar o registro de um dispositivo.
 */
public class RegistroDispositivoRequest {

    private static final int COMPRIMENTO_MINIMO_TELEFONE = 5;
    private static final int COMPRIMENTO_MAXIMO_CURTO = 32;
    private static final int COMPRIMENTO_MINIMO_FINGERPRINT = 10;
    private static final int COMPRIMENTO_MAXIMO_FINGERPRINT = 255;
    private static final int COMPRIMENTO_MINIMO_PLATAFORMA = 2;
    private static final int COMPRIMENTO_MAXIMO_PLATAFORMA = 64;
    private static final int COMPRIMENTO_MINIMO_VERSAO_APLICATIVO = 1;
    private static final int COMPRIMENTO_MAXIMO_CHAVE_PUBLICA = 2048;

    @Email
    @NotBlank
    private String email;

    @Size(min = COMPRIMENTO_MINIMO_TELEFONE, max = COMPRIMENTO_MAXIMO_CURTO)
    private String telefone;

    @NotBlank
    @Size(min = COMPRIMENTO_MINIMO_FINGERPRINT, max = COMPRIMENTO_MAXIMO_FINGERPRINT)
    private String fingerprint;

    @NotBlank
    @Size(min = COMPRIMENTO_MINIMO_PLATAFORMA, max = COMPRIMENTO_MAXIMO_PLATAFORMA)
    private String plataforma;

    @NotBlank
    @Size(min = COMPRIMENTO_MINIMO_VERSAO_APLICATIVO, max = COMPRIMENTO_MAXIMO_CURTO)
    private String versaoAplicativo;

    @Size(max = COMPRIMENTO_MAXIMO_CHAVE_PUBLICA)
    private String chavePublica;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public void setFingerprint(String fingerprint) {
        this.fingerprint = fingerprint;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public String getVersaoAplicativo() {
        return versaoAplicativo;
    }

    public void setVersaoAplicativo(String versaoAplicativo) {
        this.versaoAplicativo = versaoAplicativo;
    }

    public String getChavePublica() {
        return chavePublica;
    }

    public void setChavePublica(String chavePublica) {
        this.chavePublica = chavePublica;
    }
}
