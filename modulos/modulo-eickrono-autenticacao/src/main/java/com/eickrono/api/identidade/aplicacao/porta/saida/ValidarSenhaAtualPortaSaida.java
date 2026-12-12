package com.eickrono.api.identidade.aplicacao.porta.saida;

/** Confirma a senha atual da conta autenticada. */
public interface ValidarSenhaAtualPortaSaida {

    boolean validar(String email, String senha);
}
