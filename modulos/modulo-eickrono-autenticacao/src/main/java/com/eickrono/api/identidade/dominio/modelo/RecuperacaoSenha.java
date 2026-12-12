package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class RecuperacaoSenha {

    private Long id;

    private UUID fluxoId;

    private String subjectRemoto;

    private String emailPrincipal;

    private String codigoEmailHash;

    private OffsetDateTime codigoEmailGeradoEm;

    private OffsetDateTime codigoEmailExpiraEm;

    private String protocoloSuporte;

    private int tentativasConfirmacaoEmail;

    private int reenviosEmail;

    private OffsetDateTime codigoConfirmadoEm;

    private OffsetDateTime senhaRedefinidaEm;

    private OffsetDateTime criadoEm;

    private OffsetDateTime atualizadoEm;

    public RecuperacaoSenha(final UUID fluxoId,
                            final String subjectRemoto,
                            final String emailPrincipal,
                            final String codigoEmailHash,
                            final OffsetDateTime codigoEmailGeradoEm,
                            final OffsetDateTime codigoEmailExpiraEm,
                            final OffsetDateTime criadoEm,
                            final OffsetDateTime atualizadoEm) {
        this(
                null,
                fluxoId,
                subjectRemoto,
                emailPrincipal,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                gerarProtocoloSuporte(),
                0,
                0,
                null,
                null,
                criadoEm,
                atualizadoEm
        );
    }

    private RecuperacaoSenha(final Long id,
                             final UUID fluxoId,
                             final String subjectRemoto,
                             final String emailPrincipal,
                             final String codigoEmailHash,
                             final OffsetDateTime codigoEmailGeradoEm,
                             final OffsetDateTime codigoEmailExpiraEm,
                             final String protocoloSuporte,
                             final int tentativasConfirmacaoEmail,
                             final int reenviosEmail,
                             final OffsetDateTime codigoConfirmadoEm,
                             final OffsetDateTime senhaRedefinidaEm,
                             final OffsetDateTime criadoEm,
                             final OffsetDateTime atualizadoEm) {
        this.id = id;
        this.fluxoId = Objects.requireNonNull(fluxoId, "fluxoId é obrigatório");
        this.subjectRemoto = subjectRemoto;
        this.emailPrincipal = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório");
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.protocoloSuporte = Objects.requireNonNull(protocoloSuporte, "protocoloSuporte é obrigatório");
        this.tentativasConfirmacaoEmail = tentativasConfirmacaoEmail;
        this.reenviosEmail = reenviosEmail;
        this.codigoConfirmadoEm = codigoConfirmadoEm;
        this.senhaRedefinidaEm = senhaRedefinidaEm;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public static RecuperacaoSenha restaurar(final Long id,
                                              final UUID fluxoId,
                                              final String subjectRemoto,
                                              final String emailPrincipal,
                                              final String codigoEmailHash,
                                              final OffsetDateTime codigoEmailGeradoEm,
                                              final OffsetDateTime codigoEmailExpiraEm,
                                              final String protocoloSuporte,
                                              final int tentativasConfirmacaoEmail,
                                              final int reenviosEmail,
                                              final OffsetDateTime codigoConfirmadoEm,
                                              final OffsetDateTime senhaRedefinidaEm,
                                              final OffsetDateTime criadoEm,
                                              final OffsetDateTime atualizadoEm) {
        return new RecuperacaoSenha(
                id,
                fluxoId,
                subjectRemoto,
                emailPrincipal,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                protocoloSuporte,
                tentativasConfirmacaoEmail,
                reenviosEmail,
                codigoConfirmadoEm,
                senhaRedefinidaEm,
                criadoEm,
                atualizadoEm
        );
    }

    public Long getId() {
        return id;
    }

    public UUID getFluxoId() {
        return fluxoId;
    }

    public String getSubjectRemoto() {
        return subjectRemoto;
    }

    public String getEmailPrincipal() {
        return emailPrincipal;
    }

    public String getCodigoEmailHash() {
        return codigoEmailHash;
    }

    public OffsetDateTime getCodigoEmailGeradoEm() {
        return codigoEmailGeradoEm;
    }

    public OffsetDateTime getCodigoEmailExpiraEm() {
        return codigoEmailExpiraEm;
    }

    public String getProtocoloSuporte() {
        return protocoloSuporte;
    }

    public int getTentativasConfirmacaoEmail() {
        return tentativasConfirmacaoEmail;
    }

    public int getReenviosEmail() {
        return reenviosEmail;
    }

    public OffsetDateTime getCodigoConfirmadoEm() {
        return codigoConfirmadoEm;
    }

    public OffsetDateTime getSenhaRedefinidaEm() {
        return senhaRedefinidaEm;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public boolean codigoExpirado(final OffsetDateTime agora) {
        return codigoEmailExpiraEm != null && agora != null && agora.isAfter(codigoEmailExpiraEm);
    }

    public boolean codigoJaConfirmado() {
        return codigoConfirmadoEm != null;
    }

    public boolean senhaJaRedefinida() {
        return senhaRedefinidaEm != null;
    }

    public boolean ultrapassouReenviosEmail(final int reenviosMaximos) {
        return reenviosEmail >= reenviosMaximos;
    }

    public boolean possuiDestinoReal() {
        return subjectRemoto != null && !subjectRemoto.isBlank();
    }

    public void registrarTentativaConfirmacao(final OffsetDateTime atualizadoEm) {
        tentativasConfirmacaoEmail++;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void atualizarCodigoEmail(final String codigoEmailHash,
                                     final OffsetDateTime codigoEmailGeradoEm,
                                     final OffsetDateTime codigoEmailExpiraEm,
                                     final OffsetDateTime atualizadoEm) {
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.codigoConfirmadoEm = null;
        this.reenviosEmail++;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void marcarCodigoConfirmado(final OffsetDateTime atualizadoEm) {
        this.codigoConfirmadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
        this.atualizadoEm = atualizadoEm;
    }

    public void marcarSenhaRedefinida(final OffsetDateTime atualizadoEm) {
        this.senhaRedefinidaEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
        this.atualizadoEm = atualizadoEm;
    }

    private static String gerarProtocoloSuporte() {
        return "rec-" + UUID.randomUUID().toString().replace("-", "");
    }
}
