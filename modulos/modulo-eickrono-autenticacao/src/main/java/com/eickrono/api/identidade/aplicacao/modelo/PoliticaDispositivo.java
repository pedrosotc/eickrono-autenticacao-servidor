package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.List;
import java.util.Objects;

/**
 * Agrupa as regras de negócio configuráveis para tokens, códigos e operação de dispositivos.
 *
 * <p>Este tipo não conhece o mecanismo de configuração externo e pode, portanto,
 * ser consumido pela aplicação sem acoplamento com Spring Boot.</p>
 *
 * @param token parâmetros de geração e validade de tokens de dispositivo.
 * @param codigo parâmetros de emissão e verificação de códigos de confirmação.
 * @param onboarding política de seleção do fornecedor de SMS.
 * @param offline regras aplicadas à reconciliação de eventos offline.
 */
public record PoliticaDispositivo(
        Token token,
        Codigo codigo,
        Onboarding onboarding,
        Offline offline) {

    /**
     * Valida a presença de todas as partes da política.
     *
     * @param token parâmetros de token.
     * @param codigo parâmetros de código.
     * @param onboarding parâmetros de onboarding.
     * @param offline parâmetros de operação offline.
     */
    public PoliticaDispositivo {
        token = Objects.requireNonNull(token, "token é obrigatório");
        codigo = Objects.requireNonNull(codigo, "codigo é obrigatório");
        onboarding = Objects.requireNonNull(onboarding, "onboarding é obrigatório");
        offline = Objects.requireNonNull(offline, "offline é obrigatório");
    }

    /**
     * Define os valores usados para assinar e expirar tokens de dispositivo.
     *
     * @param segredoHmac segredo do algoritmo HMAC.
     * @param tamanhoBytes quantidade de bytes aleatórios emitidos por token.
     * @param validadeHoras duração do token em horas.
     */
    public record Token(String segredoHmac, int tamanhoBytes, long validadeHoras) {

        /**
         * Garante que o segredo utilizado pelo HMAC esteja presente.
         *
         * @param segredoHmac segredo configurado para assinatura.
         * @param tamanhoBytes tamanho do token antes da codificação.
         * @param validadeHoras validade máxima do token.
         */
        public Token {
            segredoHmac = Objects.requireNonNull(segredoHmac, "segredoHmac é obrigatório");
        }
    }

    /**
     * Define os limites e o segredo dos códigos de verificação.
     *
     * @param segredoHmac segredo do algoritmo HMAC aplicado ao código.
     * @param tamanho quantidade de dígitos do código.
     * @param tentativasMaximas máximo de tentativas de confirmação.
     * @param reenviosMaximos máximo de reenvios permitidos.
     * @param expiracaoHoras duração do código em horas.
     */
    public record Codigo(
            String segredoHmac,
            int tamanho,
            int tentativasMaximas,
            int reenviosMaximos,
            long expiracaoHoras) {

        /**
         * Garante que o segredo do código esteja presente.
         *
         * @param segredoHmac segredo configurado para assinatura.
         * @param tamanho quantidade de dígitos emitidos.
         * @param tentativasMaximas limite de validações.
         * @param reenviosMaximos limite de reenvios.
         * @param expiracaoHoras validade máxima do código.
         */
        public Codigo {
            segredoHmac = Objects.requireNonNull(segredoHmac, "segredoHmac é obrigatório");
        }
    }

    /**
     * Define a política de seleção do canal SMS no onboarding.
     *
     * @param smsHabilitado indica se o canal SMS está habilitado.
     * @param smsFornecedor identificador do fornecedor escolhido.
     */
    public record Onboarding(boolean smsHabilitado, String smsFornecedor) {

        /**
         * Garante que o identificador do fornecedor exista.
         *
         * @param smsHabilitado indicador de uso de SMS.
         * @param smsFornecedor fornecedor de SMS configurado.
         */
        public Onboarding {
            smsFornecedor = Objects.requireNonNull(smsFornecedor, "smsFornecedor é obrigatório");
        }
    }

    /**
     * Define as condições de uso e reconciliação de eventos offline.
     *
     * @param permitido indica se o modo offline está liberado.
     * @param tempoMaximoMinutos tempo máximo de uso offline.
     * @param exigeReconciliacao indica se os eventos precisam ser enviados depois.
     * @param bloquearQuandoTokenRevogado bloqueia token revogado.
     * @param bloquearQuandoTokenExpirado bloqueia token expirado.
     * @param bloquearQuandoDispositivoSemConfianca bloqueia dispositivos não confiáveis.
     * @param eventosPermitidos nomes dos eventos aceitos na reconciliação.
     */
    public record Offline(
            boolean permitido,
            long tempoMaximoMinutos,
            boolean exigeReconciliacao,
            boolean bloquearQuandoTokenRevogado,
            boolean bloquearQuandoTokenExpirado,
            boolean bloquearQuandoDispositivoSemConfianca,
            List<String> eventosPermitidos) {

        /**
         * Copia a lista para impedir alteração da política após a construção.
         *
         * @param permitido indicador de disponibilidade offline.
         * @param tempoMaximoMinutos limite temporal do modo offline.
         * @param exigeReconciliacao indicador de reconciliação obrigatória.
         * @param bloquearQuandoTokenRevogado regra para tokens revogados.
         * @param bloquearQuandoTokenExpirado regra para tokens expirados.
         * @param bloquearQuandoDispositivoSemConfianca regra para confiança do dispositivo.
         * @param eventosPermitidos eventos que podem ser reconciliados.
         */
        public Offline {
            eventosPermitidos = List.copyOf(
                    Objects.requireNonNull(eventosPermitidos, "eventosPermitidos são obrigatórios"));
        }
    }
}
