package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.DispositivoIdentidade;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoIdentidadeRepositorioPortaSaida;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class DispositivoIdentidadeJpaAdaptador implements DispositivoIdentidadeRepositorioPortaSaida {

    private final DispositivoIdentidadeJpaRepositorio jpaRepositorio;

    public DispositivoIdentidadeJpaAdaptador(DispositivoIdentidadeJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public Optional<DispositivoIdentidade> findByUsuarioSubAndFingerprint(String usuarioSub, String fingerprint) {
        return jpaRepositorio.findByUsuarioSubAndFingerprint(usuarioSub, fingerprint)
                .map(DispositivoIdentidadeJpa::paraDominio);
    }

    @Override
    @Transactional
    public DispositivoIdentidade save(DispositivoIdentidade dispositivo) {
        DispositivoIdentidadeJpa entidade = dispositivo.getId() == null
                ? new DispositivoIdentidadeJpa(dispositivo)
                : jpaRepositorio.findById(dispositivo.getId())
                        .map(existente -> {
                            existente.atualizar(dispositivo);
                            return existente;
                        })
                        .orElseGet(() -> new DispositivoIdentidadeJpa(dispositivo));
        return jpaRepositorio.save(entidade).paraDominio();
    }
}
