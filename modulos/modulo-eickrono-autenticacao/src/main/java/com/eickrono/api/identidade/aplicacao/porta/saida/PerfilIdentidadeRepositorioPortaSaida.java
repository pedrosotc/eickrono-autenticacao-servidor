package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.PerfilIdentidade;
import java.util.Optional;

/**
 * Repositório de perfis de identidade.
 */
public interface PerfilIdentidadeRepositorioPortaSaida {

    Optional<PerfilIdentidade> buscarPorSub(String sub);

    PerfilIdentidade salvar(PerfilIdentidade perfil);
}
