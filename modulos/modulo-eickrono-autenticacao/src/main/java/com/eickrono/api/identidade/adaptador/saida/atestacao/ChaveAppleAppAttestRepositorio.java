package com.eickrono.api.identidade.adaptador.saida.atestacao;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChaveAppleAppAttestRepositorio extends JpaRepository<ChaveAppleAppAttest, Long> {

    Optional<ChaveAppleAppAttest> findByChaveId(String chaveId);
}
