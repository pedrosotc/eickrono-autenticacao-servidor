package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.List;
import java.util.Objects;

/**
 * Reúne os limites configuráveis da avaliação de segurança do aplicativo cliente.
 *
 * @param habilitado ativa o cálculo dos sinais de risco.
 * @param modoObservacao mantém o fluxo liberado mesmo quando o limite é superado.
 * @param scoreMaximoPermitido limite máximo aceito pelo backend.
 * @param aplicacoesPermitidas identificadores de aplicativo aceitos.
 */
public record PoliticaSegurancaAplicativo(
        boolean habilitado,
        boolean modoObservacao,
        int scoreMaximoPermitido,
        List<String> aplicacoesPermitidas) {

    /**
     * Copia a lista de aplicativos para preservar a imutabilidade da política.
     *
     * @param habilitado ativa ou desativa a avaliação.
     * @param modoObservacao indica se o bloqueio é apenas observado.
     * @param scoreMaximoPermitido limite de risco.
     * @param aplicacoesPermitidas aplicativos permitidos.
     */
    public PoliticaSegurancaAplicativo {
        aplicacoesPermitidas = List.copyOf(
                Objects.requireNonNull(aplicacoesPermitidas, "aplicacoesPermitidas são obrigatórias"));
    }
}
