package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.List;

/** Contrato dos parâmetros de dispositivo usados pelos fluxos da aplicação. */
public interface ConfiguracaoDispositivo {

    Token getToken();

    Codigo getCodigo();

    Onboarding getOnboarding();

    Offline getOffline();

    interface Token {
        String getSegredoHmac();

        int getTamanhoBytes();

        long getValidadeHoras();
    }

    interface Codigo {
        String getSegredoHmac();

        int getTamanho();

        int getTentativasMaximas();

        int getReenviosMaximos();

        long getExpiracaoHoras();
    }

    interface Onboarding {
        boolean isSmsHabilitado();

        String getSmsFornecedor();
    }

    interface Offline {
        boolean isPermitido();

        long getTempoMaximoMinutos();

        boolean isExigeReconciliacao();

        boolean isBloquearQuandoTokenRevogado();

        boolean isBloquearQuandoTokenExpirado();

        boolean isBloquearQuandoDispositivoSemConfianca();

        List<String> getEventosPermitidos();
    }
}
