package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigoRecuperacaoSenhaEmail;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.RecuperacaoSenhaService;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.aplicacao.porta.saida.RecuperacaoSenhaRepositorioPortaSaida;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém a transação do fluxo de recuperação no adaptador Spring. */
@Service
@Transactional
public class RecuperacaoSenhaTransacionalAdaptador extends RecuperacaoSenhaService {

    public RecuperacaoSenhaTransacionalAdaptador(
            final RecuperacaoSenhaRepositorioPortaSaida recuperacaoSenhaRepositorio,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final CanalEnvioCodigoRecuperacaoSenhaEmail canalEnvioCodigoRecuperacaoSenhaEmail,
            final ConfiguracaoDispositivo dispositivoProperties,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256,
            final TokenDispositivoService tokenDispositivoService,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
            final LogAplicacaoPortaSaida logAplicacao) {
        super(
                recuperacaoSenhaRepositorio,
                clienteAdministracaoCadastroKeycloak,
                canalEnvioCodigoRecuperacaoSenhaEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                tokenDispositivoService,
                sincronizacaoModeloMultiappService,
                logAplicacao
        );
    }
}
