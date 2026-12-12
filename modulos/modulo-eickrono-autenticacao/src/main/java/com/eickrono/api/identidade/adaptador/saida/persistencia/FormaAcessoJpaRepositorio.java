package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormaAcessoJpaRepositorio extends JpaRepository<FormaAcessoJpa, Long> {

    Optional<FormaAcessoJpa> findByTipoAndProvedorAndIdentificador(
            TipoFormaAcesso tipo, String provedor, String identificador);

    Optional<FormaAcessoJpa> findByPessoaAndTipoAndPrincipalTrue(PessoaJpa pessoa, TipoFormaAcesso tipo);

    List<FormaAcessoJpa> findByPessoa(PessoaJpa pessoa);
}
