package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Identidade explícita do aparelho vinculada à pessoa.
 */
public class DispositivoIdentidade {

    private Long id;

    private String usuarioSub;

    private Long pessoaIdPerfil;

    private String fingerprint;

    private String plataforma;

    private String versaoAplicativo;

    private String chavePublica;

    private StatusDispositivoIdentidade status;

    private OffsetDateTime criadoEm;

    private OffsetDateTime atualizadoEm;

    private OffsetDateTime ultimoTokenEmitidoEm;

    public DispositivoIdentidade(String usuarioSub,
                                 Long pessoaIdPerfil,
                                 String fingerprint,
                                 String plataforma,
                                 String versaoAplicativo,
                                 String chavePublica,
                                 StatusDispositivoIdentidade status,
                                 OffsetDateTime criadoEm,
                                 OffsetDateTime atualizadoEm) {
        this.usuarioSub = Objects.requireNonNull(usuarioSub, "usuarioSub é obrigatório");
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.fingerprint = Objects.requireNonNull(fingerprint, "fingerprint é obrigatório");
        this.plataforma = Objects.requireNonNull(plataforma, "plataforma é obrigatória");
        this.versaoAplicativo = versaoAplicativo;
        this.chavePublica = chavePublica;
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public static DispositivoIdentidade restaurar(Long id,
                                                  String usuarioSub,
                                                  Long pessoaIdPerfil,
                                                  String fingerprint,
                                                  String plataforma,
                                                  String versaoAplicativo,
                                                  String chavePublica,
                                                  StatusDispositivoIdentidade status,
                                                  OffsetDateTime criadoEm,
                                                  OffsetDateTime atualizadoEm,
                                                  OffsetDateTime ultimoTokenEmitidoEm) {
        DispositivoIdentidade dispositivo = new DispositivoIdentidade(
                usuarioSub,
                pessoaIdPerfil,
                fingerprint,
                plataforma,
                versaoAplicativo,
                chavePublica,
                status,
                criadoEm,
                atualizadoEm);
        dispositivo.id = id;
        dispositivo.ultimoTokenEmitidoEm = ultimoTokenEmitidoEm;
        return dispositivo;
    }

    public DispositivoIdentidade(final Pessoa pessoa,
                                 final String fingerprint,
                                 final String plataforma,
                                 final String versaoAplicativo,
                                 final String chavePublica,
                                 final StatusDispositivoIdentidade status,
                                 final OffsetDateTime criadoEm,
                                 final OffsetDateTime atualizadoEm) {
        this(
                Objects.requireNonNull(pessoa, "pessoa é obrigatória").getSub(),
                pessoa.getId(),
                fingerprint,
                plataforma,
                versaoAplicativo,
                chavePublica,
                status,
                criadoEm,
                atualizadoEm
        );
    }

    public Long getId() {
        return id;
    }

    public String getUsuarioSub() {
        return usuarioSub;
    }

    public Optional<Long> getPessoaIdPerfil() {
        return Optional.ofNullable(pessoaIdPerfil);
    }

    public String getFingerprint() {
        return fingerprint;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public Optional<String> getVersaoAplicativo() {
        return Optional.ofNullable(versaoAplicativo);
    }

    public Optional<String> getChavePublica() {
        return Optional.ofNullable(chavePublica);
    }

    public StatusDispositivoIdentidade getStatus() {
        return status;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public Optional<OffsetDateTime> getUltimoTokenEmitidoEm() {
        return Optional.ofNullable(ultimoTokenEmitidoEm);
    }

    public void atualizarMetadados(String novaPlataforma,
                                   String novaVersaoAplicativo,
                                   String novaChavePublica,
                                   OffsetDateTime momento) {
        this.plataforma = Objects.requireNonNull(novaPlataforma, "plataforma é obrigatória");
        this.versaoAplicativo = novaVersaoAplicativo;
        this.chavePublica = novaChavePublica;
        this.atualizadoEm = Objects.requireNonNull(momento, "momento é obrigatório");
    }

    public void atualizarPessoaIdPerfil(final Long novaPessoaIdPerfil, final OffsetDateTime momento) {
        if (novaPessoaIdPerfil == null || Objects.equals(this.pessoaIdPerfil, novaPessoaIdPerfil)) {
            return;
        }
        this.pessoaIdPerfil = novaPessoaIdPerfil;
        this.atualizadoEm = Objects.requireNonNull(momento, "momento é obrigatório");
    }

    public void registrarTokenEmitido(OffsetDateTime momento) {
        OffsetDateTime instante = Objects.requireNonNull(momento, "momento é obrigatório");
        this.ultimoTokenEmitidoEm = instante;
        this.atualizadoEm = instante;
    }

    public boolean estaConfiavel() {
        return status == StatusDispositivoIdentidade.ATIVO;
    }
}
