package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispositivoIdentidadeJpaRepositorio extends JpaRepository<DispositivoIdentidadeJpa, Long> {

    Optional<DispositivoIdentidadeJpa> findByUsuarioSubAndFingerprint(String usuarioSub, String fingerprint);
}
