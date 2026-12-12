package com.eickrono.api.identidade.aplicacao.porta.saida;

/** Consulta se um identificador público está disponível para um cliente do ecossistema. */
@FunctionalInterface
public interface DisponibilidadeUsuarioSistemaPortaSaida {

    boolean identificadorPublicoSistemaDisponivel(String identificadorPublicoSistema, String sistemaSolicitante);
}
