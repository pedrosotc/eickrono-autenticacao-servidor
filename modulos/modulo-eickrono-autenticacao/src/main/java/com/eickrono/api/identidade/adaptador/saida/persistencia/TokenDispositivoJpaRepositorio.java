package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.StatusTokenDispositivo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenDispositivoJpaRepositorio extends JpaRepository<TokenDispositivoJpa, UUID> {

    @Query("""
            select token
            from TokenDispositivoJpa token
            where token.registro.usuarioSub = :usuarioSub
              and token.status = :status
            """)
    List<TokenDispositivoJpa> findByUsuarioSubAndStatus(@Param("usuarioSub") String usuarioSub,
                                                        @Param("status") StatusTokenDispositivo status);

    @Query("""
            select token
            from TokenDispositivoJpa token
            where token.registro.usuarioSub = :usuarioSub
              and token.tokenHash = :tokenHash
            """)
    Optional<TokenDispositivoJpa> findByUsuarioSubAndTokenHash(@Param("usuarioSub") String usuarioSub,
                                                               @Param("tokenHash") String tokenHash);

    @Query("""
            select token
            from TokenDispositivoJpa token
            where token.registro.usuarioSub = :usuarioSub
              and token.tokenHash = :tokenHash
              and token.status = :status
            """)
    Optional<TokenDispositivoJpa> findByUsuarioSubAndTokenHashAndStatus(@Param("usuarioSub") String usuarioSub,
                                                                        @Param("tokenHash") String tokenHash,
                                                                        @Param("status") StatusTokenDispositivo status);

    Optional<TokenDispositivoJpa> findByTokenHash(String tokenHash);
}
