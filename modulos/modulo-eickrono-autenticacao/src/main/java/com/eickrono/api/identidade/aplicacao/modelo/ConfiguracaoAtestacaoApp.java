package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.Duration;

public interface ConfiguracaoAtestacaoApp {

    Duration getDuracaoDesafio();

    String getNumeroProjetoNuvemAndroid();

    boolean isPermitirValidacaoLocalSemProvedorOficial();

    Google getGoogle();

    Apple getApple();

    interface Google {
        String getPackageName();

        String getServiceAccountJsonArquivo();

        Duration getToleranciaTempoToken();

        boolean isExigirPlayRecognized();

        boolean isExigirDeviceIntegrity();

        boolean isExigirLicenciado();
    }

    interface Apple {
        String getBundleIdentifier();

        String getTeamIdentifier();

        String getRootCaArquivo();
    }
}
