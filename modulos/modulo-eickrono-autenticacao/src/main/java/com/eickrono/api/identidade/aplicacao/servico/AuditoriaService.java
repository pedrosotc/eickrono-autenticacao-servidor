package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import com.eickrono.api.identidade.aplicacao.porta.saida.AuditoriaEventoIdentidadeRepositorioPortaSaida;
import java.time.OffsetDateTime;

/**
 * Serviço responsável por registrar eventos de auditoria.
 */
public class AuditoriaService {

    private final AuditoriaEventoIdentidadeRepositorioPortaSaida auditoriaRepositorio;

    public AuditoriaService(AuditoriaEventoIdentidadeRepositorioPortaSaida auditoriaRepositorio) {
        this.auditoriaRepositorio = auditoriaRepositorio;
    }

    public void registrarEvento(String tipo, String sujeito, String detalhes) {
        AuditoriaEventoIdentidade evento = new AuditoriaEventoIdentidade(tipo, sujeito, OffsetDateTime.now(), detalhes);
        auditoriaRepositorio.salvar(evento);
    }
}
