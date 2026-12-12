package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.Duration;
import java.util.Objects;

/**
 * Representa os parâmetros de negócio empregados na emissão e correlação de atestações nativas.
 *
 * @param duracaoDesafio validade de cada desafio emitido.
 * @param numeroProjetoNuvemAndroid número de projeto informado aos clientes Android.
 * @param permitirValidacaoLocalSemProvedorOficial indica se a validação local é aceita.
 * @param packageNameAndroid pacote Android esperado durante a correlação.
 * @param bundleIdentifierApple bundle iOS esperado durante a correlação.
 * @param teamIdentifierApple equipe Apple esperada durante a correlação.
 */
public record PoliticaAtestacaoAplicativo(
        Duration duracaoDesafio,
        String numeroProjetoNuvemAndroid,
        boolean permitirValidacaoLocalSemProvedorOficial,
        String packageNameAndroid,
        String bundleIdentifierApple,
        String teamIdentifierApple) {

    /**
     * Garante que a duração necessária para expirar desafios esteja definida.
     *
     * @param duracaoDesafio validade do desafio.
     * @param numeroProjetoNuvemAndroid projeto Android configurado.
     * @param permitirValidacaoLocalSemProvedorOficial política de fallback local.
     * @param packageNameAndroid pacote Android esperado.
     * @param bundleIdentifierApple bundle Apple esperado.
     * @param teamIdentifierApple equipe Apple esperada.
     */
    public PoliticaAtestacaoAplicativo {
        duracaoDesafio = Objects.requireNonNull(duracaoDesafio, "duracaoDesafio é obrigatória");
    }
}
