package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSchedulerIntegracaoProduto;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eickrono.integracao-produto.scheduler")
public class SchedulerIntegracaoProdutoProperties implements ConfiguracaoSchedulerIntegracaoProduto {

    private static final int TEMPO_ENTRE_TENTATIVAS_SEGUNDOS_PADRAO = 300;
    private static final int QUANTIDADE_MAXIMA_TENTATIVAS_PADRAO = 10;
    private static final int QUANTIDADE_MAXIMA_ITENS_POR_CICLO_PADRAO = 50;
    private static final int TIMEOUT_SONDAGEM_MILLIS_PADRAO = 3000;
    private static final int TIMEOUT_ENTREGA_MILLIS_PADRAO = 10000;
    private static final int TIMEOUT_RECUPERACAO_PROCESSAMENTO_SEGUNDOS_PADRAO = 900;

    private boolean habilitado = true;
    private Duration intervaloCiclo = Duration.ofMinutes(1);
    private int tempoEntreTentativasSegundos = TEMPO_ENTRE_TENTATIVAS_SEGUNDOS_PADRAO;
    private int quantidadeMaximaTentativas = QUANTIDADE_MAXIMA_TENTATIVAS_PADRAO;
    private int quantidadeMaximaItensPorCiclo = QUANTIDADE_MAXIMA_ITENS_POR_CICLO_PADRAO;
    private int timeoutSondagemMillis = TIMEOUT_SONDAGEM_MILLIS_PADRAO;
    private int timeoutEntregaMillis = TIMEOUT_ENTREGA_MILLIS_PADRAO;
    private int timeoutRecuperacaoProcessamentoSegundos = TIMEOUT_RECUPERACAO_PROCESSAMENTO_SEGUNDOS_PADRAO;

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(final boolean habilitado) {
        this.habilitado = habilitado;
    }

    public Duration getIntervaloCiclo() {
        return intervaloCiclo;
    }

    public void setIntervaloCiclo(final Duration intervaloCiclo) {
        this.intervaloCiclo = intervaloCiclo;
    }

    public int getTempoEntreTentativasSegundos() {
        return tempoEntreTentativasSegundos;
    }

    public void setTempoEntreTentativasSegundos(final int tempoEntreTentativasSegundos) {
        this.tempoEntreTentativasSegundos = tempoEntreTentativasSegundos;
    }

    public int getQuantidadeMaximaTentativas() {
        return quantidadeMaximaTentativas;
    }

    public void setQuantidadeMaximaTentativas(final int quantidadeMaximaTentativas) {
        this.quantidadeMaximaTentativas = quantidadeMaximaTentativas;
    }

    public int getQuantidadeMaximaItensPorCiclo() {
        return quantidadeMaximaItensPorCiclo;
    }

    public void setQuantidadeMaximaItensPorCiclo(final int quantidadeMaximaItensPorCiclo) {
        this.quantidadeMaximaItensPorCiclo = quantidadeMaximaItensPorCiclo;
    }

    public int getTimeoutSondagemMillis() {
        return timeoutSondagemMillis;
    }

    public void setTimeoutSondagemMillis(final int timeoutSondagemMillis) {
        this.timeoutSondagemMillis = timeoutSondagemMillis;
    }

    public int getTimeoutEntregaMillis() {
        return timeoutEntregaMillis;
    }

    public void setTimeoutEntregaMillis(final int timeoutEntregaMillis) {
        this.timeoutEntregaMillis = timeoutEntregaMillis;
    }

    public int getTimeoutRecuperacaoProcessamentoSegundos() {
        return timeoutRecuperacaoProcessamentoSegundos;
    }

    public void setTimeoutRecuperacaoProcessamentoSegundos(final int timeoutRecuperacaoProcessamentoSegundos) {
        this.timeoutRecuperacaoProcessamentoSegundos = timeoutRecuperacaoProcessamentoSegundos;
    }
}
