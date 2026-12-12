package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VinculoOrganizacionalJpaRepositorio extends JpaRepository<VinculoOrganizacionalJpa, Long> {

    Optional<VinculoOrganizacionalJpa> findByOrganizacaoIdAndPerfilSistemaId(
            String organizacaoId,
            String perfilSistemaId);

    List<VinculoOrganizacionalJpa> findAllByPerfilSistemaIdOrderByCriadoEmAsc(String perfilSistemaId);
}
