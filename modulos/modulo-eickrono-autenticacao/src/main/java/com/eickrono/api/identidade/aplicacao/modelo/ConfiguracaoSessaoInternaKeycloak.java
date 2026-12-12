package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.Duration;

public interface ConfiguracaoSessaoInternaKeycloak {

    String getUrlBase();

    String getRealm();

    String getClientId();

    String getClientSecret();

    String getScope();

    String getTokenExchangeClientId();

    String getTokenExchangeClientSecret();

    String getTokenExchangeAudience();

    String getTokenExchangeScope();

    String getPasswordPepper();

    Duration getTimeout();
}
