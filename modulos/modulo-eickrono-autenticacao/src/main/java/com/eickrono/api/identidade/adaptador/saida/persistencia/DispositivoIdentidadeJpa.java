package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.StatusDispositivoIdentidade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.OffsetDateTime;

@Entity
@Table(
        name = "dispositivos_identidade",
        uniqueConstraints = @UniqueConstraint(name = "uk_dispositivos_identidade_usuario_fingerprint",
                columnNames = {"usuario_sub", "fingerprint"})
)
public class DispositivoIdentidadeJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_sub", nullable = false)
    private String usuarioSub;

    @Column(name = "pessoa_id_perfil")
    private Long pessoaIdPerfil;

    @Column(nullable = false)
    private String fingerprint;

    @Column(nullable = false)
    private String plataforma;

    @Column(name = "versao_app")
    private String versaoAplicativo;

    @Column(name = "chave_publica")
    private String chavePublica;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDispositivoIdentidade status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @Column(name = "ultimo_token_emitido_em")
    private OffsetDateTime ultimoTokenEmitidoEm;

    protected DispositivoIdentidadeJpa() {
    }

    DispositivoIdentidadeJpa(DispositivoIdentidade dispositivo) {
        this.id = dispositivo.getId();
        atualizar(dispositivo);
    }

    void atualizar(DispositivoIdentidade dispositivo) {
        this.usuarioSub = dispositivo.getUsuarioSub();
        this.pessoaIdPerfil = dispositivo.getPessoaIdPerfil().orElse(null);
        this.fingerprint = dispositivo.getFingerprint();
        this.plataforma = dispositivo.getPlataforma();
        this.versaoAplicativo = dispositivo.getVersaoAplicativo().orElse(null);
        this.chavePublica = dispositivo.getChavePublica().orElse(null);
        this.status = dispositivo.getStatus();
        this.criadoEm = dispositivo.getCriadoEm();
        this.atualizadoEm = dispositivo.getAtualizadoEm();
        this.ultimoTokenEmitidoEm = dispositivo.getUltimoTokenEmitidoEm().orElse(null);
    }

    Long getId() {
        return id;
    }

    DispositivoIdentidade paraDominio() {
        return DispositivoIdentidade.restaurar(
                id,
                usuarioSub,
                pessoaIdPerfil,
                fingerprint,
                plataforma,
                versaoAplicativo,
                chavePublica,
                status,
                criadoEm,
                atualizadoEm,
                ultimoTokenEmitidoEm
        );
    }
}
