package com.eickrono.api.identidade.aplicacao.excecao;

/** Encapsula falhas técnicas ao consultar ou decodificar credenciais de provedores sociais. */
public final class CredencialSocialProvedorException extends RuntimeException {

    public CredencialSocialProvedorException(final Throwable causa) {
        super("Falha ao consultar o provedor de credenciais sociais.", causa);
    }
}
