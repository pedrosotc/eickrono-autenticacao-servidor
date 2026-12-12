package com.eickrono.api.identidade.adaptador.saida.criptografia;

import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import java.security.GeneralSecurityException;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

/** Calcula HMAC-SHA256 com o provedor JCA do JDK. */
@Component
public final class HmacSha256JcaAdaptador implements HmacSha256PortaSaida {

    private static final String ALGORITMO_HMAC = "HmacSHA256";

    /**
     * Calcula o HMAC para os bytes informados.
     *
     * @param chave bytes da chave HMAC.
     * @param conteudo bytes do conteúdo assinado.
     * @return bytes do HMAC calculado.
     * @throws GeneralSecurityException quando o provedor JCA não consegue calcular o HMAC.
     */
    @Override
    public byte[] calcularHmacSha256(final byte[] chave, final byte[] conteudo) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(ALGORITMO_HMAC);
        mac.init(new SecretKeySpec(Objects.requireNonNull(chave, "chave é obrigatória"), ALGORITMO_HMAC));
        return mac.doFinal(Objects.requireNonNull(conteudo, "conteudo é obrigatório"));
    }
}
