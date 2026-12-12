package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Agrupa os vínculos organizacionais retornados pela aplicação.
 *
 * @param vinculos vínculos ordenados cronologicamente para a pessoa autenticada
 */
public record VinculosOrganizacionaisResultado(List<VinculoOrganizacionalResultado> vinculos) {

    /**
     * Cria uma visão imutável e vazia quando não houver vínculos.
     */
    public VinculosOrganizacionaisResultado {
        vinculos = vinculos == null ? List.of() : List.copyOf(vinculos);
    }
}
