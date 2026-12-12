package com.eickrono.servidor.autorizacao.dominio.modelo;

import java.util.Objects;

/**
 * Representa o estado de execução exposto pelo módulo de autorização.
 *
 * <p>Os quatro atributos são valores de domínio já normalizados: o nome do
 * serviço, seu estado operacional, a versão publicada e o instante de build.
 * O record é imutável e não conhece tecnologias de transporte, persistência ou
 * o provedor Keycloak.</p>
 *
 * @param servico nome lógico do serviço em execução.
 * @param status situação operacional atualmente apurada.
 * @param versao versão publicada do artefato.
 * @param buildTime instante textual em que o artefato foi construído.
 */
public record EstadoRuntime(
        String servico,
        String status,
        String versao,
        String buildTime) {

    /**
     * Valida os valores obrigatórios que compõem o estado de runtime.
     *
     * @throws NullPointerException quando qualquer atributo obrigatório for nulo.
     */
    public EstadoRuntime {
        Objects.requireNonNull(servico, "O serviço não pode ser nulo.");
        Objects.requireNonNull(status, "O status não pode ser nulo.");
        Objects.requireNonNull(versao, "A versão não pode ser nula.");
        Objects.requireNonNull(buildTime, "O instante de build não pode ser nulo.");
    }
}
