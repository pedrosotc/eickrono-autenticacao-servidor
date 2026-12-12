package com.eickrono.api.identidade.aplicacao.comando;

import java.util.List;

/**
 * Transporta os sinais de segurança do aplicativo para a avaliação da aplicação.
 *
 * <p>O comando é independente de HTTP e evita que o caso de uso conheça o DTO
 * utilizado pelo adaptador REST.</p>
 *
 * @param plataforma plataforma declarada pela instalação cliente.
 * @param provedorAtestacao provedor que gerou a evidência de atestação.
 * @param rootOuJailbreak indica indício de root ou jailbreak.
 * @param debuggerDetectado indica presença de depurador.
 * @param hookingSuspeito indica possível instrumentação do aplicativo.
 * @param tamperSuspeito indica possível alteração do binário.
 * @param riscoCapturaTela indica risco de captura de tela.
 * @param assinaturaValida indica se a assinatura do aplicativo foi validada.
 * @param identidadeAplicativoValida indica se o identificador do aplicativo é válido.
 * @param sinaisRisco sinais adicionais informados pelo cliente.
 * @param scoreRiscoLocal pontuação de risco calculada localmente.
 * @param packageName identificador Android informado pelo aplicativo.
 * @param bundleIdentifier identificador iOS informado pelo aplicativo.
 * @param teamIdentifier equipe Apple informada pelo aplicativo.
 * @param assinaturaSha256 impressão digital da assinatura declarada.
 */
public record SegurancaAplicativoComando(
        String plataforma,
        String provedorAtestacao,
        boolean rootOuJailbreak,
        boolean debuggerDetectado,
        boolean hookingSuspeito,
        boolean tamperSuspeito,
        boolean riscoCapturaTela,
        boolean assinaturaValida,
        boolean identidadeAplicativoValida,
        List<String> sinaisRisco,
        int scoreRiscoLocal,
        String packageName,
        String bundleIdentifier,
        String teamIdentifier,
        String assinaturaSha256) {

    /**
     * Protege a coleção de sinais contra alteração após o recebimento do comando.
     */
    public SegurancaAplicativoComando {
        sinaisRisco = sinaisRisco == null ? List.of() : List.copyOf(sinaisRisco);
    }
}
