package com.eickrono.api.identidade.infraestrutura.configuracao;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuracoes de integracao interna entre os servicos do ecossistema.
 */
@ConfigurationProperties(prefix = "integracao.interna")
public class IntegracaoInternaProperties {

    private String segredo;
    private String clienteAutenticacao = "eickrono-autenticacao-interno";
    private String clienteThimisu = "thimisu-backend";
    private String clienteAutorizacao = "eickrono-keycloak";
    private List<String> clientesPerfisSistema = new ArrayList<>(
            List.of("thimisu-backend", "eickrono-autenticacao-interno"));

    public String getSegredo() {
        return segredo;
    }

    public void setSegredo(final String segredo) {
        this.segredo = segredo;
    }

    public String getClienteAutenticacao() {
        return clienteAutenticacao;
    }

    public void setClienteAutenticacao(final String clienteAutenticacao) {
        this.clienteAutenticacao = clienteAutenticacao;
    }

    public String getClienteThimisu() {
        return clienteThimisu;
    }

    public void setClienteThimisu(final String clienteThimisu) {
        this.clienteThimisu = clienteThimisu;
    }

    public String getClienteAutorizacao() {
        return clienteAutorizacao;
    }

    public void setClienteAutorizacao(final String clienteAutorizacao) {
        this.clienteAutorizacao = clienteAutorizacao;
    }

    public List<String> getClientesPerfisSistema() {
        return List.copyOf(clientesPerfisSistema);
    }

    public void setClientesPerfisSistema(final List<String> clientesPerfisSistema) {
        this.clientesPerfisSistema = clientesPerfisSistema == null
                ? new ArrayList<>()
                : new ArrayList<>(clientesPerfisSistema);
    }

}
