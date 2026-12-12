package com.eickrono.api.identidade.aplicacao.comando;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Informa os sinais do aplicativo que a aplicação deve avaliar.
 *
 * @param plataforma plataforma declarada pelo aplicativo
 * @param provedorAtestacao provedor usado para atestar o aplicativo
 * @param rootOuJailbreak indica se foi detectado root ou jailbreak
 * @param debuggerDetectado indica se foi detectado um debugger
 * @param hookingSuspeito indica se foi detectada instrumentação suspeita
 * @param tamperSuspeito indica se foi detectada adulteração do aplicativo
 * @param riscoCapturaTela indica se há risco de captura de tela
 * @param assinaturaValida indica se a assinatura do aplicativo é válida
 * @param identidadeAplicativoValida indica se a identidade declarada é válida
 * @param sinaisRisco sinais adicionais informados pelo aplicativo
 * @param scoreRiscoLocal pontuação de risco calculada pelo aplicativo
 * @param packageName identificador Android declarado
 * @param bundleIdentifier identificador iOS declarado
 * @param teamIdentifier equipe Apple declarada
 */
public record AvaliacaoSegurancaAplicativoComando(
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
        String teamIdentifier) {

    public AvaliacaoSegurancaAplicativoComando {
        sinaisRisco = sinaisRisco == null ? null : Collections.unmodifiableList(new ArrayList<>(sinaisRisco));
    }
}
