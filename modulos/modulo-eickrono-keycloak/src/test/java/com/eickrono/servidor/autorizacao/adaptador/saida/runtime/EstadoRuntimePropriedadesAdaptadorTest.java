package com.eickrono.servidor.autorizacao.adaptador.saida.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.eickrono.servidor.autorizacao.dominio.modelo.EstadoRuntime;
import org.junit.jupiter.api.Test;

/** Testa a leitura dos metadados do runtime na borda de saída. */
class EstadoRuntimePropriedadesAdaptadorTest {

    /** Confirma que o adaptador converte o recurso filtrado do Maven em domínio. */
    @Test
    void deveCarregarVersaoRuntimeDoClasspath() {
        final EstadoRuntime estado = new EstadoRuntimePropriedadesAdaptador().carregar();

        assertEquals("modulo-eickrono-keycloak", estado.servico());
        assertEquals("ok", estado.status());
        assertFalse(estado.versao().isBlank());
        assertFalse(estado.buildTime().isBlank());
    }
}
