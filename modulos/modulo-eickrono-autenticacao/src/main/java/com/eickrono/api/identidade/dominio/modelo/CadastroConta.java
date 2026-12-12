package com.eickrono.api.identidade.dominio.modelo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class CadastroConta {

    private UUID cadastroId;

    private String subjectRemoto;

    private Long pessoaIdPerfil;

    private String perfilSistemaId;

    private String nomeCompleto;

    private TipoPessoaCadastro tipoPessoa;

    private String nomeFantasia;

    private String usuario;

    private SexoPessoaCadastro sexo;

    private String paisNascimento;

    private LocalDate dataNascimento;

    private String emailPrincipal;

    private String telefonePrincipal;

    private CanalValidacaoTelefoneCadastro canalValidacaoTelefone;

    private StatusCadastroConta status;

    private String codigoEmailHash;

    private OffsetDateTime codigoEmailGeradoEm;

    private OffsetDateTime codigoEmailExpiraEm;

    private String protocoloSuporte;

    private int tentativasConfirmacaoEmail;

    private int reenviosEmail;

    private OffsetDateTime emailConfirmadoEm;

    private String sistemaSolicitante;

    private String ipSolicitante;

    private String userAgentSolicitante;

    private OffsetDateTime criadoEm;

    private OffsetDateTime atualizadoEm;

    public CadastroConta(final UUID cadastroId,
                         final String subjectRemoto,
                         final TipoPessoaCadastro tipoPessoa,
                         final String nomeCompleto,
                         final String nomeFantasia,
                         final String usuario,
                         final SexoPessoaCadastro sexo,
                         final String paisNascimento,
                         final LocalDate dataNascimento,
                         final String emailPrincipal,
                         final String telefonePrincipal,
                         final CanalValidacaoTelefoneCadastro canalValidacaoTelefone,
                         final String codigoEmailHash,
                         final OffsetDateTime codigoEmailGeradoEm,
                         final OffsetDateTime codigoEmailExpiraEm,
                         final String sistemaSolicitante,
                         final String ipSolicitante,
                         final String userAgentSolicitante,
                         final OffsetDateTime criadoEm,
                         final OffsetDateTime atualizadoEm) {
        this(
                cadastroId,
                subjectRemoto,
                null,
                null,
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
                StatusCadastroConta.PENDENTE_EMAIL,
                codigoEmailHash,
                codigoEmailGeradoEm,
                codigoEmailExpiraEm,
                gerarProtocoloSuporte(),
                0,
                0,
                null,
                sistemaSolicitante,
                ipSolicitante,
                userAgentSolicitante,
                criadoEm,
                atualizadoEm
        );
    }

    private CadastroConta(final UUID cadastroId,
                          final String subjectRemoto,
                          final Long pessoaIdPerfil,
                          final String perfilSistemaId,
                          final TipoPessoaCadastro tipoPessoa,
                          final String nomeCompleto,
                          final String nomeFantasia,
                          final String usuario,
                          final SexoPessoaCadastro sexo,
                          final String paisNascimento,
                          final LocalDate dataNascimento,
                          final String emailPrincipal,
                          final String telefonePrincipal,
                          final CanalValidacaoTelefoneCadastro canalValidacaoTelefone,
                          final StatusCadastroConta status,
                          final String codigoEmailHash,
                          final OffsetDateTime codigoEmailGeradoEm,
                          final OffsetDateTime codigoEmailExpiraEm,
                          final String protocoloSuporte,
                          final int tentativasConfirmacaoEmail,
                          final int reenviosEmail,
                          final OffsetDateTime emailConfirmadoEm,
                          final String sistemaSolicitante,
                          final String ipSolicitante,
                          final String userAgentSolicitante,
                          final OffsetDateTime criadoEm,
                          final OffsetDateTime atualizadoEm) {
        this.cadastroId = Objects.requireNonNull(cadastroId, "cadastroId é obrigatório");
        this.subjectRemoto = Objects.requireNonNull(subjectRemoto, "subjectRemoto é obrigatório");
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.perfilSistemaId = perfilSistemaId;
        this.tipoPessoa = Objects.requireNonNull(tipoPessoa, "tipoPessoa é obrigatório");
        this.nomeCompleto = Objects.requireNonNull(nomeCompleto, "nomeCompleto é obrigatório");
        this.nomeFantasia = nomeFantasia;
        this.usuario = Objects.requireNonNull(usuario, "usuario é obrigatório");
        this.sexo = sexo;
        this.paisNascimento = paisNascimento;
        this.dataNascimento = dataNascimento;
        this.emailPrincipal = Objects.requireNonNull(emailPrincipal, "emailPrincipal é obrigatório");
        this.telefonePrincipal = telefonePrincipal;
        this.canalValidacaoTelefone = canalValidacaoTelefone;
        this.status = Objects.requireNonNull(status, "status é obrigatório");
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.protocoloSuporte = Objects.requireNonNull(protocoloSuporte, "protocoloSuporte é obrigatório");
        this.tentativasConfirmacaoEmail = tentativasConfirmacaoEmail;
        this.reenviosEmail = reenviosEmail;
        this.emailConfirmadoEm = emailConfirmadoEm;
        this.sistemaSolicitante = Objects.requireNonNull(sistemaSolicitante, "sistemaSolicitante é obrigatório");
        this.ipSolicitante = ipSolicitante;
        this.userAgentSolicitante = userAgentSolicitante;
        this.criadoEm = Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public static CadastroConta restaurar(final UUID cadastroId,
                                          final String subjectRemoto,
                                          final Long pessoaIdPerfil,
                                          final String perfilSistemaId,
                                          final TipoPessoaCadastro tipoPessoa,
                                          final String nomeCompleto,
                                          final String nomeFantasia,
                                          final String usuario,
                                          final SexoPessoaCadastro sexo,
                                          final String paisNascimento,
                                          final LocalDate dataNascimento,
                                          final String emailPrincipal,
                                          final String telefonePrincipal,
                                          final CanalValidacaoTelefoneCadastro canalValidacaoTelefone,
                                          final StatusCadastroConta status,
                                          final String codigoEmailHash,
                                          final OffsetDateTime codigoEmailGeradoEm,
                                          final OffsetDateTime codigoEmailExpiraEm,
                                          final String protocoloSuporte,
                                          final int tentativasConfirmacaoEmail,
                                          final int reenviosEmail,
                                          final OffsetDateTime emailConfirmadoEm,
                                          final String sistemaSolicitante,
                                          final String ipSolicitante,
                                          final String userAgentSolicitante,
                                          final OffsetDateTime criadoEm,
                                          final OffsetDateTime atualizadoEm) {
        return new CadastroConta(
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

    public UUID getCadastroId() {
        return cadastroId;
    }

    public String getSubjectRemoto() {
        return subjectRemoto;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public Long getPessoaIdPerfil() {
        return pessoaIdPerfil;
    }

    public String getPerfilSistemaId() {
        return perfilSistemaId;
    }

    public String getEmailPrincipal() {
        return emailPrincipal;
    }

    public TipoPessoaCadastro getTipoPessoa() {
        return tipoPessoa;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public String getUsuario() {
        return usuario;
    }

    public SexoPessoaCadastro getSexo() {
        return sexo;
    }

    public String getPaisNascimento() {
        return paisNascimento;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getTelefonePrincipal() {
        return telefonePrincipal;
    }

    public CanalValidacaoTelefoneCadastro getCanalValidacaoTelefone() {
        return canalValidacaoTelefone;
    }

    public StatusCadastroConta getStatus() {
        return status;
    }

    public String getCodigoEmailHash() {
        return codigoEmailHash;
    }

    public OffsetDateTime getCodigoEmailGeradoEm() {
        return codigoEmailGeradoEm;
    }

    public OffsetDateTime getCodigoEmailExpiraEm() {
        return codigoEmailExpiraEm;
    }

    public String getProtocoloSuporte() {
        return protocoloSuporte;
    }

    public int getTentativasConfirmacaoEmail() {
        return tentativasConfirmacaoEmail;
    }

    public int getReenviosEmail() {
        return reenviosEmail;
    }

    public OffsetDateTime getEmailConfirmadoEm() {
        return emailConfirmadoEm;
    }

    public String getSistemaSolicitante() {
        return sistemaSolicitante;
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

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    private static String gerarProtocoloSuporte() {
        return "cad-" + UUID.randomUUID().toString().replace("-", "");
    }

    public boolean emailJaConfirmado() {
        return status == StatusCadastroConta.EMAIL_CONFIRMADO;
    }

    public boolean codigoEmailExpirado(final OffsetDateTime instante) {
        return codigoEmailExpiraEm.isBefore(Objects.requireNonNull(instante, "instante é obrigatório"));
    }

    public void registrarTentativaConfirmacao(final OffsetDateTime atualizadoEm) {
        this.tentativasConfirmacaoEmail += 1;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void marcarEmailConfirmado(final OffsetDateTime confirmadoEm) {
        OffsetDateTime instante = Objects.requireNonNull(confirmadoEm, "confirmadoEm é obrigatório");
        this.status = StatusCadastroConta.EMAIL_CONFIRMADO;
        this.emailConfirmadoEm = instante;
        this.atualizadoEm = instante;
    }

    public boolean ultrapassouReenviosEmail(final int reenviosMaximos) {
        return reenviosEmail >= reenviosMaximos;
    }

    public void atualizarCodigoEmail(final String codigoEmailHash,
                                     final OffsetDateTime codigoEmailGeradoEm,
                                     final OffsetDateTime codigoEmailExpiraEm,
                                     final OffsetDateTime atualizadoEm) {
        this.codigoEmailHash = Objects.requireNonNull(codigoEmailHash, "codigoEmailHash é obrigatório");
        this.codigoEmailGeradoEm = Objects.requireNonNull(
                codigoEmailGeradoEm, "codigoEmailGeradoEm é obrigatório");
        this.codigoEmailExpiraEm = Objects.requireNonNull(
                codigoEmailExpiraEm, "codigoEmailExpiraEm é obrigatório");
        this.reenviosEmail += 1;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void definirPessoaIdPerfil(final Long pessoaIdPerfil, final OffsetDateTime atualizadoEm) {
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }

    public void definirProvisionamentoPerfil(final Long pessoaIdPerfil,
                                             final String perfilSistemaId,
                                             final OffsetDateTime atualizadoEm) {
        this.pessoaIdPerfil = pessoaIdPerfil;
        this.perfilSistemaId = perfilSistemaId;
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm, "atualizadoEm é obrigatório");
    }
}
