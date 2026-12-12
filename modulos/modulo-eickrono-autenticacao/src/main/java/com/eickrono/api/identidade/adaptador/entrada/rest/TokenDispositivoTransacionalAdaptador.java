package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.dominio.modelo.MotivoRevogacaoToken;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.TokenDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.TokenDispositivoRepositorioPortaSaida;
import java.time.Clock;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém as transações Spring do ciclo de tokens fora da aplicação. */
@Service
public class TokenDispositivoTransacionalAdaptador extends TokenDispositivoService {

    public TokenDispositivoTransacionalAdaptador(
            final TokenDispositivoRepositorioPortaSaida tokenRepositorio,
            final ConfiguracaoDispositivo dispositivoProperties,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
            final LogAplicacaoPortaSaida logAplicacao) {
        super(tokenRepositorio, dispositivoProperties, clock, hmacSha256,
                sincronizacaoModeloMultiappService, logAplicacao);
    }

    @Override
    @Transactional
    public TokenEmitido emitirToken(
            final RegistroDispositivo registro,
            final DispositivoIdentidade dispositivo,
            final String usuarioSub) {
        return super.emitirToken(registro, dispositivo, usuarioSub);
    }

    @Override
    @Transactional
    public void revogarTokensAtivos(final String usuarioSub, final MotivoRevogacaoToken motivo) {
        super.revogarTokensAtivos(usuarioSub, motivo);
    }

    @Override
    @Transactional
    public void revogarToken(final TokenDispositivo token, final MotivoRevogacaoToken motivo) {
        super.revogarToken(token, motivo);
    }

    @Override
    @Transactional
    public Optional<TokenDispositivoValidado> validarTokenAtivoSemUsuario(final String tokenClaro) {
        return super.validarTokenAtivoSemUsuario(tokenClaro);
    }

    @Override
    @Transactional
    public Optional<TokenDispositivoValidado> renovarExpiracaoTokenAtivoSemUsuario(final String tokenClaro) {
        return super.renovarExpiracaoTokenAtivoSemUsuario(tokenClaro);
    }
}
