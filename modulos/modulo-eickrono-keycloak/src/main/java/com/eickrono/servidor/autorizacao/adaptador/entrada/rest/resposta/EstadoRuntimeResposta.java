package com.eickrono.servidor.autorizacao.adaptador.entrada.rest.resposta;

/**
 * Representa a resposta HTTP que expõe o estado operacional do módulo.
 *
 * <p>Os campos são contratos de transporte e não expõem o modelo interno da
 * aplicação. A conversão deve ocorrer na borda REST antes da serialização.</p>
 *
 * @param servico nome lógico do serviço em execução.
 * @param status situação operacional publicada.
 * @param versao versão do artefato em execução.
 * @param buildTime instante textual de construção do artefato.
 */
public record EstadoRuntimeResposta(
        String servico,
        String status,
        String versao,
        String buildTime) {
}
