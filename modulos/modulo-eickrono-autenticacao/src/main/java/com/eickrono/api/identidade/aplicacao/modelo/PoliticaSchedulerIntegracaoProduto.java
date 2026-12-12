package com.eickrono.api.identidade.aplicacao.modelo;

/**
 * Contém os valores de fallback usados pelo processamento de pendências de integração.
 *
 * @param habilitado indica se o processamento está ativo.
 * @param tempoEntreTentativasSegundos espera entre novas tentativas.
 * @param quantidadeMaximaTentativas limite de tentativas por pendência.
 * @param quantidadeMaximaItensPorCiclo quantidade máxima processada por ciclo.
 * @param timeoutSondagemMillis prazo da sondagem de disponibilidade.
 * @param timeoutEntregaMillis prazo da entrega remota.
 * @param timeoutRecuperacaoProcessamentoSegundos prazo para recuperar uma reserva abandonada.
 */
public record PoliticaSchedulerIntegracaoProduto(
        boolean habilitado,
        int tempoEntreTentativasSegundos,
        int quantidadeMaximaTentativas,
        int quantidadeMaximaItensPorCiclo,
        int timeoutSondagemMillis,
        int timeoutEntregaMillis,
        int timeoutRecuperacaoProcessamentoSegundos) {
}
