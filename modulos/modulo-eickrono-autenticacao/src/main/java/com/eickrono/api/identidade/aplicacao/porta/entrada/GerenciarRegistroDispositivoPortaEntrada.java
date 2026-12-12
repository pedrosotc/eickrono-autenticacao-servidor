package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.comando.ConfirmarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.DispositivoSessaoComando;
import com.eickrono.api.identidade.aplicacao.comando.ReenviarCodigosDispositivoComando;
import com.eickrono.api.identidade.aplicacao.comando.SolicitarRegistroDispositivoComando;
import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.resultado.ConfirmacaoRegistroDispositivoResultado;
import com.eickrono.api.identidade.aplicacao.resultado.RegistroDispositivoResultado;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import java.util.Optional;
import java.util.UUID;

/** Operações disponíveis para iniciar e gerenciar o registro de dispositivos. */
public interface GerenciarRegistroDispositivoPortaEntrada {

    RegistroDispositivoResultado solicitarRegistroParaSessao(
            ContextoPessoaPerfilSistema contexto,
            DispositivoSessaoComando dispositivo);

    RegistroDispositivoResultado solicitarRegistro(
            SolicitarRegistroDispositivoComando comando,
            Optional<String> usuarioSub);

    ConfirmacaoRegistroDispositivoResultado confirmarRegistro(
            UUID id,
            ConfirmarRegistroDispositivoComando comando,
            Optional<String> usuarioSub);

    void reenviarCodigos(UUID id, ReenviarCodigosDispositivoComando comando);

    void expirarRegistrosPendentes();

    void revogarToken(String usuarioSub, String token, MotivoRevogacaoToken motivo);
}
