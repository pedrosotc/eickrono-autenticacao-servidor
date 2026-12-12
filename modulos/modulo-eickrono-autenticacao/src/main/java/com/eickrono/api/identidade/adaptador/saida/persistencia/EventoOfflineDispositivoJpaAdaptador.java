package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.EventoOfflineDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.EventoOfflineDispositivoRepositorioPortaSaida;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

@Repository
public class EventoOfflineDispositivoJpaAdaptador implements EventoOfflineDispositivoRepositorioPortaSaida {

    private final EventoOfflineDispositivoJpaRepositorio jpaRepositorio;
    private final TokenDispositivoJpaRepositorio tokenRepositorio;
    private final DispositivoIdentidadeJpaRepositorio dispositivoRepositorio;

    public EventoOfflineDispositivoJpaAdaptador(EventoOfflineDispositivoJpaRepositorio jpaRepositorio,
                                                TokenDispositivoJpaRepositorio tokenRepositorio,
                                                DispositivoIdentidadeJpaRepositorio dispositivoRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
        this.tokenRepositorio = tokenRepositorio;
        this.dispositivoRepositorio = dispositivoRepositorio;
    }

    @Override
    @Transactional
    public void registrar(EventoOfflineDispositivo evento) {
        TokenDispositivoJpa token = evento.getToken()
                .map(tokenDominio -> tokenRepositorio.getReferenceById(tokenDominio.getId()))
                .orElse(null);
        DispositivoIdentidadeJpa dispositivo = dispositivoRepositorio.getReferenceById(evento.getDispositivo().getId());
        jpaRepositorio.save(new EventoOfflineDispositivoJpa(evento, dispositivo, token));
    }
}
