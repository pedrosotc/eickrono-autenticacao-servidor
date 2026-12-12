package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.List;

public interface ConfiguracaoSegurancaAplicativo {

    boolean isHabilitado();

    boolean isModoObservacao();

    int getScoreMaximoPermitido();

    List<String> getAplicacoesPermitidas();
}
