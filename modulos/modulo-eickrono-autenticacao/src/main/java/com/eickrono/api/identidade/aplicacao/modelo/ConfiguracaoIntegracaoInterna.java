package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.Objects;
import java.util.List;

/**
 * Representa os valores necessários para autenticar chamadas internas do ecossistema.
 *
 * <p>O registro é independente de Spring para que adaptadores de entrada e saída
 * consumam uma configuração estável sem depender do mecanismo de bind externo.</p>
 *
 * @param segredo valor secreto esperado no cabeçalho de chamadas internas.
 * @param clienteAutenticacao cliente autorizado nas rotas internas de sessão.
 * @param clienteThimisu cliente autorizado nas rotas internas de cadastro e atestação.
 * @param clienteAutorizacao cliente autorizado nas rotas internas de autorização.
 * @param clientesPerfisSistema clientes autorizados nas rotas internas de perfis.
 */
public record ConfiguracaoIntegracaoInterna(
        String segredo,
        String clienteAutenticacao,
        String clienteThimisu,
        String clienteAutorizacao,
        List<String> clientesPerfisSistema) {

    /**
     * Valida e torna imutáveis os valores recebidos da infraestrutura.
     *
     * @param segredo valor secreto configurado para integrações internas.
     */
    public ConfiguracaoIntegracaoInterna {
        segredo = Objects.requireNonNull(segredo, "segredo é obrigatório");
        if (segredo.isBlank()) {
            throw new IllegalArgumentException("segredo é obrigatório");
        }
        clienteAutenticacao = Objects.requireNonNull(clienteAutenticacao, "clienteAutenticacao é obrigatório");
        clienteThimisu = Objects.requireNonNull(clienteThimisu, "clienteThimisu é obrigatório");
        clienteAutorizacao = Objects.requireNonNull(clienteAutorizacao, "clienteAutorizacao é obrigatório");
        clientesPerfisSistema = List.copyOf(Objects.requireNonNull(
                clientesPerfisSistema, "clientesPerfisSistema é obrigatório"));
    }
}
