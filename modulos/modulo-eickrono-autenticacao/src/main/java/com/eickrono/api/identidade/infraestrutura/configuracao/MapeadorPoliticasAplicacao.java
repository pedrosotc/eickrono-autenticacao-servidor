package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoEmailCadastro;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaAtestacaoAplicativo;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaCredenciaisSociaisNativas;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaSchedulerIntegracaoProduto;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaSegurancaAplicativo;
import com.eickrono.api.identidade.aplicacao.modelo.PoliticaSessaoInternaKeycloak;
import java.util.Objects;

/**
 * Traduz beans mutáveis de {@code ConfigurationProperties} em políticas puras da aplicação.
 */
public final class MapeadorPoliticasAplicacao {

    /**
     * Impede a instanciação de um utilitário exclusivamente estático.
     */
    private MapeadorPoliticasAplicacao() {
    }

    /**
     * Converte a configuração de dispositivo em uma política imutável.
     *
     * @param properties valores vinculados ao prefixo de dispositivo.
     * @return política usada pelos casos de uso de dispositivo.
     */
    public static PoliticaDispositivo paraPoliticaDispositivo(final DispositivoProperties properties) {
        DispositivoProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        DispositivoProperties.Token token = origem.getToken();
        DispositivoProperties.Codigo codigo = origem.getCodigo();
        DispositivoProperties.Onboarding onboarding = origem.getOnboarding();
        DispositivoProperties.Offline offline = origem.getOffline();
        return new PoliticaDispositivo(
                new PoliticaDispositivo.Token(
                        token.getSegredoHmac(), token.getTamanhoBytes(), token.getValidadeHoras()),
                new PoliticaDispositivo.Codigo(
                        codigo.getSegredoHmac(),
                        codigo.getTamanho(),
                        codigo.getTentativasMaximas(),
                        codigo.getReenviosMaximos(),
                        codigo.getExpiracaoHoras()),
                new PoliticaDispositivo.Onboarding(
                        onboarding.isSmsHabilitado(), onboarding.getSmsFornecedor()),
                new PoliticaDispositivo.Offline(
                        offline.isPermitido(),
                        offline.getTempoMaximoMinutos(),
                        offline.isExigeReconciliacao(),
                        offline.isBloquearQuandoTokenRevogado(),
                        offline.isBloquearQuandoTokenExpirado(),
                        offline.isBloquearQuandoDispositivoSemConfianca(),
                        offline.getEventosPermitidos()));
    }

    /**
     * Converte a configuração de atestação na política consumida pela aplicação.
     *
     * @param properties valores vinculados ao fluxo de atestação.
     * @return política de desafios e correlação de atestação.
     */
    public static PoliticaAtestacaoAplicativo paraPoliticaAtestacao(
            final AtestacaoAppProperties properties) {
        AtestacaoAppProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        return new PoliticaAtestacaoAplicativo(
                origem.getDuracaoDesafio(),
                origem.getNumeroProjetoNuvemAndroid(),
                origem.isPermitirValidacaoLocalSemProvedorOficial(),
                origem.getGoogle().getPackageName(),
                origem.getApple().getBundleIdentifier(),
                origem.getApple().getTeamIdentifier());
    }

    /**
     * Converte as propriedades de segurança na política avaliada pela aplicação.
     *
     * @param properties valores vinculados à segurança do aplicativo.
     * @return política de avaliação de risco.
     */
    public static PoliticaSegurancaAplicativo paraPoliticaSeguranca(
            final SegurancaAplicativoProperties properties) {
        SegurancaAplicativoProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        return new PoliticaSegurancaAplicativo(
                origem.isHabilitado(),
                origem.isModoObservacao(),
                origem.getScoreMaximoPermitido(),
                origem.getAplicacoesPermitidas());
    }

    /**
     * Converte a configuração do Keycloak para sessão interna em valor imutável.
     *
     * @param properties valores vinculados à sessão interna.
     * @return política de chamada ao Keycloak.
     */
    public static PoliticaSessaoInternaKeycloak paraPoliticaSessaoInterna(
            final SessaoInternaKeycloakProperties properties) {
        SessaoInternaKeycloakProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        return new PoliticaSessaoInternaKeycloak(
                origem.getUrlBase(),
                origem.getRealm(),
                origem.getClientId(),
                origem.getClientSecret(),
                origem.getScope(),
                origem.getTokenExchangeClientId(),
                origem.getTokenExchangeClientSecret(),
                origem.getTokenExchangeAudience(),
                origem.getTokenExchangeScope(),
                origem.getPasswordPepper(),
                origem.getTimeout());
    }

    /**
     * Converte a configuração de credenciais sociais em uma política da aplicação.
     *
     * @param properties valores vinculados a Google e Apple.
     * @return política de validação de credenciais nativas.
     */
    public static PoliticaCredenciaisSociaisNativas paraPoliticaCredenciaisSociais(
            final CredenciaisSociaisNativasProperties properties) {
        CredenciaisSociaisNativasProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        return new PoliticaCredenciaisSociaisNativas(
                origem.getTimeout(),
                new PoliticaCredenciaisSociaisNativas.Google(origem.getGoogle().getUserInfoUrl()),
                new PoliticaCredenciaisSociaisNativas.Apple(
                        origem.getApple().getIssuer(),
                        origem.getApple().getJwkSetUri(),
                        origem.getApple().getAudiences()));
    }

    /**
     * Converte os metadados de e-mail na configuração imutável de notificações.
     *
     * @param properties valores vinculados ao envio de e-mail de cadastro.
     * @return configuração usada pelos canais de entrega.
     */
    public static ConfiguracaoEmailCadastro paraConfiguracaoEmail(
            final CadastroEmailProperties properties) {
        CadastroEmailProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        return new ConfiguracaoEmailCadastro(
                origem.getFornecedor(),
                origem.getRemetente(),
                origem.getResponderPara(),
                origem.getAssunto(),
                origem.getAssuntoRecuperacaoSenha(),
                origem.getAssuntoTentativaCadastroEmailExistente(),
                origem.getNomeAplicacao());
    }

    /**
     * Converte o fallback do scheduler em política sem acoplamento a Spring.
     *
     * @param properties valores vinculados ao scheduler.
     * @return política usada pelo processamento de pendências.
     */
    public static PoliticaSchedulerIntegracaoProduto paraPoliticaScheduler(
            final SchedulerIntegracaoProdutoProperties properties) {
        SchedulerIntegracaoProdutoProperties origem = Objects.requireNonNull(properties, "properties é obrigatório");
        return new PoliticaSchedulerIntegracaoProduto(
                origem.isHabilitado(),
                origem.getTempoEntreTentativasSegundos(),
                origem.getQuantidadeMaximaTentativas(),
                origem.getQuantidadeMaximaItensPorCiclo(),
                origem.getTimeoutSondagemMillis(),
                origem.getTimeoutEntregaMillis(),
                origem.getTimeoutRecuperacaoProcessamentoSegundos());
    }
}
