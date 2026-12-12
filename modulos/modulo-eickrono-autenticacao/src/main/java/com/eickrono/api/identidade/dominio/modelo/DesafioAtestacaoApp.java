package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Desafio efêmero emitido pelo backend para vincular a prova nativa a uma operação sensível.
 */
public class DesafioAtestacaoApp {

    private static final int COMPRIMENTO_MAXIMO_USUARIO_SUB = 255;
    private static final int COMPRIMENTO_MAXIMO_IP = 64;
    private static final int COMPRIMENTO_MAXIMO_USER_AGENT = 512;

    private String identificadorDesafio;

    private String desafioBase64;

    private OperacaoAtestacaoApp operacao;

    private PlataformaAtestacaoApp plataforma;

    private ProvedorAtestacaoApp provedorEsperado;

    private String usuarioSub;

    private Long pessoaIdPerfil;

    private UUID cadastroId;

    private UUID registroDispositivoId;

    private String ipSolicitante;

    private String userAgentSolicitante;

    private OffsetDateTime criadoEm;

    private OffsetDateTime expiraEm;

    private OffsetDateTime consumidoEm;

    public DesafioAtestacaoApp(final String identificadorDesafio,
                               final String desafioBase64,
                               final OperacaoAtestacaoApp operacao,
                               final PlataformaAtestacaoApp plataforma,
                               final String usuarioSub,
                               final Long pessoaIdPerfil,
                               final UUID cadastroId,
                               final UUID registroDispositivoId,
                               final String ipSolicitante,
                               final String userAgentSolicitante,
                               final OffsetDateTime criadoEm,
                               final OffsetDateTime expiraEm) {
        this.identificadorDesafio = Objects.requireNonNull(identificadorDesafio, "identificadorDesafio é obrigatório");
        this.desafioBase64 = Objects.requireNonNull(desafioBase64, "desafioBase64 é obrigatório");
        this.operacao = Objects.requireNonNull(operacao, "operacao é obrigatória");
        this.plataforma = Objects.requireNonNull(plataforma, "plataforma é obrigatória");
        this.provedorEsperado = Objects.requireNonNull(plataforma.getProvedorPadrao(), "provedorEsperado é obrigatório");
        this.usuarioSub = normalizar(usuarioSub, COMPRIMENTO_MAXIMO_USUARIO_SUB);
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.cadastroId = cadastroId;
        this.registroDispositivoId = registroDispositivoId;
        this.ipSolicitante = normalizar(ipSolicitante, COMPRIMENTO_MAXIMO_IP);
        this.userAgentSolicitante = normalizar(userAgentSolicitante, COMPRIMENTO_MAXIMO_USER_AGENT);
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.expiraEm = Objects.requireNonNull(expiraEm, "expiraEm é obrigatório");
    }

    public String getIdentificadorDesafio() {
        return identificadorDesafio;
    }

    public String getDesafioBase64() {
        return desafioBase64;
    }

    public OperacaoAtestacaoApp getOperacao() {
        return operacao;
    }

    public PlataformaAtestacaoApp getPlataforma() {
        return plataforma;
    }

    public ProvedorAtestacaoApp getProvedorEsperado() {
        return provedorEsperado;
    }

    public String getUsuarioSub() {
        return usuarioSub;
    }

    public Long getPessoaIdPerfil() {
        return pessoaIdPerfil;
    }

    public UUID getCadastroId() {
        return cadastroId;
    }

    public UUID getRegistroDispositivoId() {
        return registroDispositivoId;
    }

    public String getIpSolicitante() {
        return ipSolicitante;
    }

    public String getUserAgentSolicitante() {
        return userAgentSolicitante;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public OffsetDateTime getExpiraEm() {
        return expiraEm;
    }

    public OffsetDateTime getConsumidoEm() {
        return consumidoEm;
    }

    public boolean estaExpirado(final OffsetDateTime referencia) {
        return !expiraEm.isAfter(Objects.requireNonNull(referencia, "referencia é obrigatória"));
    }

    public boolean estaConsumido() {
        return consumidoEm != null;
    }

    public void marcarConsumido(final OffsetDateTime momento) {
        this.consumidoEm = Objects.requireNonNull(momento, "momento é obrigatório");
    }

    public static DesafioAtestacaoApp restaurar(final String identificadorDesafio,
                                                 final String desafioBase64,
                                                 final OperacaoAtestacaoApp operacao,
                                                 final PlataformaAtestacaoApp plataforma,
                                                 final ProvedorAtestacaoApp provedorEsperado,
                                                 final String usuarioSub,
                                                 final Long pessoaIdPerfil,
                                                 final UUID cadastroId,
                                                 final UUID registroDispositivoId,
                                                 final String ipSolicitante,
                                                 final String userAgentSolicitante,
                                                 final OffsetDateTime criadoEm,
                                                 final OffsetDateTime expiraEm,
                                                 final OffsetDateTime consumidoEm) {
        DesafioAtestacaoApp desafio = new DesafioAtestacaoApp(
                identificadorDesafio,
                desafioBase64,
                operacao,
                plataforma,
                usuarioSub,
                pessoaIdPerfil,
                cadastroId,
                registroDispositivoId,
                ipSolicitante,
                userAgentSolicitante,
                criadoEm,
                expiraEm
        );
        desafio.provedorEsperado = Objects.requireNonNull(provedorEsperado, "provedorEsperado é obrigatório");
        desafio.consumidoEm = consumidoEm;
        return desafio;
    }

    private static String normalizar(final String valor, final int limite) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.length() <= limite ? valor : valor.substring(0, limite);
    }
}
