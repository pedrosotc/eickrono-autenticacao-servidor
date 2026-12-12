package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Solicita a alteração da origem do avatar principal em uma aplicação.
 *
 * @param aplicacaoId identificador da aplicação que possui a preferência
 * @param origem origem desejada: social, URL externa ou nenhuma
 * @param provedor alias do provedor social quando a origem for social
 * @param url endereço do avatar quando a origem for URL externa
 */
public record AtualizarAvatarPreferidoComando(
        String aplicacaoId,
        String origem,
        String provedor,
        String url) {
}
