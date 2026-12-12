package com.eickrono.api.identidade.adaptador.entrada.rest.resposta;

import java.util.List;

/**
 * Resposta da listagem dos vínculos organizacionais do usuário autenticado.
 */
public record VinculosOrganizacionaisDto(List<VinculoOrganizacionalDto> vinculos) {
    public VinculosOrganizacionaisDto {
        vinculos = List.copyOf(vinculos);
    }
}
