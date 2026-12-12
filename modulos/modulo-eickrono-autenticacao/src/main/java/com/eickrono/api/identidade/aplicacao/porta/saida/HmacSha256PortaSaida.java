package com.eickrono.api.identidade.aplicacao.porta.saida;

import java.security.GeneralSecurityException;

/** Fornece HMAC-SHA256 sem expor a implementação criptográfica à aplicação. */
public interface HmacSha256PortaSaida {

    /**
     * Calcula o HMAC sobre os bytes informados.
     *
     * @param chave bytes da chave HMAC.
     * @param conteudo bytes do conteúdo assinado.
     * @return bytes do HMAC calculado.
     * @throws GeneralSecurityException quando o provedor JCA não consegue calcular o HMAC.
     */
    byte[] calcularHmacSha256(byte[] chave, byte[] conteudo) throws GeneralSecurityException;
}
