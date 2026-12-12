package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialDeclarada;
import com.eickrono.api.identidade.aplicacao.modelo.CredencialSocialValidada;

/** Valida credenciais sociais nativas antes de vinculá-las a uma conta local. */
public interface ValidarCredencialSocialNativaPortaEntrada {

    CredencialSocialValidada validar(String provedor,
                                     String tokenExterno,
                                     CredencialSocialDeclarada declarada);

    CredencialSocialValidada validar(String provedor,
                                     String tokenExterno,
                                     CredencialSocialDeclarada declarada,
                                     String nonceEsperado);
}
