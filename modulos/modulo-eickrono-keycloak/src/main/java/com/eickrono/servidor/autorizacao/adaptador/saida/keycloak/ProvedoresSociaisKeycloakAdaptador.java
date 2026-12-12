package com.eickrono.servidor.autorizacao.adaptador.saida.keycloak;

import com.eickrono.servidor.autorizacao.aplicacao.porta.saida.ProvedoresSociaisRuntimePortaSaida;
import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedorSocialRuntime;
import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedoresSociaisRuntime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.models.IdentityProviderQuery;
import org.keycloak.models.KeycloakSession;

/**
 * Adaptador de saída que consulta a configuração de provedores sociais no Keycloak.
 *
 * <p>As APIs do Keycloak permanecem confinadas nesta borda. O resultado é
 * convertido para modelos de domínio antes de retornar para a aplicação.</p>
 */
public final class ProvedoresSociaisKeycloakAdaptador
        implements ProvedoresSociaisRuntimePortaSaida {

    private static final List<String> ALIASES_TEMPORARIAMENTE_OCULTOS = List.of(
            "instagram",
            "linkedin");

    private static final List<String> ALIASES_CANONICOS = List.of(
            "apple",
            "facebook",
            "google",
            "instagram",
            "linkedin",
            "x");

    private static final Map<String, List<String>> CHAVES_CONFIG_OBRIGATORIAS = Map.of(
            "apple", List.of("clientId", "clientSecret"),
            "facebook", List.of("clientId", "clientSecret"),
            "google", List.of("clientId", "clientSecret"),
            "instagram", List.of("clientId", "clientSecret"),
            "linkedin", List.of("clientId", "clientSecret"),
            "x", List.of("clientId", "clientSecret"));

    private final KeycloakSession session;
    /**
     * Cria o adaptador para a sessão ativa no Keycloak.
     *
     * @param session sessão técnica de onde serão obtidos os provedores.
     * @throws NullPointerException quando a sessão for nula.
     */
    public ProvedoresSociaisKeycloakAdaptador(final KeycloakSession session) {
        this.session = Objects.requireNonNull(session, "A sessão do Keycloak não pode ser nula.");
    }

    /**
     * Consulta os provedores configurados na sessão atual do Keycloak.
     *
     * @return disponibilidade normalizada dos provedores sociais canônicos.
     */
    @Override
    public ProvedoresSociaisRuntime carregar() {
        return mapear(session.identityProviders().getAllStream(IdentityProviderQuery.any()));
    }

    /**
     * Normaliza provedores vindos de um stream técnico para o modelo de domínio.
     *
     * @param provedores stream técnico dos provedores retornados pelo Keycloak.
     * @return disponibilidade ordenada dos aliases corporativos.
     */
    static ProvedoresSociaisRuntime mapear(final Stream<IdentityProviderModel> provedores) {
        Objects.requireNonNull(provedores, "Os provedores não podem ser nulos.");
        final Map<String, IdentityProviderModel> porAlias = new LinkedHashMap<>();
        provedores.forEach(provedor -> {
            final String aliasCanonico = normalizarAliasCanonico(provedor.getAlias());
            if (aliasCanonico != null) {
                porAlias.put(aliasCanonico, provedor);
            }
        });
        final List<ProvedorSocialRuntime> resposta = ALIASES_CANONICOS.stream()
                .map(alias -> new ProvedorSocialRuntime(
                        alias,
                        calcularHabilitado(porAlias.get(alias), alias)))
                .toList();
        return new ProvedoresSociaisRuntime(resposta);
    }

    /**
     * Avalia se um provedor possui configuração suficiente para ser exposto.
     *
     * @param provedor provedor técnico encontrado, possivelmente nulo.
     * @param aliasCanonico alias corporativo associado ao provedor.
     * @return {@code true} quando o provedor estiver habilitado e configurado.
     */
    private static boolean calcularHabilitado(
            final IdentityProviderModel provedor,
            final String aliasCanonico) {
        if (ALIASES_TEMPORARIAMENTE_OCULTOS.contains(aliasCanonico)
                || provedor == null
                || !provedor.isEnabled()
                || Boolean.TRUE.equals(provedor.isHideOnLogin())) {
            return false;
        }
        final List<String> chavesObrigatorias = CHAVES_CONFIG_OBRIGATORIAS.getOrDefault(
                aliasCanonico,
                List.of());
        for (final String chave : chavesObrigatorias) {
            final String valor = normalizarTexto(provedor.getConfig().get(chave));
            if (valor == null || valor.startsWith("${") || valor.startsWith("trocar-")) {
                return false;
            }
        }
        return true;
    }

    /**
     * Converte um alias técnico em um dos aliases corporativos aceitos.
     *
     * @param alias alias opcional vindo do Keycloak.
     * @return alias canônico ou {@code null} quando o valor não for reconhecido.
     */
    private static String normalizarAliasCanonico(final String alias) {
        final String aliasNormalizado = normalizarTexto(alias);
        if (aliasNormalizado == null) {
            return null;
        }
        return switch (aliasNormalizado) {
            case "apple", "facebook", "google", "instagram", "linkedin", "x" -> aliasNormalizado;
            default -> null;
        };
    }

    /**
     * Remove espaços e converte um valor para minúsculas de forma estável.
     *
     * @param valor texto opcional recebido da configuração técnica.
     * @return texto normalizado ou {@code null} quando ausente/vazio.
     */
    private static String normalizarTexto(final String valor) {
        if (valor == null) {
            return null;
        }
        final String texto = valor.trim();
        return texto.isEmpty() ? null : texto.toLowerCase(Locale.ROOT);
    }
}
