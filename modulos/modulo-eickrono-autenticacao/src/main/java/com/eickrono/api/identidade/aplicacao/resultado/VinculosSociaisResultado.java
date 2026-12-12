package com.eickrono.api.identidade.aplicacao.resultado;

import java.util.List;

/**
 * Agrupa o estado dos provedores sociais e a preferência de avatar da aplicação.
 *
 * @param provedores provedores sociais suportados e seus vínculos
 * @param avatarPreferidoOrigem origem atualmente escolhida para o avatar
 * @param avatarPreferidoUrl URL efetiva do avatar escolhido, quando houver
 */
public record VinculosSociaisResultado(
        List<VinculoSocialResultado> provedores,
        String avatarPreferidoOrigem,
        String avatarPreferidoUrl) {

    /**
     * Protege a lista retornada contra alterações externas.
     */
    public VinculosSociaisResultado {
        provedores = provedores == null ? List.of() : List.copyOf(provedores);
    }
}
