package com.eickrono.api.identidade.adaptador.saida.persistencia;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GeradorUuidDeterministicoTest {

    @Test
    @DisplayName("deve preservar o formato MD5 historico dos identificadores determinísticos")
    void devePreservarFormatoMd5HistoricoDosIdentificadoresDeterministicos() {
        assertThat(GeradorUuidDeterministico.gerar("autenticacao.usuario:abc"))
                .isEqualTo(UUID.fromString("a58e6ad1-a221-99de-2e81-f5bd8ef49709"));
    }
}
