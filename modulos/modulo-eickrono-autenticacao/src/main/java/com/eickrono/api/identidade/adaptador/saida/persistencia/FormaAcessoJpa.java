package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "pessoas_formas_acesso")
public class FormaAcessoJpa {

    private static final int COMPRIMENTO_MAXIMO_URL_AVATAR = 2048;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private PessoaJpa pessoa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoFormaAcesso tipo;

    @Column(nullable = false)
    private String provedor;

    @Column(nullable = false)
    private String identificador;

    @Column(nullable = false)
    private boolean principal;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "verificado_em")
    private OffsetDateTime verificadoEm;

    @Column(name = "nome_exibicao_externo")
    private String nomeExibicaoExterno;

    @Column(name = "url_avatar_externo", length = COMPRIMENTO_MAXIMO_URL_AVATAR)
    private String urlAvatarExterno;

    @Column(name = "avatar_externo_atualizado_em")
    private OffsetDateTime avatarExternoAtualizadoEm;

    protected FormaAcessoJpa() {
    }

    FormaAcessoJpa(FormaAcesso formaAcesso, PessoaJpa pessoa) {
        this.id = formaAcesso.getId();
        atualizar(formaAcesso, pessoa);
    }

    void atualizar(FormaAcesso formaAcesso, PessoaJpa pessoa) {
        this.pessoa = pessoa;
        this.tipo = formaAcesso.getTipo();
        this.provedor = formaAcesso.getProvedor();
        this.identificador = formaAcesso.getIdentificador();
        this.principal = formaAcesso.isPrincipal();
        this.criadoEm = formaAcesso.getCriadoEm();
        this.verificadoEm = formaAcesso.getVerificadoEm();
        this.nomeExibicaoExterno = formaAcesso.getNomeExibicaoExterno();
        this.urlAvatarExterno = formaAcesso.getUrlAvatarExterno();
        this.avatarExternoAtualizadoEm = formaAcesso.getAvatarExternoAtualizadoEm();
    }

    FormaAcesso paraDominio() {
        return FormaAcesso.restaurar(
                id,
                pessoa.paraDominio(),
                tipo,
                provedor,
                identificador,
                principal,
                criadoEm,
                verificadoEm,
                nomeExibicaoExterno,
                urlAvatarExterno,
                avatarExternoAtualizadoEm
        );
    }
}
