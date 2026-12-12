package com.eickrono.api.identidade.adaptador.entrada.rest.resposta.fluxo;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

// Mantém statusUsuario apenas como compatibilidade de JSON; internamente o contrato já trata statusPerfilSistema.
public record SessaoApiResposta(
        boolean autenticado,
        String tipoToken,
        String accessToken,
        String refreshToken,
        long expiresIn,
        String tokenDispositivo,
        OffsetDateTime tokenDispositivoExpiraEm,
        UUID registroDispositivoId,
        OffsetDateTime registroDispositivoExpiraEm,
        String statusRegistroDispositivo,
        List<String> canaisConfirmacao,
        @JsonProperty("statusUsuario") String statusPerfilSistema,
        String emailPrincipal,
        String sub,
        String usuario,
        String avatarPreferidoUrl,
        String avatarPreferidoOrigem,
        String avatarPreferidoVersao,
        OffsetDateTime avatarPreferidoAtualizadoEm,
        boolean primeiraSessao,
        boolean podeOferecerBiometria,
        boolean podeOferecerVinculacaoSocial
) {

    public SessaoApiResposta(final boolean autenticado,
                             final String tipoToken,
                             final String accessToken,
                             final String refreshToken,
                             final long expiresIn,
                             final String tokenDispositivo,
                             final OffsetDateTime tokenDispositivoExpiraEm,
                             final UUID registroDispositivoId,
                             final OffsetDateTime registroDispositivoExpiraEm,
                             final String statusRegistroDispositivo,
                             final List<String> canaisConfirmacao,
                             final String statusPerfilSistema,
                             final String emailPrincipal,
                             final boolean primeiraSessao,
                             final boolean podeOferecerBiometria,
                             final boolean podeOferecerVinculacaoSocial) {
        this(
                autenticado,
                tipoToken,
                accessToken,
                refreshToken,
                expiresIn,
                tokenDispositivo,
                tokenDispositivoExpiraEm,
                registroDispositivoId,
                registroDispositivoExpiraEm,
                statusRegistroDispositivo,
                canaisConfirmacao,
                statusPerfilSistema,
                emailPrincipal,
                null,
                null,
                null,
                null,
                null,
                null,
                primeiraSessao,
                podeOferecerBiometria,
                podeOferecerVinculacaoSocial
        );
    }

    public SessaoApiResposta(final boolean autenticado,
                             final String tipoToken,
                             final String accessToken,
                             final String refreshToken,
                             final long expiresIn,
                             final String tokenDispositivo,
                             final OffsetDateTime tokenDispositivoExpiraEm,
                             final UUID registroDispositivoId,
                             final OffsetDateTime registroDispositivoExpiraEm,
                             final String statusRegistroDispositivo,
                             final List<String> canaisConfirmacao,
                             final String statusPerfilSistema,
                             final String emailPrincipal,
                             final String usuario,
                             final boolean primeiraSessao,
                             final boolean podeOferecerBiometria,
                             final boolean podeOferecerVinculacaoSocial) {
        this(
                autenticado,
                tipoToken,
                accessToken,
                refreshToken,
                expiresIn,
                tokenDispositivo,
                tokenDispositivoExpiraEm,
                registroDispositivoId,
                registroDispositivoExpiraEm,
                statusRegistroDispositivo,
                canaisConfirmacao,
                statusPerfilSistema,
                emailPrincipal,
                null,
                usuario,
                null,
                null,
                null,
                null,
                primeiraSessao,
                podeOferecerBiometria,
                podeOferecerVinculacaoSocial
        );
    }

    public SessaoApiResposta {
        canaisConfirmacao = canaisConfirmacao == null ? null : List.copyOf(canaisConfirmacao);
    }
}
