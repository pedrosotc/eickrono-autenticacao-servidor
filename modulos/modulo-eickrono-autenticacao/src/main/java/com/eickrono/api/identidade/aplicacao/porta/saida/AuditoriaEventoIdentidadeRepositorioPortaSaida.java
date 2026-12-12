package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;

/**
 * Persistência de auditoria para a API de Identidade.
 */
public interface AuditoriaEventoIdentidadeRepositorioPortaSaida {

    void salvar(AuditoriaEventoIdentidade evento);
}
