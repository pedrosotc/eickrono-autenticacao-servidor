package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Evento offline reportado pelo aplicativo ao backend.
 */
public class EventoOfflineDispositivo {

    private UUID id;

    private DispositivoIdentidade dispositivo;

    private TokenDispositivo token;

    private TipoEventoOfflineDispositivo tipoEvento;

    private String detalhes;

    private OffsetDateTime ocorridoEm;

    private OffsetDateTime registradoEm;

    public EventoOfflineDispositivo(UUID id,
                                    DispositivoIdentidade dispositivo,
                                    TokenDispositivo token,
                                    TipoEventoOfflineDispositivo tipoEvento,
                                    String detalhes,
                                    OffsetDateTime ocorridoEm,
                                    OffsetDateTime registradoEm) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.dispositivo = Objects.requireNonNull(dispositivo, "dispositivo é obrigatório");
        this.token = token;
        this.tipoEvento = Objects.requireNonNull(tipoEvento, "tipoEvento é obrigatório");
        this.detalhes = detalhes;
        this.ocorridoEm = Objects.requireNonNull(ocorridoEm, "ocorridoEm é obrigatório");
        this.registradoEm = Objects.requireNonNull(registradoEm, "registradoEm é obrigatório");
    }

    public UUID getId() {
        return id;
    }

    public DispositivoIdentidade getDispositivo() {
        return dispositivo;
    }

    public Optional<TokenDispositivo> getToken() {
        return Optional.ofNullable(token);
    }

    public TipoEventoOfflineDispositivo getTipoEvento() {
        return tipoEvento;
    }

    public Optional<String> getDetalhes() {
        return Optional.ofNullable(detalhes);
    }

    public OffsetDateTime getOcorridoEm() {
        return ocorridoEm;
    }

    public OffsetDateTime getRegistradoEm() {
        return registradoEm;
    }
}
