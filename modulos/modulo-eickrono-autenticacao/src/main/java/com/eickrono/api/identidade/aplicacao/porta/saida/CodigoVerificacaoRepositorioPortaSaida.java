package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;

public interface CodigoVerificacaoRepositorioPortaSaida {

    void save(CodigoVerificacao codigo);
}
