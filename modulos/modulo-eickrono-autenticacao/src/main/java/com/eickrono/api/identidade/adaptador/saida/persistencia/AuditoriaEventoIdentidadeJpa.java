package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.AuditoriaEventoIdentidade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

/**
 * Entidade JPA que persiste eventos de auditoria da identidade.
 */
@Entity
@Table(name = "auditoria_eventos_identidade")
public class AuditoriaEventoIdentidadeJpa {

    private static final int COMPRIMENTO_MAXIMO_DETALHES = 2_000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo_evento", nullable = false)
    private String tipoEvento;

    @Column(name = "sujeito", nullable = false)
    private String sujeito;

    @Column(name = "registrado_em", nullable = false)
    private OffsetDateTime registradoEm;

    @Column(name = "detalhes", length = COMPRIMENTO_MAXIMO_DETALHES)
    private String detalhes;

    protected AuditoriaEventoIdentidadeJpa() {
    }

    AuditoriaEventoIdentidadeJpa(AuditoriaEventoIdentidade evento) {
        this.tipoEvento = evento.getTipoEvento();
        this.sujeito = evento.getSujeito();
        this.registradoEm = evento.getRegistradoEm();
        this.detalhes = evento.getDetalhes();
    }
}
