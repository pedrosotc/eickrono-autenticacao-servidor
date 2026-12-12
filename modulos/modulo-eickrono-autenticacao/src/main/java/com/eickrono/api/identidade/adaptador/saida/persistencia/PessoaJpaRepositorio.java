package com.eickrono.api.identidade.adaptador.saida.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PessoaJpaRepositorio extends JpaRepository<PessoaJpa, Long> {

    Optional<PessoaJpa> findBySub(String sub);
}
