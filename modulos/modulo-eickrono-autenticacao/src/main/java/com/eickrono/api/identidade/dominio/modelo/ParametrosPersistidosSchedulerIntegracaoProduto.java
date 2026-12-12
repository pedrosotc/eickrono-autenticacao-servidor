package com.eickrono.api.identidade.dominio.modelo;

/**
 * Representa os parâmetros globais persistidos para processar pendências de integração.
 *
 * @param habilitado define se o processador de pendências está ativo.
 * @param tempoEntreTentativasSegundos intervalo padrão entre novas tentativas.
 * @param quantidadeMaximaTentativas limite padrão de tentativas por pendência.
 * @param quantidadeMaximaItensPorCiclo quantidade padrão processada por ciclo.
 * @param timeoutSondagemMillis timeout padrão para sondar o produto.
 * @param timeoutEntregaMillis timeout padrão para entregar uma pendência.
 */
public record ParametrosPersistidosSchedulerIntegracaoProduto(
        boolean habilitado,
        int tempoEntreTentativasSegundos,
        int quantidadeMaximaTentativas,
        int quantidadeMaximaItensPorCiclo,
        int timeoutSondagemMillis,
        int timeoutEntregaMillis) {
}
