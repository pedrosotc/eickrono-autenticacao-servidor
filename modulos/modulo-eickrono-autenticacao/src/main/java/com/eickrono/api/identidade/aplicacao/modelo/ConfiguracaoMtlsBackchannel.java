package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Configuração compartilhada de mTLS usada pelos canais internos HTTP.
 */
public interface ConfiguracaoMtlsBackchannel {

    boolean isHabilitado();

    String getKeystoreArquivo();

    String getKeystoreSenha();

    String getTruststoreArquivo();

    String getTruststoreSenha();
}
