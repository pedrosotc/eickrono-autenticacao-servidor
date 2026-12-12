package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusCodigoVerificacao;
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
@Table(name = "codigo_verificacao")
public class CodigoVerificacaoJpa {

    private static final int COMPRIMENTO_MAXIMO_CODIGO_HASH = 128;

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registro_id", nullable = false)
    private RegistroDispositivoJpa registro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CanalVerificacao canal;

    @Column(nullable = false)
    private String destino;

    @Column(name = "codigo_hash", nullable = false, length = COMPRIMENTO_MAXIMO_CODIGO_HASH)
    private String codigoHash;

    @Column(nullable = false)
    private int tentativas;

    @Column(name = "tentativas_maximas", nullable = false)
    private int tentativasMaximas;

    @Column(nullable = false)
    private int reenvios;

    @Column(name = "reenvios_maximos", nullable = false)
    private int reenviosMaximos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCodigoVerificacao status;

    @Column(name = "enviado_em")
    private OffsetDateTime enviadoEm;

    @Column(name = "confirmado_em")
    private OffsetDateTime confirmadoEm;

    @Column(name = "expira_em", nullable = false)
    private OffsetDateTime expiraEm;

    protected CodigoVerificacaoJpa() {
    }

    CodigoVerificacaoJpa(CodigoVerificacao codigo, RegistroDispositivoJpa registro) {
        this.id = codigo.getId();
        atualizar(codigo, registro);
    }

    void atualizar(CodigoVerificacao codigo, RegistroDispositivoJpa registro) {
        this.registro = registro;
        this.canal = codigo.getCanal();
        this.destino = codigo.getDestino();
        this.codigoHash = codigo.getCodigoHash();
        this.tentativas = codigo.getTentativas();
        this.tentativasMaximas = codigo.getTentativasMaximas();
        this.reenvios = codigo.getReenvios();
        this.reenviosMaximos = codigo.getReenviosMaximos();
        this.status = codigo.getStatus();
        this.enviadoEm = codigo.getEnviadoEm().orElse(null);
        this.confirmadoEm = codigo.getConfirmadoEm().orElse(null);
        this.expiraEm = codigo.getExpiraEm();
    }

    UUID getId() {
        return id;
    }

    CodigoVerificacao paraDominio(RegistroDispositivo registroDominio) {
        return CodigoVerificacao.restaurar(
                id,
                registroDominio,
                canal,
                destino,
                codigoHash,
                tentativas,
                tentativasMaximas,
                reenvios,
                reenviosMaximos,
                status,
                enviadoEm,
                confirmadoEm,
                expiraEm
        );
    }
}
