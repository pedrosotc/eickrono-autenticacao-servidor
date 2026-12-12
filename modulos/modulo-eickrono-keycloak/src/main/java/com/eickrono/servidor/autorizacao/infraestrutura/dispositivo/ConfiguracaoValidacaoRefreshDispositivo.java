package com.eickrono.servidor.autorizacao.infraestrutura.dispositivo;

import java.time.Duration;

/**
 * Configuracao de integracao com a API de identidade para validar device token no refresh.
 * @param urlBaseIdentidade endereço base HTTPS da API interna de identidade.
 * @param segredoInterno valor da credencial para o cabeçalho interno da API de identidade.
 * @param urlBaseKeycloak endereço base do emissor de tokens Keycloak.
 * @param realmKeycloak realm que emite o JWT de serviço.
 * @param clientIdInterno identificador do cliente OAuth de serviço.
 * @param clientSecretInterno segredo OAuth configurado localmente ou vazio quando obtido pelo Cofre.
 * @param mtlsHabilitado indica se o cliente HTTP apresenta certificado mTLS.
 * @param mtlsKeystoreArquivo caminho do PKCS12 cliente mTLS.
 * @param mtlsKeystoreSenha senha do PKCS12 cliente mTLS.
 * @param mtlsTruststoreArquivo caminho do truststore das APIs internas.
 * @param mtlsTruststoreSenha senha do truststore das APIs internas.
 * @param timeout tempo máximo de conexão e resposta das chamadas internas.
 * @param cofreBootstrapHabilitado indica se o segredo OAuth é carregado pelo bootstrap mTLS do Cofre.
 * @param urlBaseCofre endereço HTTPS base do Cofre usado para obter o segredo inicial.
 */
public record ConfiguracaoValidacaoRefreshDispositivo(
        String urlBaseIdentidade,
        String segredoInterno,
        String urlBaseKeycloak,
        String realmKeycloak,
        String clientIdInterno,
        String clientSecretInterno,
        boolean mtlsHabilitado,
        String mtlsKeystoreArquivo,
        String mtlsKeystoreSenha,
        String mtlsTruststoreArquivo,
        String mtlsTruststoreSenha,
        Duration timeout,
        boolean cofreBootstrapHabilitado,
        String urlBaseCofre) {

    /**
     * Lê as configurações do plugin e verifica a existência de um caminho válido para o segredo OAuth.
     * @return configuração de runtime carregada do ambiente ou das propriedades Java.
     * @throws IllegalStateException se faltar credencial ou configuração obrigatória para bootstrap mTLS.
     */
    static ConfiguracaoValidacaoRefreshDispositivo fromEnvironment() {
        String urlBase = lerPrimeiroAmbienteDisponivel(
                new String[]{"EICKRONO_AUTENTICACAO_API_BASE_URL", "EICKRONO_IDENTIDADE_API_BASE_URL"},
                "http://eickrono-autenticacao:8081");
        String segredo = lerAmbiente("EICKRONO_INTERNAL_SECRET", "");
        if (segredo == null || segredo.isBlank()) {
            throw new IllegalStateException("EICKRONO_INTERNAL_SECRET é obrigatório.");
        }
        String urlBaseKeycloak = lerAmbiente("EICKRONO_KEYCLOAK_URL_BASE", "http://localhost:8080");
        String realmKeycloak = lerAmbiente("EICKRONO_KEYCLOAK_REALM", "eickrono");
        String clientIdInterno = lerPrimeiroAmbienteDisponivel(
                new String[]{"EICKRONO_AUTENTICACAO_CLIENT_ID_INTERNO", "EICKRONO_IDENTIDADE_CLIENT_ID_INTERNO"},
                "eickrono-keycloak");
        boolean bootstrapCofreHabilitado = Boolean.parseBoolean(
                lerAmbiente("EICKRONO_COFRE_BOOTSTRAP_HABILITADO", "false"));
        String urlBaseCofre = lerAmbiente("EICKRONO_COFRE_API_BASE_URL", "");
        String clientSecretInterno = bootstrapCofreHabilitado ? "" : lerPrimeiroAmbienteDisponivel(
                new String[]{"EICKRONO_AUTENTICACAO_CLIENT_SECRET_INTERNO", "EICKRONO_IDENTIDADE_CLIENT_SECRET_INTERNO"},
                "");
        if (!bootstrapCofreHabilitado && (clientSecretInterno == null
                || clientSecretInterno.isBlank()
                || "CHANGE_ME".equalsIgnoreCase(clientSecretInterno.trim()))) {
            throw new IllegalStateException("EICKRONO_AUTENTICACAO_CLIENT_SECRET_INTERNO é obrigatório.");
        }
        boolean mtlsHabilitado = Boolean.parseBoolean(lerAmbiente("EICKRONO_INTERNO_MTLS_HABILITADO", "false"));
        String mtlsKeystoreArquivo = lerAmbiente("EICKRONO_INTERNO_MTLS_KEYSTORE_ARQUIVO", "");
        String mtlsKeystoreSenha = lerAmbiente("EICKRONO_INTERNO_MTLS_KEYSTORE_SENHA", "");
        String mtlsTruststoreArquivo = lerAmbiente("EICKRONO_INTERNO_MTLS_TRUSTSTORE_ARQUIVO", "");
        String mtlsTruststoreSenha = lerAmbiente("EICKRONO_INTERNO_MTLS_TRUSTSTORE_SENHA", "");
        if (bootstrapCofreHabilitado && (!mtlsHabilitado || !usaHttps(urlBaseCofre))) {
            throw new IllegalStateException("Bootstrap do Cofre exige URL HTTPS e mTLS habilitado.");
        }
        String timeoutMs = lerPrimeiroAmbienteDisponivel(
                new String[]{"EICKRONO_AUTENTICACAO_TIMEOUT_MS", "EICKRONO_IDENTIDADE_TIMEOUT_MS"},
                "3000");
        return new ConfiguracaoValidacaoRefreshDispositivo(
                urlBase,
                segredo,
                urlBaseKeycloak,
                realmKeycloak,
                clientIdInterno,
                clientSecretInterno,
                mtlsHabilitado,
                mtlsKeystoreArquivo,
                mtlsKeystoreSenha,
                mtlsTruststoreArquivo,
                mtlsTruststoreSenha,
                Duration.ofMillis(Long.parseLong(timeoutMs)),
                bootstrapCofreHabilitado,
                urlBaseCofre);
    }

    /**
     * Verifica se o endereço configurado usa HTTPS.
     * @param endereco endereço da API.
     * @return true quando o esquema é HTTPS.
     */
    private static boolean usaHttps(String endereco) {
        return endereco != null && "https".equalsIgnoreCase(java.net.URI.create(endereco).getScheme());
    }

    /**
     * Lê uma variável de ambiente ou propriedade Java com valor padrão.
     * @param chave nome da configuração.
     * @param padrao valor usado quando a configuração estiver ausente.
     * @return valor da configuração.
     */
    private static String lerAmbiente(String chave, String padrao) {
        String valor = System.getenv(chave);
        if (valor == null || valor.isBlank()) {
            valor = System.getProperty(chave, padrao);
        }
        return valor;
    }

    /**
     * Retorna o primeiro valor configurado entre nomes de compatibilidade.
     * @param chaves nomes de variáveis ou propriedades consultados na ordem informada.
     * @param padrao valor usado quando nenhum nome estiver configurado.
     * @return primeiro valor não vazio ou o padrão.
     */
    private static String lerPrimeiroAmbienteDisponivel(String[] chaves, String padrao) {
        for (String chave : chaves) {
            String valor = System.getenv(chave);
            if (valor == null || valor.isBlank()) {
                valor = System.getProperty(chave);
            }
            if (valor != null && !valor.isBlank()) {
                return valor;
            }
        }
        return padrao;
    }
}
