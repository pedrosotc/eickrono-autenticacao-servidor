package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.DesafioAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.OperacaoAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.PlataformaAtestacaoApp;
import com.eickrono.api.identidade.dominio.modelo.ProvedorAtestacaoApp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.Objects;

/**
 * Registro JPA dos desafios de atestação emitidos para clientes móveis.
 */
@Entity
@Table(name = "atestacoes_app_desafios")
public class DesafioAtestacaoAppJpa {

    private static final int COMPRIMENTO_ID_DESAFIO = 36;
    private static final int COMPRIMENTO_DESAFIO_BASE64 = 128;
    private static final int COMPRIMENTO_ENUM_OPERACAO_PROVEDOR = 50;
    private static final int COMPRIMENTO_ENUM_PLATAFORMA = 20;
    private static final int COMPRIMENTO_USUARIO_SUB = 255;
    private static final int COMPRIMENTO_IP = 64;
    private static final int COMPRIMENTO_USER_AGENT = 512;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identificador_desafio", nullable = false, unique = true, length = COMPRIMENTO_ID_DESAFIO)
    private String identificadorDesafio;

    @Column(name = "desafio_base64", nullable = false, unique = true, length = COMPRIMENTO_DESAFIO_BASE64)
    private String desafioBase64;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = COMPRIMENTO_ENUM_OPERACAO_PROVEDOR)
    private OperacaoAtestacaoApp operacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = COMPRIMENTO_ENUM_PLATAFORMA)
    private PlataformaAtestacaoApp plataforma;

    @Enumerated(EnumType.STRING)
    @Column(name = "provedor_esperado", nullable = false, length = COMPRIMENTO_ENUM_OPERACAO_PROVEDOR)
    private ProvedorAtestacaoApp provedorEsperado;

    @Column(name = "usuario_sub", length = COMPRIMENTO_USUARIO_SUB)
    private String usuarioSub;

    @Column(name = "pessoa_id_perfil")
    private Long pessoaIdPerfil;

    @Column(name = "cadastro_id")
    private UUID cadastroId;

    @Column(name = "registro_dispositivo_id")
    private UUID registroDispositivoId;

    @Column(name = "ip_solicitante", length = COMPRIMENTO_IP)
    private String ipSolicitante;

    @Column(name = "user_agent_solicitante", length = COMPRIMENTO_USER_AGENT)
    private String userAgentSolicitante;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "expira_em", nullable = false)
    private OffsetDateTime expiraEm;

    @Column(name = "consumido_em")
    private OffsetDateTime consumidoEm;

    protected DesafioAtestacaoAppJpa() {
        // Construtor protegido para JPA.
    }

    DesafioAtestacaoAppJpa(DesafioAtestacaoApp desafio) {
        this.identificadorDesafio = desafio.getIdentificadorDesafio();
        this.desafioBase64 = desafio.getDesafioBase64();
        this.operacao = desafio.getOperacao();
        this.plataforma = desafio.getPlataforma();
        this.provedorEsperado = desafio.getProvedorEsperado();
        this.usuarioSub = desafio.getUsuarioSub();
        this.pessoaIdPerfil = desafio.getPessoaIdPerfil();
        this.cadastroId = desafio.getCadastroId();
        this.registroDispositivoId = desafio.getRegistroDispositivoId();
        this.ipSolicitante = desafio.getIpSolicitante();
        this.userAgentSolicitante = desafio.getUserAgentSolicitante();
        this.criadoEm = desafio.getCriadoEm();
        this.expiraEm = desafio.getExpiraEm();
        this.consumidoEm = desafio.getConsumidoEm();
    }

    DesafioAtestacaoApp paraDominio() {
        return DesafioAtestacaoApp.restaurar(
                identificadorDesafio,
                desafioBase64,
                operacao,
                plataforma,
                provedorEsperado,
                usuarioSub,
                pessoaIdPerfil,
                cadastroId,
                registroDispositivoId,
                ipSolicitante,
                userAgentSolicitante,
                criadoEm,
                expiraEm,
                consumidoEm
        );
    }

    void marcarConsumido(OffsetDateTime momento) {
        this.consumidoEm = Objects.requireNonNull(momento, "momento é obrigatório");
    }
}
