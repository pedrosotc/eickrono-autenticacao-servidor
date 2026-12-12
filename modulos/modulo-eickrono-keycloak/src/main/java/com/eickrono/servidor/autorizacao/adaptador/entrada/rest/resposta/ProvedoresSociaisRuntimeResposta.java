package com.eickrono.servidor.autorizacao.adaptador.entrada.rest.resposta;

import java.util.List;
import java.util.Objects;

/**
 * Agrupa os provedores sociais devolvidos pelo endpoint de runtime.
 *
 * @param provedores lista ordenada de respostas de provedores sociais.
 */
public record ProvedoresSociaisRuntimeResposta(
        List<ProvedorSocialRuntimeResposta> provedores) {

    /**
     * Protege a resposta contra alterações na lista entregue pelo adaptador.
     *
     * @throws NullPointerException quando {@code provedores} for nula.
     */
    public ProvedoresSociaisRuntimeResposta {
        Objects.requireNonNull(provedores, "A lista de provedores não pode ser nula.");
        provedores = List.copyOf(provedores);
    }
}
