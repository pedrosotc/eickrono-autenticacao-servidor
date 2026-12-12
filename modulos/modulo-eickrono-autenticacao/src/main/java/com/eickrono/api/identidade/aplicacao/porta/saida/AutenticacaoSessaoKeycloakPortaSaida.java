package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.SessaoInternaAutenticada;

/** Define as operações de sessão delegadas ao servidor OIDC. */
public interface AutenticacaoSessaoKeycloakPortaSaida {

    SessaoInternaAutenticada autenticar(String login, String senha);

    SessaoInternaAutenticada renovar(String refreshToken, String tokenDispositivo);

    SessaoInternaAutenticada autenticarSocial(String provedor, String tokenExterno);
}
