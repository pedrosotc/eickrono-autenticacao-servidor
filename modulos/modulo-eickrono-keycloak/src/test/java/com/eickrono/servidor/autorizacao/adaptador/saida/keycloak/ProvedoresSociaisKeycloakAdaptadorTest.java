package com.eickrono.servidor.autorizacao.adaptador.saida.keycloak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eickrono.servidor.autorizacao.dominio.modelo.ProvedoresSociaisRuntime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.keycloak.models.IdentityProviderModel;

/** Testa o mapeamento de provedores técnicos do Keycloak para o domínio. */
class ProvedoresSociaisKeycloakAdaptadorTest {

    /** Confirma a lista canônica mesmo quando um provedor estiver ausente. */
    @Test
    void deveRetornarAliasesCanonicosQuandoProvedorEstiverAusente() {
        final IdentityProviderModel provedor = provedorHabilitado("facebook");

        final ProvedoresSociaisRuntime resposta = ProvedoresSociaisKeycloakAdaptador.mapear(
                List.of(provedor).stream());

        assertEquals(6, resposta.provedores().size());
        assertTrue(resposta.provedores().stream()
                .anyMatch(item -> item.alias().equals("facebook") && item.habilitado()));
        assertTrue(resposta.provedores().stream()
                .anyMatch(item -> item.alias().equals("google") && !item.habilitado()));
    }

    /** Confirma que provedores temporariamente ocultos não são disponibilizados. */
    @Test
    void deveOcultarProvedorTemporariamenteBloqueado() {
        final IdentityProviderModel provedor = provedorHabilitado("instagram");

        final ProvedoresSociaisRuntime resposta = ProvedoresSociaisKeycloakAdaptador.mapear(
                List.of(provedor).stream());

        assertFalse(resposta.provedores().stream()
                .filter(item -> item.alias().equals("instagram"))
                .findFirst()
                .orElseThrow()
                .habilitado());
    }

    /** Cria um provedor técnico válido para as regras de disponibilidade. */
    private static IdentityProviderModel provedorHabilitado(final String alias) {
        final IdentityProviderModel provedor = new IdentityProviderModel();
        provedor.setAlias(alias);
        provedor.setEnabled(true);
        provedor.setHideOnLogin(false);
        provedor.getConfig().put("clientId", "cliente");
        provedor.getConfig().put("clientSecret", "segredo");
        return provedor;
    }
}
