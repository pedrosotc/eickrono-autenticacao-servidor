package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "vinculos_organizacionais")
public class VinculoOrganizacionalJpa {

    private static final int COMPRIMENTO_PERFIL_SISTEMA_ID = 64;
    private static final int COMPRIMENTO_ID_ORGANIZACAO = 128;
    private static final int COMPRIMENTO_NOME_ORGANIZACAO = 255;
    private static final int COMPRIMENTO_CODIGO_CONVITE = 128;
    private static final int COMPRIMENTO_EMAIL_CONVIDADO = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cadastro_id", nullable = false, unique = true)
    private UUID cadastroId;

    @Column(name = "pessoa_id_perfil", nullable = false)
    private Long pessoaIdPerfil;

    @Column(name = "usuario_id_perfil", nullable = false, length = COMPRIMENTO_PERFIL_SISTEMA_ID)
    private String perfilSistemaId;

    @Column(name = "organizacao_id", nullable = false, length = COMPRIMENTO_ID_ORGANIZACAO)
    private String organizacaoId;

    @Column(name = "nome_organizacao", nullable = false, length = COMPRIMENTO_NOME_ORGANIZACAO)
    private String nomeOrganizacao;

    @Column(name = "convite_codigo", nullable = false, length = COMPRIMENTO_CODIGO_CONVITE)
    private String conviteCodigo;

    @Column(name = "email_convidado", length = COMPRIMENTO_EMAIL_CONVIDADO)
    private String emailConvidado;

    @Column(name = "exige_conta_separada", nullable = false)
    private boolean exigeContaSeparada;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected VinculoOrganizacionalJpa() {
    }

    VinculoOrganizacional paraDominio() {
        return new VinculoOrganizacional(
                cadastroId,
                pessoaIdPerfil,
                perfilSistemaId,
                organizacaoId,
                nomeOrganizacao,
                conviteCodigo,
                emailConvidado,
                exigeContaSeparada,
                criadoEm
        );
    }
}
