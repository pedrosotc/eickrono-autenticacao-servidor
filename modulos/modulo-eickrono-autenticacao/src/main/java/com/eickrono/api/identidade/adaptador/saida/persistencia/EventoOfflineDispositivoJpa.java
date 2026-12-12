package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.EventoOfflineDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TipoEventoOfflineDispositivo;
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
@Table(name = "eventos_offline_dispositivo")
public class EventoOfflineDispositivoJpa {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispositivo_id", nullable = false)
    private DispositivoIdentidadeJpa dispositivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "token_id")
    private TokenDispositivoJpa token;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false)
    private TipoEventoOfflineDispositivo tipoEvento;

    @Column(columnDefinition = "TEXT")
    private String detalhes;

    @Column(name = "ocorrido_em", nullable = false)
    private OffsetDateTime ocorridoEm;

    @Column(name = "registrado_em", nullable = false)
    private OffsetDateTime registradoEm;

    protected EventoOfflineDispositivoJpa() {
    }

    EventoOfflineDispositivoJpa(EventoOfflineDispositivo evento,
                                DispositivoIdentidadeJpa dispositivo,
                                TokenDispositivoJpa token) {
        this.id = evento.getId();
        this.dispositivo = dispositivo;
        this.token = token;
        this.tipoEvento = evento.getTipoEvento();
        this.detalhes = evento.getDetalhes().orElse(null);
        this.ocorridoEm = evento.getOcorridoEm();
        this.registradoEm = evento.getRegistradoEm();
    }

    EventoOfflineDispositivo paraDominio() {
        return new EventoOfflineDispositivo(
                id,
                dispositivo.paraDominio(),
                token == null ? null : token.paraDominio(),
                tipoEvento,
                detalhes,
                ocorridoEm,
                registradoEm
        );
    }
}
