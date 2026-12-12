package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.RegistroDispositivoRepositorioPortaSaida;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class RegistroDispositivoJpaAdaptador implements RegistroDispositivoRepositorioPortaSaida {

    private final RegistroDispositivoJpaRepositorio jpaRepositorio;

    public RegistroDispositivoJpaAdaptador(RegistroDispositivoJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public Optional<RegistroDispositivo> findById(UUID id) {
        return jpaRepositorio.findById(id).map(RegistroDispositivoJpa::paraDominio);
    }

    @Override
    @Transactional
    public RegistroDispositivo save(RegistroDispositivo registro) {
        RegistroDispositivoJpa entidade = jpaRepositorio.findById(registro.getId())
                .map(existente -> {
                    existente.atualizar(registro);
                    return existente;
                })
                .orElseGet(() -> new RegistroDispositivoJpa(registro));
        return jpaRepositorio.save(entidade).paraDominio();
    }

    @Override
    public List<RegistroDispositivo> findByStatusInAndExpiraEmBefore(
            Collection<StatusRegistroDispositivo> status, OffsetDateTime limite) {
        return jpaRepositorio.findByStatusInAndExpiraEmBefore(status, limite).stream()
                .map(RegistroDispositivoJpa::paraDominio)
                .toList();
    }
}
