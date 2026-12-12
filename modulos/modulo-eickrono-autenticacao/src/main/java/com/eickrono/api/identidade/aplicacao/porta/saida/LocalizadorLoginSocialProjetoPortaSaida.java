package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.LoginSocialProjetoResolvido;
import java.util.Optional;

/** Localiza um vínculo social definitivo no projeto atual. */
public interface LocalizadorLoginSocialProjetoPortaSaida {

    Optional<LoginSocialProjetoResolvido> localizar(
            Long clienteEcossistemaId,
            String provedor,
            String identificadorExterno);
}
