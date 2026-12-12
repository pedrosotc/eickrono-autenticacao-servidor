package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.PerfilIdentidade;
import com.eickrono.api.identidade.aplicacao.porta.saida.PerfilIdentidadeRepositorioPortaSaida;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PerfilIdentidadeJpaAdaptador implements PerfilIdentidadeRepositorioPortaSaida {

    private final PerfilIdentidadeJpaRepositorio jpaRepositorio;

    public PerfilIdentidadeJpaAdaptador(PerfilIdentidadeJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public Optional<PerfilIdentidade> buscarPorSub(String sub) {
        return jpaRepositorio.findBySub(sub).map(PerfilIdentidadeJpa::paraDominio);
    }

    @Override
    public PerfilIdentidade salvar(PerfilIdentidade perfil) {
        PerfilIdentidadeJpa persistido = jpaRepositorio.findBySub(perfil.getSub())
                .map(existente -> {
                    existente.atualizar(perfil);
                    return existente;
                })
                .orElseGet(() -> new PerfilIdentidadeJpa(perfil));
        return jpaRepositorio.save(persistido).paraDominio();
    }
}
