package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;

/**
 * Descreve um vínculo organizacional encontrado para a pessoa autenticada.
 *
 * @param organizacaoId identificador externo da organização
 * @param nomeOrganizacao nome apresentado para a organização
 * @param conviteCodigo código do convite que originou o vínculo
 * @param emailConvidado endereço convidado, quando informado
 * @param exigeContaSeparada indica se a organização exige conta própria
 * @param vinculadoEm instante de criação do vínculo
 */
public record VinculoOrganizacionalResultado(
        String organizacaoId,
        String nomeOrganizacao,
        String conviteCodigo,
        String emailConvidado,
        boolean exigeContaSeparada,
        OffsetDateTime vinculadoEm) {
}
