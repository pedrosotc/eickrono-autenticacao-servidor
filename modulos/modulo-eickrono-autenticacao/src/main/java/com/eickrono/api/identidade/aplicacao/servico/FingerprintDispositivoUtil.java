package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;

final class FingerprintDispositivoUtil {

    private static final HexFormat HEX = HexFormat.of();

    private FingerprintDispositivoUtil() {
    }

    static String derivar(final DispositivoSessaoComando dispositivo,
                          final ConfiguracaoDispositivo dispositivoProperties,
                          final HmacSha256PortaSaida hmacSha256) {
        String base = String.join("|",
                normalizarObrigatorio(dispositivo.plataforma(), "plataforma").toUpperCase(Locale.ROOT),
                normalizarOpcional(dispositivo.identificadorInstalacao()),
                normalizarOpcional(dispositivo.modelo()),
                normalizarOpcional(dispositivo.fabricante()),
                normalizarOpcional(dispositivo.sistemaOperacional()),
                normalizarOpcional(dispositivo.versaoSistema()),
                normalizarOpcional(dispositivo.versaoApp())
        );
        String segredo = dispositivoProperties.getToken().getSegredoHmac();
        if (segredo == null || segredo.trim().isEmpty()) {
            throw new IllegalStateException("identidade.dispositivo.token.segredo-hmac deve ser configurado");
        }
        try {
            byte[] resultado = Objects.requireNonNull(hmacSha256, "hmacSha256 é obrigatório")
                    .calcularHmacSha256(
                            segredo.getBytes(StandardCharsets.UTF_8),
                            base.getBytes(StandardCharsets.UTF_8)
                    );
            return HEX.formatHex(resultado);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Falha ao derivar fingerprint do dispositivo", ex);
        }
    }

    private static String normalizarObrigatorio(final String valor, final String campo) {
        String normalizado = normalizarOpcional(valor);
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return normalizado;
    }

    private static String normalizarOpcional(final String valor) {
        return valor == null ? "" : valor.trim();
    }
}
