package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Dados autenticados necessários para provisionar e operar sobre uma identidade. */
public record IdentidadeAutenticada(
        String sub,
        String email,
        String nome,
        Set<String> perfis,
        Set<String> papeis) {

    public IdentidadeAutenticada {
        perfis = copia(perfis);
        papeis = copia(papeis);
    }

    @Override
    public Set<String> perfis() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(perfis));
    }

    @Override
    public Set<String> papeis() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(papeis));
    }

    public static IdentidadeAutenticada desdeReivindicacoes(
            final String sub,
            final Map<String, Object> reivindicacoes) {
        Map<String, Object> reivindicacoesLocais = Objects.requireNonNull(
                reivindicacoes,
                "reivindicações são obrigatórias");
        String email = texto(reivindicacoesLocais.get("email"));
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("JWT não contém e-mail para provisionamento");
        }
        String nome = texto(reivindicacoesLocais.get("name"));
        if (nome == null || nome.isBlank()) {
            nome = texto(reivindicacoesLocais.get("preferred_username"));
        }
        if (nome == null || nome.isBlank()) {
            nome = email;
        }
        return new IdentidadeAutenticada(
                sub,
                email,
                nome,
                colecao(reivindicacoesLocais.get("perfis")),
                colecao(reivindicacoesLocais.get("papeis")));
    }

    private static String texto(final Object valor) {
        return valor instanceof String texto ? texto : null;
    }

    private static Set<String> colecao(final Object valor) {
        if (valor instanceof Collection<?> colecao) {
            LinkedHashSet<String> resultado = new LinkedHashSet<>();
            colecao.stream().filter(Objects::nonNull).map(Object::toString).forEach(resultado::add);
            return Collections.unmodifiableSet(resultado);
        }
        if (valor instanceof String texto && !texto.isBlank()) {
            return Set.of(texto);
        }
        return Set.of();
    }

    private static Set<String> copia(final Set<String> valores) {
        return valores == null || valores.isEmpty()
                ? Set.of()
                : new LinkedHashSet<>(valores);
    }
}
