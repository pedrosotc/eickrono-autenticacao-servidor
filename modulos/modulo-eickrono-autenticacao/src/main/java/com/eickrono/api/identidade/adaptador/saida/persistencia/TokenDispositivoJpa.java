package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "token_dispositivo")
public class TokenDispositivoJpa {

    private static final int COMPRIMENTO_MAXIMO_TOKEN_HASH = 128;

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registro_id", nullable = false)
    private RegistroDispositivoJpa registro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispositivo_id")
    private DispositivoIdentidadeJpa dispositivo;

    @Column(name = "token_hash", nullable = false, length = COMPRIMENTO_MAXIMO_TOKEN_HASH, unique = true)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTokenDispositivo status;

    @Column(name = "emitido_em", nullable = false)
    private OffsetDateTime emitidoEm;

    @Column(name = "expira_em", nullable = false)
    private OffsetDateTime expiraEm;

    @Column(name = "revogado_em")
    private OffsetDateTime revogadoEm;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_revogacao")
    private MotivoRevogacaoToken motivoRevogacao;

    protected TokenDispositivoJpa() {
    }

    TokenDispositivoJpa(TokenDispositivo token,
                        RegistroDispositivoJpa registro,
                        DispositivoIdentidadeJpa dispositivo) {
        this.id = token.getId();
        atualizar(token, registro, dispositivo);
    }

    void atualizar(TokenDispositivo token,
                   RegistroDispositivoJpa registro,
                   DispositivoIdentidadeJpa dispositivo) {
        this.registro = registro;
        this.dispositivo = dispositivo;
        this.tokenHash = token.getTokenHash();
        this.status = token.getStatus();
        this.emitidoEm = token.getEmitidoEm();
        this.expiraEm = token.getExpiraEm();
        this.revogadoEm = token.getRevogadoEm().orElse(null);
        this.motivoRevogacao = token.getMotivoRevogacao().orElse(null);
    }

    TokenDispositivo paraDominio() {
        return TokenDispositivo.restaurar(
                id,
                registro.paraDominio(),
                dispositivo == null ? null : dispositivo.paraDominio(),
                tokenHash,
                status,
                emitidoEm,
                expiraEm,
                revogadoEm,
                motivoRevogacao
        );
    }
}
