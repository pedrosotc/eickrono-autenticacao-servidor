package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import java.util.Optional;

/**
 * Repositório da raiz de identidade do usuário.
 */
public interface PessoaRepositorioPortaSaida {

    Optional<Pessoa> findBySub(String sub);

    Pessoa save(Pessoa pessoa);
}
