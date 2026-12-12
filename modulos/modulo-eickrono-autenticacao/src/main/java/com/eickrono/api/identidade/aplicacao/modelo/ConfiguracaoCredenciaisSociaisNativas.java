package com.eickrono.api.identidade.aplicacao.modelo;

import java.time.Duration;
import java.util.List;

public interface ConfiguracaoCredenciaisSociaisNativas {

    Duration getTimeout();

    Google getGoogle();

    Apple getApple();

    interface Google {
        String getUserInfoUrl();
    }

    interface Apple {
        String getIssuer();

        String getJwkSetUri();

        List<String> getAudiences();
    }
}
