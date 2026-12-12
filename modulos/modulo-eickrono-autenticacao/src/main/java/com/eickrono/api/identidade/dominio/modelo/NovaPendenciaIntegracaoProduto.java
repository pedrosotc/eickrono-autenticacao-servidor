package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Descreve uma pendência de integração a ser registrada de forma idempotente.
 *
 * @param id identificador técnico da pendência.
 * @param clienteEcossistemaId identificador do produto destinatário.
 * @param tipoOperacao natureza funcional da integração pendente.
 * @param uriEndpoint URI de entrega do produto.
 * @param metodoHttp método HTTP usado para a entrega.
 * @param payloadJson conteúdo JSON a entregar.
 * @param idempotencyKey chave que impede duplicidade para o produto.
 * @param versaoContrato versão do contrato da carga enviada.
 * @param cadastroId cadastro relacionado, quando aplicável.
 * @param pessoaIdCentral pessoa central relacionada, quando aplicável.
 * @param perfilSistemaId perfil de sistema relacionado, quando aplicável.
 * @param identificadorPublicoSistema identificador público relacionado, quando aplicável.
 * @param statusPendencia estado inicial da pendência persistida.
 * @param proximaTentativaEm instante programado para a próxima entrega.
 * @param codigoUltimoErro código do último erro conhecido, quando houver.
 * @param mensagemUltimoErro mensagem do último erro conhecido, quando houver.
 * @param criadoEm instante de criação da pendência.
 * @param atualizadoEm instante da última atualização da pendência.
 */
public record NovaPendenciaIntegracaoProduto(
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
        OffsetDateTime proximaTentativaEm,
        String codigoUltimoErro,
        String mensagemUltimoErro,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm) {
}
