package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.StatusCadastroConta;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CadastroContaJpaRepositorio extends JpaRepository<CadastroContaJpa, Long> {

    Optional<CadastroContaJpa> findByCadastroId(UUID cadastroId);

    Optional<CadastroContaJpa> findByEmailPrincipal(String emailPrincipal);

    Optional<CadastroContaJpa> findByUsuarioIgnoreCase(String usuario);

    Optional<CadastroContaJpa> findBySubjectRemoto(String subjectRemoto);

    List<CadastroContaJpa> findByStatusAndCriadoEmBefore(StatusCadastroConta status, OffsetDateTime criadoEm);
}
