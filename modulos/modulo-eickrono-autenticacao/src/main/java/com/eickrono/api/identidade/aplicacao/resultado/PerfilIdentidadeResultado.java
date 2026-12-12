package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;
import java.util.Set;

/**
 * Representa os dados de perfil entregues por um caso de uso de identidade.
 *
 * @param sub identificador estável da pessoa no provedor de identidade
 * @param email endereço de correio eletrônico da pessoa
 * @param nome nome de exibição da pessoa
 * @param perfis perfis de acesso atribuídos à pessoa
 * @param papeis papéis de autorização atribuídos à pessoa
 * @param atualizadoEm instante da última atualização do perfil
 */
public record PerfilIdentidadeResultado(
        String sub,
        String email,
        String nome,
        Set<String> perfis,
        Set<String> papeis,
        OffsetDateTime atualizadoEm) {

    /**
     * Copia as coleções para impedir que consumidores alterem o resultado.
     */
    public PerfilIdentidadeResultado {
        perfis = perfis == null ? Set.of() : Set.copyOf(perfis);
        papeis = papeis == null ? Set.of() : Set.copyOf(papeis);
    }
}
