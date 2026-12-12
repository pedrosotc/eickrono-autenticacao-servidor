package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecuperacaoSenhaJpaRepositorio extends JpaRepository<RecuperacaoSenhaJpa, Long> {

    Optional<RecuperacaoSenhaJpa> findByFluxoId(UUID fluxoId);
}
