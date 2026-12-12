package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Reúne os dados necessários para iniciar o registro de uma instalação.
 *
 * @param email e-mail associado ao registro do dispositivo.
 * @param telefone telefone opcional para a validação por SMS.
 * @param fingerprint identificador estável da instalação cliente.
 * @param plataforma plataforma declarada pela instalação.
 * @param versaoAplicativo versão do aplicativo instalada.
 * @param chavePublica chave pública opcional da instalação.
 */
public record SolicitarRegistroDispositivoComando(
        String email,
        String telefone,
        String fingerprint,
        String plataforma,
        String versaoAplicativo,
        String chavePublica) {
}
