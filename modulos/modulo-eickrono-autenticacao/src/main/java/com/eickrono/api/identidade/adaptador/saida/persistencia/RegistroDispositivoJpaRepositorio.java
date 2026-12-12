package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.StatusRegistroDispositivo;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroDispositivoJpaRepositorio extends JpaRepository<RegistroDispositivoJpa, UUID> {

    List<RegistroDispositivoJpa> findByStatusInAndExpiraEmBefore(
            Collection<StatusRegistroDispositivo> status, OffsetDateTime limite);
}
