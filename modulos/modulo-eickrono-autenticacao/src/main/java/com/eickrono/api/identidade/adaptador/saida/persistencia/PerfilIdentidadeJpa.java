package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.PerfilIdentidade;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "perfis_identidade")
public class PerfilIdentidadeJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String sub;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String nome;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "perfis_identidade_perfis", joinColumns = @JoinColumn(name = "perfil_id"))
    @Column(name = "perfil")
    private Set<String> perfis = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "perfis_identidade_papeis", joinColumns = @JoinColumn(name = "perfil_id"))
    @Column(name = "papel")
    private Set<String> papeis = new LinkedHashSet<>();

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected PerfilIdentidadeJpa() {
    }

    PerfilIdentidadeJpa(PerfilIdentidade perfil) {
        atualizar(perfil);
    }

    void atualizar(PerfilIdentidade perfil) {
        this.sub = perfil.getSub();
        this.email = perfil.getEmail();
        this.nome = perfil.getNome();
        this.perfis.clear();
        this.perfis.addAll(perfil.getPerfis());
        this.papeis.clear();
        this.papeis.addAll(perfil.getPapeis());
        this.atualizadoEm = perfil.getAtualizadoEm();
    }

    PerfilIdentidade paraDominio() {
        return new PerfilIdentidade(sub, email, nome, perfis, papeis, atualizadoEm);
    }
}
