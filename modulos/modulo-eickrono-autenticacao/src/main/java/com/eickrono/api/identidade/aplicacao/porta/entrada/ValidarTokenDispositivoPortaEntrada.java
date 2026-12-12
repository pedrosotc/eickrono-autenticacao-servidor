package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.servico.ResultadoValidacaoTokenDispositivo;

/** Expõe a validação de tokens de dispositivo aos adaptadores de entrada. */
public interface ValidarTokenDispositivoPortaEntrada {
    /** @param usuarioSub sujeito esperado; @param tokenClaro token recebido; @return resultado da validação. */
    ResultadoValidacaoTokenDispositivo validarToken(String usuarioSub, String tokenClaro);
    /** @param tokenClaro token recebido sem sujeito previamente conhecido; @return resultado da validação. */
    ResultadoValidacaoTokenDispositivo validarTokenSemUsuario(String tokenClaro);
}
