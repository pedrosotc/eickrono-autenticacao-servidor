package com.eickrono.api.identidade.aplicacao.modelo;

public interface ConfiguracaoSchedulerIntegracaoProduto {

    boolean isHabilitado();

    int getTempoEntreTentativasSegundos();

    int getQuantidadeMaximaTentativas();

    int getQuantidadeMaximaItensPorCiclo();

    int getTimeoutSondagemMillis();

    int getTimeoutEntregaMillis();

    int getTimeoutRecuperacaoProcessamentoSegundos();
}
