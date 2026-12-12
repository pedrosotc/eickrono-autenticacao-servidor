package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;

/** Encaminha eventos operacionais da aplicação para o mecanismo de log configurado. */
@FunctionalInterface
public interface LogAplicacaoPortaSaida {

    void registrar(Class<?> origem, NivelLogAplicacao nivel, String mensagem, Object... argumentos);
}
