package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.NivelLogAplicacao;

import com.eickrono.api.identidade.aplicacao.porta.entrada.ValidarTokenDispositivoPortaEntrada;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.TokenDispositivoRepositorioPortaSaida;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Serviço responsável pela emissão e validação de tokens de dispositivos.
 */
public class TokenDispositivoService implements ValidarTokenDispositivoPortaEntrada {

    private final TokenDispositivoRepositorioPortaSaida tokenRepositorio;
    private final ConfiguracaoDispositivo dispositivoProperties;
    private final Clock clock;
    private final HmacSha256PortaSaida hmacSha256;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;
    private final LogAplicacaoPortaSaida logAplicacao;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Base64.Encoder base64Encoder = Base64.getUrlEncoder().withoutPadding();
    private final HexFormat hexFormat = HexFormat.of();

    public TokenDispositivoService(TokenDispositivoRepositorioPortaSaida tokenRepositorio,
                                   ConfiguracaoDispositivo dispositivoProperties,
                                   Clock clock,
                                   HmacSha256PortaSaida hmacSha256,
                                   SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
                                   LogAplicacaoPortaSaida logAplicacao) {
        this.tokenRepositorio = tokenRepositorio;
        this.dispositivoProperties = dispositivoProperties;
        this.clock = clock;
        this.hmacSha256 = Objects.requireNonNull(hmacSha256, "hmacSha256 é obrigatório");
        this.sincronizacaoModeloMultiappService = sincronizacaoModeloMultiappService;
        this.logAplicacao = Objects.requireNonNull(logAplicacao, "logAplicacao é obrigatório");
    }

    public TokenEmitido emitirToken(RegistroDispositivo registro,
                                    DispositivoIdentidade dispositivo,
                                    String usuarioSub) {
        Objects.requireNonNull(registro, "registro é obrigatório");
        Objects.requireNonNull(dispositivo, "dispositivo é obrigatório");
        Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");

        revogarTokensAtivos(usuarioSub, MotivoRevogacaoToken.NOVO_DISPOSITIVO_CONFIRMANDO);

        OffsetDateTime agora = OffsetDateTime.now(clock);
        OffsetDateTime expiraEm = agora.plusHours(dispositivoProperties.getToken().getValidadeHoras());
        String tokenClaro = gerarTokenClaro();
        String hash = gerarHashToken(tokenClaro);

        TokenDispositivo entidade = new TokenDispositivo(
                UUID.randomUUID(),
                registro,
                dispositivo,
                hash,
                StatusTokenDispositivo.ATIVO,
                agora,
                expiraEm
        );
        tokenRepositorio.save(entidade);
        dispositivo.registrarTokenEmitido(agora);
        sincronizarDispositivoSeConfigurado(dispositivo);
        sincronizarTokenSeConfigurado(entidade);

        logAplicacao.registrar(
                TokenDispositivoService.class,
                NivelLogAplicacao.INFO,
                "Token de dispositivo emitido.");

        return new TokenEmitido(tokenClaro, entidade);
    }

    public void revogarTokensAtivos(String usuarioSub, MotivoRevogacaoToken motivo) {
        OffsetDateTime agora = OffsetDateTime.now(clock);
        List<TokenDispositivo> ativos = tokenRepositorio.findByUsuarioSubAndStatus(
                usuarioSub,
                StatusTokenDispositivo.ATIVO);
        for (TokenDispositivo token : ativos) {
            token.revogar(motivo, agora);
            tokenRepositorio.save(token);
            sincronizarTokenSeConfigurado(token);
            logAplicacao.registrar(
                    TokenDispositivoService.class,
                    NivelLogAplicacao.INFO,
                    "Token de dispositivo revogado. motivo={}",
                    motivo);
        }
    }

    public void revogarToken(TokenDispositivo token, MotivoRevogacaoToken motivo) {
        TokenDispositivo tokenObrigatorio = Objects.requireNonNull(token, "token é obrigatório");
        tokenObrigatorio.revogar(motivo, OffsetDateTime.now(clock));
        tokenRepositorio.save(tokenObrigatorio);
        sincronizarTokenSeConfigurado(tokenObrigatorio);
    }

    public Optional<TokenDispositivo> validarTokenAtivo(String usuarioSub, String tokenClaro) {
        return validarToken(usuarioSub, tokenClaro)
                .expiraEmOpt()
                .flatMap(expiraEm -> tokenRepositorio.findByUsuarioSubAndTokenHashAndStatus(
                        usuarioSub,
                        gerarHashToken(tokenClaro),
                        StatusTokenDispositivo.ATIVO))
                .filter(token -> token.estaAtivo(OffsetDateTime.now(clock)));
    }

    @Override
    public ResultadoValidacaoTokenDispositivo validarToken(String usuarioSub, String tokenClaro) {
        if (!temTexto(tokenClaro)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.AUSENTE, null);
        }
        String hash = gerarHashToken(tokenClaro);
        Optional<TokenDispositivo> tokenOpt = tokenRepositorio.findByUsuarioSubAndTokenHash(usuarioSub, hash);
        if (tokenOpt.isEmpty()) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.INVALIDO, null);
        }

        TokenDispositivo token = tokenOpt.orElseThrow();
        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (token.getStatus() == StatusTokenDispositivo.REVOGADO) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.REVOGADO, token.getExpiraEm());
        }
        if (!token.estaAtivo(agora)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.EXPIRADO, token.getExpiraEm());
        }
        return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.VALIDO, token.getExpiraEm());
    }

    @Override
    public ResultadoValidacaoTokenDispositivo validarTokenSemUsuario(String tokenClaro) {
        if (!temTexto(tokenClaro)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.AUSENTE, null);
        }
        String hash = gerarHashToken(tokenClaro);
        Optional<TokenDispositivo> tokenOpt = tokenRepositorio.findByTokenHash(hash);
        if (tokenOpt.isEmpty()) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.INVALIDO, null);
        }

        TokenDispositivo token = tokenOpt.orElseThrow();
        OffsetDateTime agora = OffsetDateTime.now(clock);
        if (token.getStatus() == StatusTokenDispositivo.REVOGADO) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.REVOGADO, token.getExpiraEm());
        }
        if (!token.estaAtivo(agora)) {
            return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.EXPIRADO, token.getExpiraEm());
        }
        return new ResultadoValidacaoTokenDispositivo(StatusValidacaoTokenDispositivo.VALIDO, token.getExpiraEm());
    }

    public Optional<TokenDispositivoValidado> validarTokenAtivoSemUsuario(final String tokenClaro) {
        if (!temTexto(tokenClaro)) {
            return Optional.empty();
        }
        String hash = gerarHashToken(tokenClaro);
        OffsetDateTime agora = OffsetDateTime.now(clock);
        return tokenRepositorio.findByTokenHash(hash)
                .filter(token -> token.getStatus() == StatusTokenDispositivo.ATIVO)
                .filter(token -> token.estaAtivo(agora))
                .map(token -> new TokenDispositivoValidado(token.getUsuarioSub(), token.getExpiraEm()));
    }

    public Optional<TokenDispositivoValidado> renovarExpiracaoTokenAtivoSemUsuario(final String tokenClaro) {
        if (!temTexto(tokenClaro)) {
            return Optional.empty();
        }
        String hash = gerarHashToken(tokenClaro);
        OffsetDateTime agora = OffsetDateTime.now(clock);
        return tokenRepositorio.findByTokenHash(hash)
                .filter(token -> token.getStatus() == StatusTokenDispositivo.ATIVO)
                .filter(token -> token.estaAtivo(agora))
                .map(token -> {
                    OffsetDateTime novaExpiracao = agora.plusHours(dispositivoProperties.getToken().getValidadeHoras());
                    token.renovarExpiracao(novaExpiracao);
                    tokenRepositorio.save(token);
                    sincronizarTokenSeConfigurado(token);
                    return new TokenDispositivoValidado(token.getUsuarioSub(), token.getExpiraEm());
                });
    }

    private String gerarTokenClaro() {
        byte[] buffer = new byte[dispositivoProperties.getToken().getTamanhoBytes()];
        secureRandom.nextBytes(buffer);
        return base64Encoder.encodeToString(buffer);
    }

    private String gerarHashToken(String tokenClaro) {
        String segredo = dispositivoProperties.getToken().getSegredoHmac();
        if (!temTexto(segredo)) {
            throw new IllegalStateException("identidade.dispositivo.token.segredo-hmac deve ser configurado");
        }
        try {
            byte[] resultado = hmacSha256.calcularHmacSha256(
                    segredo.getBytes(StandardCharsets.UTF_8),
                    tokenClaro.getBytes(StandardCharsets.UTF_8)
            );
            return hexFormat.formatHex(resultado);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao gerar hash do token de dispositivo", e);
        }
    }

    private static boolean temTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private void sincronizarDispositivoSeConfigurado(final DispositivoIdentidade dispositivo) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarDispositivoIdentidade(dispositivo);
        }
    }

    private void sincronizarTokenSeConfigurado(final TokenDispositivo token) {
        if (sincronizacaoModeloMultiappService != null) {
            sincronizacaoModeloMultiappService.sincronizarTokenDispositivo(token);
        }
    }

    public record TokenEmitido(String tokenClaro, TokenDispositivo entidade) {
    }

    public record TokenDispositivoValidado(String usuarioSub, OffsetDateTime expiraEm) {
    }
}
