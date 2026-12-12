package com.eickrono.api.identidade.adaptador.saida.criptografia;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;

class HmacSha256JcaAdaptadorTest {

    @Test
    void deveCalcularHmacSha256Conhecido() throws Exception {
        HmacSha256JcaAdaptador adaptador = new HmacSha256JcaAdaptador();

        byte[] resultado = adaptador.calcularHmacSha256(
                "key".getBytes(StandardCharsets.UTF_8),
                "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8)
        );

        assertThat(HexFormat.of().formatHex(resultado))
                .isEqualTo("f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8");
    }
}
