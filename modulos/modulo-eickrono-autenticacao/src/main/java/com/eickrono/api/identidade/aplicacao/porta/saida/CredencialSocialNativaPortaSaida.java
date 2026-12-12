package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.TokenAppleDecodificado;
import java.util.Map;
import java.util.Optional;

/** Consulta o perfil Google e decodifica o token assinado pela Apple. */
public interface CredencialSocialNativaPortaSaida {

    Optional<Map<String, Object>> buscarPerfilGoogle(String accessToken);

    TokenAppleDecodificado decodificarTokenApple(String identityToken);
}
