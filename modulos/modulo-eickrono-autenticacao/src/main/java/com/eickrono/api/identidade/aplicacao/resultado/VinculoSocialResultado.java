package com.eickrono.api.identidade.aplicacao.resultado;

import java.time.OffsetDateTime;

/**
 * Descreve o estado de um provedor social para uma pessoa autenticada.
 *
 * @param provedor alias público do provedor
 * @param suportado indica se o provedor é aceito pelo sistema
 * @param vinculado indica se existe uma identidade federada vinculada
 * @param vinculadoEm instante de confirmação do vínculo
 * @param identificadorMascarado identificador externo, protegido para exibição
 * @param nomeExibicaoExterno nome retornado pelo provedor
 * @param urlAvatarExterno URL do avatar retornado pelo provedor
 * @param avatarExternoAtualizadoEm instante de atualização do avatar externo
 * @param avatarPrincipalNoProjeto indica se é o avatar preferido na aplicação
 * @param statusAvatarSocial código de diagnóstico do avatar
 * @param mensagemAvatarSocial mensagem descritiva do diagnóstico
 */
public record VinculoSocialResultado(
        String provedor,
        boolean suportado,
        boolean vinculado,
        OffsetDateTime vinculadoEm,
        String identificadorMascarado,
        String nomeExibicaoExterno,
        String urlAvatarExterno,
        OffsetDateTime avatarExternoAtualizadoEm,
        boolean avatarPrincipalNoProjeto,
        String statusAvatarSocial,
        String mensagemAvatarSocial) {
}
