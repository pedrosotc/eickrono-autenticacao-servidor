package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.Pessoa;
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
@Table(name = "pessoas_identidade")
public class PessoaJpa {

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
    @CollectionTable(name = "pessoas_identidade_perfis", joinColumns = @JoinColumn(name = "pessoa_id"))
    @Column(name = "perfil")
    private Set<String> perfis = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pessoas_identidade_papeis", joinColumns = @JoinColumn(name = "pessoa_id"))
    @Column(name = "papel")
    private Set<String> papeis = new LinkedHashSet<>();

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected PessoaJpa() {
    }

    PessoaJpa(Pessoa pessoa) {
        this.id = pessoa.getId();
        atualizar(pessoa);
    }

    void atualizar(Pessoa pessoa) {
        this.sub = pessoa.getSub();
        this.email = pessoa.getEmail();
        this.nome = pessoa.getNome();
        this.perfis.clear();
        this.perfis.addAll(pessoa.getPerfis());
        this.papeis.clear();
        this.papeis.addAll(pessoa.getPapeis());
        this.atualizadoEm = pessoa.getAtualizadoEm();
    }

    Pessoa paraDominio() {
        return Pessoa.restaurar(id, sub, email, nome, perfis, papeis, atualizadoEm);
    }
}
