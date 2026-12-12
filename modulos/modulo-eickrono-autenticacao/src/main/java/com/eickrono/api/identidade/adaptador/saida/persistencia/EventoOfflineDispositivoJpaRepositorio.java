package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoOfflineDispositivoJpaRepositorio extends JpaRepository<EventoOfflineDispositivoJpa, UUID> {
}
