package com.eickrono.api.identidade.dominio.modelo;

import java.util.UUID;

/**
 * Representa uma pendência de integração reservada para processamento.
 *
 * @param id identificador técnico da pendência.
 * @param clienteEcossistemaId identificador do produto destinatário.
 * @param tipoOperacao natureza funcional da integração pendente.
 * @param uriEndpoint URI de entrega do produto.
 * @param metodoHttp método HTTP usado para a entrega.
 * @param payloadJson conteúdo JSON a entregar.
 * @param idempotencyKey chave de idempotência do produto.
 * @param versaoContrato versão do contrato da carga enviada.
 * @param cadastroId cadastro relacionado, quando aplicável.
 * @param pessoaIdCentral pessoa central relacionada, quando aplicável.
 * @param perfilSistemaId perfil de sistema relacionado, quando aplicável.
 * @param identificadorPublicoSistema identificador público relacionado, quando aplicável.
 * @param statusPendencia estado atual da pendência.
 * @param tentativasRealizadas quantidade de tentativas já executadas.
 */
public record PendenciaIntegracaoProduto(
        UUID id,
        long clienteEcossistemaId,
        String tipoOperacao,
        String uriEndpoint,
        String metodoHttp,
        String payloadJson,
        String idempotencyKey,
        String versaoContrato,
        UUID cadastroId,
        Long pessoaIdCentral,
        String perfilSistemaId,
        String identificadorPublicoSistema,
        String statusPendencia,
        int tentativasRealizadas) {
}
