package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Representa um código de verificação enviado por SMS ou e-mail.
 */
public class CodigoVerificacao {

    private UUID id;

    private RegistroDispositivo registro;

    private CanalVerificacao canal;

    private String destino;

    private String codigoHash;

    private int tentativas;

    private int tentativasMaximas;

    private int reenvios;

    private int reenviosMaximos;

    private StatusCodigoVerificacao status;

    private OffsetDateTime enviadoEm;

    private OffsetDateTime confirmadoEm;

    private OffsetDateTime expiraEm;

    public CodigoVerificacao(UUID id,
                             CanalVerificacao canal,
                             String destino,
                             String codigoHash,
                             int tentativasMaximas,
                             int reenviosMaximos,
                             StatusCodigoVerificacao status,
                             OffsetDateTime enviadoEm,
                             OffsetDateTime expiraEm) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.canal = Objects.requireNonNull(canal, "canal é obrigatório");
        this.destino = Objects.requireNonNull(destino, "destino é obrigatório");
        this.codigoHash = Objects.requireNonNull(codigoHash, "codigoHash é obrigatório");
        this.tentativasMaximas = tentativasMaximas;
        this.reenviosMaximos = reenviosMaximos;
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.enviadoEm = enviadoEm;
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm é obrigatório");
        this.tentativas = 0;
        this.reenvios = 0;
    }

    public static CodigoVerificacao restaurar(UUID id,
                                              RegistroDispositivo registro,
                                              CanalVerificacao canal,
                                              String destino,
                                              String codigoHash,
                                              int tentativas,
                                              int tentativasMaximas,
                                              int reenvios,
                                              int reenviosMaximos,
                                              StatusCodigoVerificacao status,
                                              OffsetDateTime enviadoEm,
                                              OffsetDateTime confirmadoEm,
                                              OffsetDateTime expiraEm) {
        CodigoVerificacao codigo = new CodigoVerificacao(
                id, canal, destino, codigoHash, tentativasMaximas, reenviosMaximos, status, enviadoEm, expiraEm);
        codigo.registro = registro;
        codigo.tentativas = tentativas;
        codigo.reenvios = reenvios;
        codigo.confirmadoEm = confirmadoEm;
        return codigo;
    }

    public UUID getId() {
        return id;
    }

    public CanalVerificacao getCanal() {
        return canal;
    }

    public String getDestino() {
        return destino;
    }

    public String getCodigoHash() {
        return codigoHash;
    }

    public int getTentativas() {
        return tentativas;
    }

    public int getTentativasMaximas() {
        return tentativasMaximas;
    }

    public int getReenvios() {
        return reenvios;
    }

    public int getReenviosMaximos() {
        return reenviosMaximos;
    }

    public StatusCodigoVerificacao getStatus() {
        return status;
    }

    public Optional<OffsetDateTime> getEnviadoEm() {
        return Optional.ofNullable(enviadoEm);
    }

    public Optional<OffsetDateTime> getConfirmadoEm() {
        return Optional.ofNullable(confirmadoEm);
    }

    public OffsetDateTime getExpiraEm() {
        return expiraEm;
    }

    public RegistroDispositivo getRegistro() {
        return registro;
    }

    void definirRegistro(RegistroDispositivo registroDispositivo) {
        this.registro = registroDispositivo;
    }

    public void atualizarCodigo(String novoHash, OffsetDateTime novoEnvio, OffsetDateTime novaExpiracao) {
        this.codigoHash = Objects.requireNonNull(novoHash, "novoHash é obrigatório");
        this.enviadoEm = Objects.requireNonNull(novoEnvio, "novoEnvio é obrigatório");
        this.expiraEm = Objects.requireNonNull(novaExpiracao, "novaExpiracao é obrigatória");
        this.tentativas = 0;
        this.reenvios += 1;
        this.status = StatusCodigoVerificacao.PENDENTE;
    }

    public void registrarTentativaInvalida() {
        this.tentativas += 1;
        if (tentativas >= tentativasMaximas) {
            this.status = StatusCodigoVerificacao.BLOQUEADO;
        }
    }

    public void marcarComoConfirmado(OffsetDateTime momento) {
        this.status = StatusCodigoVerificacao.CONFIRMADO;
        this.confirmadoEm = momento;
    }

    public void marcarComoExpirado() {
        this.status = StatusCodigoVerificacao.EXPIRADO;
    }

    public boolean ultrapassouReenvios() {
        return reenvios >= reenviosMaximos;
    }

    public boolean expirado(OffsetDateTime agora) {
        return expiraEm.isBefore(agora);
    }
}
