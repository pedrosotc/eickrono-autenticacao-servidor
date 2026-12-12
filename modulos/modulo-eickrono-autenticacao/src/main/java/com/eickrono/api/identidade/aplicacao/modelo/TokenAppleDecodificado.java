package com.eickrono.api.identidade.aplicacao.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Campos verificados criptograficamente, ainda sujeitos às regras de negócio Apple. */
public record TokenAppleDecodificado(
        String subject,
        String issuer,
        List<String> audiences,
        Object nonce,
        Object email
) {
    public TokenAppleDecodificado {
        audiences = audiences == null ? null : Collections.unmodifiableList(new ArrayList<>(audiences));
    }
}
