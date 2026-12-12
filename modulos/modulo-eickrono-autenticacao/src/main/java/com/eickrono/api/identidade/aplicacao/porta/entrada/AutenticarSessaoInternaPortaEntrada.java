package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;

/** Expõe a abertura de sessão interna para adaptadores de entrada. */
public interface AutenticarSessaoInternaPortaEntrada {
    /** @param login identificador da credencial; @param senha segredo da credencial; @return sessão autenticada. */
    SessaoInternaAutenticada autenticar(String login, String senha);

    /** @param refreshToken token de renovação; @param tokenDispositivo prova opcional do dispositivo; @return sessão renovada. */
    SessaoInternaAutenticada renovar(String refreshToken, String tokenDispositivo);

    /** @param provedor alias do provedor social; @param tokenExterno token emitido pelo provedor; @return sessão autenticada. */
    SessaoInternaAutenticada autenticarSocial(String provedor, String tokenExterno);
}
