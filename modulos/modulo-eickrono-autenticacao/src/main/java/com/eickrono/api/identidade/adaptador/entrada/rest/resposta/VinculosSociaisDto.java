package com.eickrono.api.identidade.adaptador.entrada.rest.resposta;

import java.util.List;

/**
 * Resposta da listagem de vínculos sociais suportados.
 */
public record VinculosSociaisDto(
        List<VinculoSocialDto> provedores,
        String avatarPreferidoOrigem,
        String avatarPreferidoUrl
) {
    public VinculosSociaisDto {
        provedores = List.copyOf(provedores);
    }
}
