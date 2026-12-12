package com.eickrono.api.identidade.aplicacao.caso_uso;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eickrono.api.identidade.aplicacao.porta.saida.ChavesPublicasPortaSaida;
import org.junit.jupiter.api.Test;

/** Testa a orquestração pura da consulta de chaves públicas. */
class ObterChavesPublicasCasoUsoTest {

    /** Confirma que o caso de uso devolve exatamente o documento fornecido pela porta. */
    @Test
    void deveDelegarConsultaParaPortaDeSaida() {
        final ChavesPublicasPortaSaida portaSaida = () -> "{\"keys\":[]}";
        final ObterChavesPublicasCasoUso casoUso = new ObterChavesPublicasCasoUso(portaSaida);

        assertThat(casoUso.obterChavesPublicas()).isEqualTo("{\"keys\":[]}");
    }

    /** Confirma que a dependência obrigatória não pode ser omitida na montagem. */
    @Test
    void deveRecusarPortaDeSaidaNula() {
        assertThatThrownBy(() -> new ObterChavesPublicasCasoUso(null))
                .isInstanceOf(NullPointerException.class);
    }
}
