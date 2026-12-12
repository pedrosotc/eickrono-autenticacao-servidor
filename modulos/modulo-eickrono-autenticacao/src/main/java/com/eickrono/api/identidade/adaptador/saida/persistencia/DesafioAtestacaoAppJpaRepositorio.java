package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DesafioAtestacaoAppJpaRepositorio extends JpaRepository<DesafioAtestacaoAppJpa, Long> {

    Optional<DesafioAtestacaoAppJpa> findByIdentificadorDesafio(String identificadorDesafio);
}
