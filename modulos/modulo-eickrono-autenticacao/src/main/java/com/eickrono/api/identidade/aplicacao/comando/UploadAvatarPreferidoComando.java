package com.eickrono.api.identidade.aplicacao.comando;

/**
 * Solicita o envio de um avatar que será definido como preferido.
 *
 * @param aplicacaoId identificador da aplicação que receberá a preferência
 * @param nomeArquivo nome original do arquivo, quando disponível
 * @param contentType tipo MIME informado pelo cliente
 * @param tamanhoBytes tamanho do conteúdo enviado em bytes, quando informado
 * @param conteudoBase64 conteúdo do arquivo codificado em Base64
 */
public record UploadAvatarPreferidoComando(
        String aplicacaoId,
        String nomeArquivo,
        String contentType,
        Long tamanhoBytes,
        String conteudoBase64) {
}
