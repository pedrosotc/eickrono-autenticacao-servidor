package com.eickrono.api.identidade.aplicacao.porta.saida;

import java.util.List;
import java.util.Optional;

import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;

public interface TokenDispositivoRepositorioPortaSaida {

    TokenDispositivo save(TokenDispositivo token);

    List<TokenDispositivo> findByUsuarioSubAndStatus(String usuarioSub, StatusTokenDispositivo status);

    Optional<TokenDispositivo> findByUsuarioSubAndTokenHash(String usuarioSub, String tokenHash);

    Optional<TokenDispositivo> findByUsuarioSubAndTokenHashAndStatus(
            String usuarioSub, String tokenHash, StatusTokenDispositivo status);

    Optional<TokenDispositivo> findByTokenHash(String tokenHash);
}
