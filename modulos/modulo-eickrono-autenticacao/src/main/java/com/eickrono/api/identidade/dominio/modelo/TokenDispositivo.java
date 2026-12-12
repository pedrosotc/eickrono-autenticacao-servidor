package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Token opaco emitido para um dispositivo autorizado.
 */
public class TokenDispositivo {

    private UUID id;

    private RegistroDispositivo registro;

    private DispositivoIdentidade dispositivo;

    private String tokenHash;

    private StatusTokenDispositivo status;

    private OffsetDateTime emitidoEm;

    private OffsetDateTime expiraEm;

    private OffsetDateTime revogadoEm;

    private MotivoRevogacaoToken motivoRevogacao;

    public TokenDispositivo(UUID id,
                            RegistroDispositivo registro,
                            DispositivoIdentidade dispositivo,
                            String tokenHash,
                            StatusTokenDispositivo status,
                            OffsetDateTime emitidoEm,
                            OffsetDateTime expiraEm) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.registro = Objects.requireNonNull(registro, "registro é obrigatório");
        this.dispositivo = dispositivo;
        this.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash é obrigatório");
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.emitidoEm = Objects.requireNonNull(emitidoEm, "emitidoEm é obrigatório");
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm é obrigatório");
    }

    public static TokenDispositivo restaurar(UUID id,
                                             RegistroDispositivo registro,
                                             DispositivoIdentidade dispositivo,
                                             String tokenHash,
                                             StatusTokenDispositivo status,
                                             OffsetDateTime emitidoEm,
                                             OffsetDateTime expiraEm,
                                             OffsetDateTime revogadoEm,
                                             MotivoRevogacaoToken motivoRevogacao) {
        TokenDispositivo token = new TokenDispositivo(id, registro, dispositivo, tokenHash, status, emitidoEm, expiraEm);
        token.revogadoEm = revogadoEm;
        token.motivoRevogacao = motivoRevogacao;
        return token;
    }

    public TokenDispositivo(final UUID id,
                            final RegistroDispositivo registro,
                            final DispositivoIdentidade dispositivo,
                            final String usuarioSub,
                            final String fingerprint,
                            final String plataforma,
                            final String versaoAplicativo,
                            final String tokenHash,
                            final StatusTokenDispositivo status,
                            final OffsetDateTime emitidoEm,
                            final OffsetDateTime expiraEm) {
        this(id, registro, dispositivo, tokenHash, status, emitidoEm, expiraEm);
    }

    public UUID getId() {
        return id;
    }

    public RegistroDispositivo getRegistro() {
        return registro;
    }

    public Optional<DispositivoIdentidade> getDispositivo() {
        return Optional.ofNullable(dispositivo);
    }

    public String getUsuarioSub() {
        return registro.getUsuarioSub().orElse(null);
    }

    public String getFingerprint() {
        return dispositivo != null ? dispositivo.getFingerprint() : registro.getFingerprint();
    }

    public String getPlataforma() {
        return dispositivo != null ? dispositivo.getPlataforma() : registro.getPlataforma();
    }

    public Optional<String> getVersaoAplicativo() {
        return dispositivo != null
                ? dispositivo.getVersaoAplicativo()
                : registro.getVersaoAplicativo();
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public StatusTokenDispositivo getStatus() {
        return status;
    }

    public OffsetDateTime getEmitidoEm() {
        return emitidoEm;
    }

    public OffsetDateTime getExpiraEm() {
        return expiraEm;
    }

    public Optional<OffsetDateTime> getRevogadoEm() {
        return Optional.ofNullable(revogadoEm);
    }

    public Optional<MotivoRevogacaoToken> getMotivoRevogacao() {
        return Optional.ofNullable(motivoRevogacao);
    }

    public boolean estaAtivo(OffsetDateTime agora) {
        return status == StatusTokenDispositivo.ATIVO && expiraEm.isAfter(agora);
    }

    public void renovarExpiracao(OffsetDateTime novaExpiracao) {
        this.expiraEm = Objects.requireNonNull(novaExpiracao, "novaExpiracao é obrigatória");
    }

    public void revogar(MotivoRevogacaoToken motivo, OffsetDateTime momento) {
        this.status = StatusTokenDispositivo.REVOGADO;
        this.motivoRevogacao = motivo;
        this.revogadoEm = momento;
    }
}
