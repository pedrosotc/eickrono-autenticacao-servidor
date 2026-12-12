package com.eickrono.api.identidade.aplicacao.excecao;

public class FornecedorEnvioSmsNaoConfiguradoException extends RuntimeException {

    public FornecedorEnvioSmsNaoConfiguradoException(String identificador) {
        super("Fornecedor de SMS não configurado: " + identificador);
    }
}
