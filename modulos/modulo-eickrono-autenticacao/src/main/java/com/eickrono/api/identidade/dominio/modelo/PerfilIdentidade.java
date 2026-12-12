package com.eickrono.api.identidade.dominio.modelo;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Projeção legada de perfil mantida para compatibilidade com a estrutura anterior de identidade.
 */
public class PerfilIdentidade {

    private String sub;

    private String email;

    private String nome;

    private Set<String> perfis;

    private Set<String> papeis;

    private OffsetDateTime atualizadoEm;

    public PerfilIdentidade(String sub, String email, String nome, Set<String> perfis, Set<String> papeis,
            OffsetDateTime atualizadoEm) {
        this.sub = sub;
        this.email = email;
        this.nome = nome;
        this.perfis = new LinkedHashSet<>(perfis == null ? Set.of() : perfis);
        this.papeis = new LinkedHashSet<>(papeis == null ? Set.of() : papeis);
        this.atualizadoEm = atualizadoEm;
    }

    public String getSub() {
        return sub;
    }

    public String getEmail() {
        return email;
    }

    public String getNome() {
        return nome;
    }

    public Set<String> getPerfis() {
        return Set.copyOf(perfis);
    }

    public Set<String> getPapeis() {
        return Set.copyOf(papeis);
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void atualizarPerfil(String novoEmail, String novoNome, Set<String> novosPerfis,
            Set<String> novosPapeis, OffsetDateTime atualizadoEm) {
        this.email = novoEmail;
        this.nome = novoNome;
        this.perfis = new LinkedHashSet<>(novosPerfis == null ? Set.of() : novosPerfis);
        this.papeis = new LinkedHashSet<>(novosPapeis == null ? Set.of() : novosPapeis);
        this.atualizadoEm = atualizadoEm;
    }
}
