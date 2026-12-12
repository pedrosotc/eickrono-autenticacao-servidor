package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.CanalValidacaoTelefoneCadastro;
import com.eickrono.api.identidade.dominio.modelo.SexoPessoaCadastro;
import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import com.eickrono.api.identidade.dominio.modelo.TipoPessoaCadastro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "cadastros_conta")
public class CadastroContaJpa {

    private static final int COMPRIMENTO_PERFIL_SISTEMA_ID = 36;
    private static final int COMPRIMENTO_ENUM_CURTO = 16;
    private static final int COMPRIMENTO_USUARIO = 255;
    private static final int COMPRIMENTO_PAIS_NASCIMENTO = 8;
    private static final int COMPRIMENTO_TELEFONE = 32;
    private static final int COMPRIMENTO_STATUS = 32;
    private static final int COMPRIMENTO_HASH_CODIGO_EMAIL = 64;
    private static final int COMPRIMENTO_PROTOCOLO_SUPORTE = 40;
    private static final int COMPRIMENTO_SISTEMA_SOLICITANTE = 64;
    private static final int COMPRIMENTO_IP_SOLICITANTE = 64;
    private static final int COMPRIMENTO_USER_AGENT = 512;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cadastro_id", nullable = false, unique = true)
    private UUID cadastroId;

    @Column(name = "subject_remoto", nullable = false, unique = true)
    private String subjectRemoto;

    @Column(name = "pessoa_id_perfil")
    private Long pessoaIdPerfil;

    @Column(name = "usuario_id_perfil", length = COMPRIMENTO_PERFIL_SISTEMA_ID)
    private String perfilSistemaId;

    @Column(name = "nome_completo", nullable = false)
    private String nomeCompleto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pessoa", nullable = false, length = COMPRIMENTO_ENUM_CURTO)
    private TipoPessoaCadastro tipoPessoa;

    @Column(name = "nome_fantasia")
    private String nomeFantasia;

    @Column(name = "usuario", nullable = false, length = COMPRIMENTO_USUARIO)
    private String usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "sexo", length = COMPRIMENTO_ENUM_CURTO)
    private SexoPessoaCadastro sexo;

    @Column(name = "pais_nascimento", length = COMPRIMENTO_PAIS_NASCIMENTO)
    private String paisNascimento;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(name = "email_principal", nullable = false, unique = true)
    private String emailPrincipal;

    @Column(name = "telefone_principal", length = COMPRIMENTO_TELEFONE)
    private String telefonePrincipal;

    @Enumerated(EnumType.STRING)
    @Column(name = "canal_validacao_telefone", length = COMPRIMENTO_ENUM_CURTO)
    private CanalValidacaoTelefoneCadastro canalValidacaoTelefone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = COMPRIMENTO_STATUS)
    private StatusCadastroConta status;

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

    @Column(name = "email_confirmado_em")
    private OffsetDateTime emailConfirmadoEm;

    @Column(name = "sistema_solicitante", nullable = false, length = COMPRIMENTO_SISTEMA_SOLICITANTE)
    private String sistemaSolicitante;

    @Column(name = "ip_solicitante", length = COMPRIMENTO_IP_SOLICITANTE)
    private String ipSolicitante;

    @Column(name = "user_agent_solicitante", length = COMPRIMENTO_USER_AGENT)
    private String userAgentSolicitante;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected CadastroContaJpa() {
    }

    CadastroContaJpa(CadastroConta cadastroConta) {
        copiar(cadastroConta);
    }

    void atualizar(CadastroConta cadastroConta) {
        copiar(cadastroConta);
    }

    private void copiar(CadastroConta cadastroConta) {
        this.cadastroId = cadastroConta.getCadastroId();
        this.subjectRemoto = cadastroConta.getSubjectRemoto();
        this.pessoaIdPerfil = cadastroConta.getPessoaIdPerfil();
        this.perfilSistemaId = cadastroConta.getPerfilSistemaId();
        this.nomeCompleto = cadastroConta.getNomeCompleto();
        this.tipoPessoa = cadastroConta.getTipoPessoa();
        this.nomeFantasia = cadastroConta.getNomeFantasia();
        this.usuario = cadastroConta.getUsuario();
        this.sexo = cadastroConta.getSexo();
        this.paisNascimento = cadastroConta.getPaisNascimento();
        this.dataNascimento = cadastroConta.getDataNascimento();
        this.emailPrincipal = cadastroConta.getEmailPrincipal();
        this.telefonePrincipal = cadastroConta.getTelefonePrincipal();
        this.canalValidacaoTelefone = cadastroConta.getCanalValidacaoTelefone();
        this.status = cadastroConta.getStatus();
        this.codigoEmailHash = cadastroConta.getCodigoEmailHash();
        this.codigoEmailGeradoEm = cadastroConta.getCodigoEmailGeradoEm();
        this.codigoEmailExpiraEm = cadastroConta.getCodigoEmailExpiraEm();
        this.protocoloSuporte = cadastroConta.getProtocoloSuporte();
        this.tentativasConfirmacaoEmail = cadastroConta.getTentativasConfirmacaoEmail();
        this.reenviosEmail = cadastroConta.getReenviosEmail();
        this.emailConfirmadoEm = cadastroConta.getEmailConfirmadoEm();
        this.sistemaSolicitante = cadastroConta.getSistemaSolicitante();
        this.ipSolicitante = cadastroConta.getIpSolicitante();
        this.userAgentSolicitante = cadastroConta.getUserAgentSolicitante();
        this.criadoEm = cadastroConta.getCriadoEm();
        this.atualizadoEm = cadastroConta.getAtualizadoEm();
    }

    CadastroConta paraDominio() {
        return CadastroConta.restaurar(
                cadastroId,
                subjectRemoto,
                pessoaIdPerfil,
                perfilSistemaId,
                tipoPessoa,
                nomeCompleto,
                nomeFantasia,
                usuario,
                sexo,
                paisNascimento,
                dataNascimento,
                emailPrincipal,
                telefonePrincipal,
                canalValidacaoTelefone,
                status,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                protocoloSuporte,
                tentativasConfirmacaoEmail,
                reenviosEmail,
                emailConfirmadoEm,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                criadoEm,
                atualizadoEm
        );
    }
}
