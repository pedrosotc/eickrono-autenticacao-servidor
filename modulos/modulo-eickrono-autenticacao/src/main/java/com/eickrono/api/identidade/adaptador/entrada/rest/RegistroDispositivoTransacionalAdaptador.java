package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.AuditoriaService;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigo;
import com.eickrono.api.identidade.aplicacao.servico.DispositivoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.servico.RegistroDispositivoService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorContextoAutenticacaoService;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.aplicacao.porta.saida.CodigoVerificacaoRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.RegistroDispositivoRepositorioPortaSaida;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém as transações do fluxo no adaptador Spring, fora da aplicação. */
@Service
@Transactional
public class RegistroDispositivoTransacionalAdaptador extends RegistroDispositivoService {

    public RegistroDispositivoTransacionalAdaptador(
            final RegistroDispositivoRepositorioPortaSaida registroRepositorio,
            final CodigoVerificacaoRepositorioPortaSaida codigoRepositorio,
            final TokenDispositivoService tokenDispositivoService,
            final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService,
            final DispositivoIdentidadeService dispositivoIdentidadeService,
            final ConfiguracaoDispositivo propriedades,
            final AuditoriaService auditoriaService,
            final List<CanalEnvioCodigo> canaisEnvio,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
            final LogAplicacaoPortaSaida registroDispositivoLog) {
        super(
                registroRepositorio,
                codigoRepositorio,
                tokenDispositivoService,
                resolvedorContextoAutenticacaoService,
                dispositivoIdentidadeService,
                propriedades,
                auditoriaService,
                canaisEnvio,
                clock,
                hmacSha256,
                sincronizacaoModeloMultiappService,
                registroDispositivoLog);
    }
}
