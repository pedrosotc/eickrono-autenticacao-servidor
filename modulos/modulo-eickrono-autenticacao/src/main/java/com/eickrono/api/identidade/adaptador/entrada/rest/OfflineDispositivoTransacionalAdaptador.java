package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.comando.EventoOfflineDispositivoComando;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.servico.AuditoriaService;
import com.eickrono.api.identidade.aplicacao.servico.DispositivoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.servico.OfflineDispositivoService;
import com.eickrono.api.identidade.aplicacao.servico.TokenDispositivoService;
import com.eickrono.api.identidade.aplicacao.porta.saida.EventoOfflineDispositivoRepositorioPortaSaida;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Aplica a transação Spring somente ao registro da reconciliação offline. */
@Service
public class OfflineDispositivoTransacionalAdaptador extends OfflineDispositivoService {

    public OfflineDispositivoTransacionalAdaptador(
            final ConfiguracaoDispositivo dispositivoProperties,
            final TokenDispositivoService tokenDispositivoService,
            final DispositivoIdentidadeService dispositivoIdentidadeService,
            final EventoOfflineDispositivoRepositorioPortaSaida eventoOfflineRepositorio,
            final AuditoriaService auditoriaService,
            final Clock clock) {
        super(
                dispositivoProperties,
                tokenDispositivoService,
                dispositivoIdentidadeService,
                eventoOfflineRepositorio,
                auditoriaService,
                clock
        );
    }

    @Override
    @Transactional
    public void registrarEventosOffline(
            final String usuarioSub,
            final String tokenDispositivo,
            final List<EventoOfflineDispositivoComando> eventosInformados) {
        super.registrarEventosOffline(usuarioSub, tokenDispositivo, eventosInformados);
    }
}
