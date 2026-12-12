package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import java.util.List;
import java.util.Optional;

public interface VinculoOrganizacionalRepositorioPortaSaida {

    Optional<VinculoOrganizacional> buscarPorOrganizacaoIdEPerfilSistemaId(String organizacaoId, String perfilSistemaId);

    List<VinculoOrganizacional> listarPorPerfilSistemaIdOrdenadoPorCriacao(String perfilSistemaId);
}
