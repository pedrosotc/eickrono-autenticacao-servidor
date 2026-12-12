package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "recuperacoes_senha")
public class RecuperacaoSenhaJpa {

    private static final int COMPRIMENTO_SUBJECT_REMOTO = 255;
    private static final int COMPRIMENTO_EMAIL_PRINCIPAL = 255;
    private static final int COMPRIMENTO_HASH_CODIGO_EMAIL = 64;
    private static final int COMPRIMENTO_PROTOCOLO_SUPORTE = 40;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fluxo_id", nullable = false, unique = true)
    private UUID fluxoId;

    @Column(name = "subject_remoto", length = COMPRIMENTO_SUBJECT_REMOTO)
    private String subjectRemoto;

    @Column(name = "email_principal", nullable = false, length = COMPRIMENTO_EMAIL_PRINCIPAL)
    private String emailPrincipal;

    @Column(name = "codigo_email_hash", nullable = false, length = COMPRIMENTO_HASH_CODIGO_EMAIL)
    private String codigoEmailHash;

    @Column(name = "codigo_email_gerado_em", nullable = false)
    private OffsetDateTime codigoEmailGeradoEm;

    @Column(name = "codigo_email_expira_em", nullable = false)
    private OffsetDateTime codigoEmailExpiraEm;

    @Column(name = "protocolo_suporte", nullable = false, unique = true, length = COMPRIMENTO_PROTOCOLO_SUPORTE)
    private String protocoloSuporte;

    @Column(name = "tentativas_confirmacao_email", nullable = false)
    private int tentativasConfirmacaoEmail;

    @Column(name = "reenvios_email", nullable = false)
    private int reenviosEmail;

    @Column(name = "codigo_confirmado_em")
    private OffsetDateTime codigoConfirmadoEm;

    @Column(name = "senha_redefinida_em")
    private OffsetDateTime senhaRedefinidaEm;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected RecuperacaoSenhaJpa() {
    }

    RecuperacaoSenhaJpa(RecuperacaoSenha recuperacaoSenha) {
        this.id = recuperacaoSenha.getId();
        this.fluxoId = recuperacaoSenha.getFluxoId();
        this.subjectRemoto = recuperacaoSenha.getSubjectRemoto();
        this.emailPrincipal = recuperacaoSenha.getEmailPrincipal();
        this.codigoEmailHash = recuperacaoSenha.getCodigoEmailHash();
        this.codigoEmailGeradoEm = recuperacaoSenha.getCodigoEmailGeradoEm();
        this.codigoEmailExpiraEm = recuperacaoSenha.getCodigoEmailExpiraEm();
        this.protocoloSuporte = recuperacaoSenha.getProtocoloSuporte();
        this.tentativasConfirmacaoEmail = recuperacaoSenha.getTentativasConfirmacaoEmail();
        this.reenviosEmail = recuperacaoSenha.getReenviosEmail();
        this.codigoConfirmadoEm = recuperacaoSenha.getCodigoConfirmadoEm();
        this.senhaRedefinidaEm = recuperacaoSenha.getSenhaRedefinidaEm();
        this.criadoEm = recuperacaoSenha.getCriadoEm();
        this.atualizadoEm = recuperacaoSenha.getAtualizadoEm();
    }

    RecuperacaoSenha paraDominio() {
        return RecuperacaoSenha.restaurar(
                id,
                fluxoId,
                subjectRemoto,
                emailPrincipal,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                protocoloSuporte,
                tentativasConfirmacaoEmail,
                reenviosEmail,
                codigoConfirmadoEm,
                senhaRedefinidaEm,
                criadoEm,
                atualizadoEm
        );
    }
}
