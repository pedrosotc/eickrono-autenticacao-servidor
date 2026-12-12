package com.eickrono.api.identidade.aplicacao.modelo;

public interface ConfiguracaoCadastroEmail {

    String getRemetente();

    String getResponderPara();

    String getAssunto();

    String getAssuntoRecuperacaoSenha();

    String getAssuntoTentativaCadastroEmailExistente();

    String getNomeAplicacao();
}
