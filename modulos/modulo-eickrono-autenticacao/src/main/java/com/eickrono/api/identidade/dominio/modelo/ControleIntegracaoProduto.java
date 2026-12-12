package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;

/**
 * Representa as regras operacionais de integração definidas para um produto.
 *
 * @param clienteEcossistemaId identificador do produto no ecossistema.
 * @param escritasInternasHabilitadas define se o produto aceita escritas internas.
 * @param produtoEmManutencao define se o produto está em manutenção programada.
 * @param inicioManutencao instante opcional de início da manutenção.
 * @param fimManutencao instante opcional de término da manutenção.
 * @param motivoManutencao justificativa opcional para a manutenção.
 * @param tempoEntreTentativasSegundosOverride intervalo opcional entre novas tentativas.
 * @param quantidadeMaximaTentativasOverride limite opcional de tentativas por pendência.
 * @param timeoutSondagemMillisOverride timeout opcional para a sondagem do produto.
 * @param timeoutEntregaMillisOverride timeout opcional para a entrega ao produto.
 */
public record ControleIntegracaoProduto(
        long clienteEcossistemaId,
        boolean escritasInternasHabilitadas,
        boolean produtoEmManutencao,
        OffsetDateTime inicioManutencao,
        OffsetDateTime fimManutencao,
        String motivoManutencao,
        Integer tempoEntreTentativasSegundosOverride,
        Integer quantidadeMaximaTentativasOverride,
        Integer timeoutSondagemMillisOverride,
        Integer timeoutEntregaMillisOverride) {
}
