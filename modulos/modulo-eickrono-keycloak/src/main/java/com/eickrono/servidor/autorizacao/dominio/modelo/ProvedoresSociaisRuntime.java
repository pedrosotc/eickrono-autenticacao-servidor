package com.eickrono.servidor.autorizacao.dominio.modelo;

import java.util.List;
import java.util.Objects;

/**
 * Agrupa a disponibilidade dos provedores sociais consultados no runtime.
 *
 * @param provedores provedores ordenados e imutáveis disponíveis para consulta.
 */
public record ProvedoresSociaisRuntime(
        List<ProvedorSocialRuntime> provedores) {

    /**
     * Protege a coleção contra nulo e alterações externas posteriores.
     *
     * @throws NullPointerException quando {@code provedores} for nula.
     */
    public ProvedoresSociaisRuntime {
        Objects.requireNonNull(provedores, "A lista de provedores não pode ser nula.");
        provedores = List.copyOf(provedores);
    }
}
