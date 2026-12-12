package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSegurancaAplicativo;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriedades para correlação de sinais locais de segurança do app.
 */
@ConfigurationProperties(prefix = "identidade.seguranca.app")
public class SegurancaAplicativoProperties implements ConfiguracaoSegurancaAplicativo {

    private static final int SCORE_MAXIMO_PERMITIDO_PADRAO = 69;

    private boolean habilitado = true;
    private boolean modoObservacao = true;
    private int scoreMaximoPermitido = SCORE_MAXIMO_PERMITIDO_PADRAO;
    private List<String> aplicacoesPermitidas = new ArrayList<>();

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(final boolean habilitado) {
        this.habilitado = habilitado;
    }

    public boolean isModoObservacao() {
        return modoObservacao;
    }

    public void setModoObservacao(final boolean modoObservacao) {
        this.modoObservacao = modoObservacao;
    }

    public int getScoreMaximoPermitido() {
        return scoreMaximoPermitido;
    }

    public void setScoreMaximoPermitido(final int scoreMaximoPermitido) {
        this.scoreMaximoPermitido = scoreMaximoPermitido;
    }

    public List<String> getAplicacoesPermitidas() {
        return List.copyOf(aplicacoesPermitidas);
    }

    public void setAplicacoesPermitidas(final List<String> aplicacoesPermitidas) {
        this.aplicacoesPermitidas = aplicacoesPermitidas == null ? new ArrayList<>() : new ArrayList<>(aplicacoesPermitidas);
    }
}
