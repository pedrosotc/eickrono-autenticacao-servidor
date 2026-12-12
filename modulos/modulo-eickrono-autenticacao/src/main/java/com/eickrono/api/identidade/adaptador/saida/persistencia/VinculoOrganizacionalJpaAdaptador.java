package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import com.eickrono.api.identidade.aplicacao.porta.saida.VinculoOrganizacionalRepositorioPortaSaida;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class VinculoOrganizacionalJpaAdaptador implements VinculoOrganizacionalRepositorioPortaSaida {

    private final VinculoOrganizacionalJpaRepositorio jpaRepositorio;

    public VinculoOrganizacionalJpaAdaptador(VinculoOrganizacionalJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public Optional<VinculoOrganizacional> buscarPorOrganizacaoIdEPerfilSistemaId(
            String organizacaoId,
            String perfilSistemaId) {
        return jpaRepositorio.findByOrganizacaoIdAndPerfilSistemaId(organizacaoId, perfilSistemaId)
                .map(VinculoOrganizacionalJpa::paraDominio);
    }

    @Override
    public List<VinculoOrganizacional> listarPorPerfilSistemaIdOrdenadoPorCriacao(String perfilSistemaId) {
        return jpaRepositorio.findAllByPerfilSistemaIdOrderByCriadoEmAsc(perfilSistemaId)
                .stream()
                .map(VinculoOrganizacionalJpa::paraDominio)
                .toList();
    }
}
