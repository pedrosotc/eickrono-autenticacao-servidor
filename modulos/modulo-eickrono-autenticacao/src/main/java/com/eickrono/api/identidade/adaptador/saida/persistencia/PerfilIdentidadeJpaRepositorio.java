package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilIdentidadeJpaRepositorio extends JpaRepository<PerfilIdentidadeJpa, Long> {

    Optional<PerfilIdentidadeJpa> findBySub(String sub);
}
