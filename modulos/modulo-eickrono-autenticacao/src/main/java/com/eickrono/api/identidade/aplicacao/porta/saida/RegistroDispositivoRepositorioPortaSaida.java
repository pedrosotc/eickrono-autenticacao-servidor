package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroDispositivoRepositorioPortaSaida {

    Optional<RegistroDispositivo> findById(UUID id);

    RegistroDispositivo save(RegistroDispositivo registro);

    List<RegistroDispositivo> findByStatusInAndExpiraEmBefore(Collection<StatusRegistroDispositivo> status,
                                                              OffsetDateTime limite);
}
