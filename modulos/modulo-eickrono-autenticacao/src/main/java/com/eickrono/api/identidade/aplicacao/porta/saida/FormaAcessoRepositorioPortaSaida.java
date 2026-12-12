package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.FormaAcesso;
import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.dominio.modelo.TipoFormaAcesso;
import java.util.List;
import java.util.Optional;

/**
 * Repositório das formas de acesso vinculadas a uma pessoa.
 */
public interface FormaAcessoRepositorioPortaSaida {

    FormaAcesso save(FormaAcesso formaAcesso);

    List<FormaAcesso> findAll();

    void deleteAll();

    void deleteAll(Iterable<FormaAcesso> formasAcesso);

    Optional<FormaAcesso> findByTipoAndProvedorAndIdentificador(TipoFormaAcesso tipo, String provedor,
                                                                String identificador);

    Optional<FormaAcesso> findByPessoaAndTipoAndPrincipalTrue(Pessoa pessoa, TipoFormaAcesso tipo);

    List<FormaAcesso> findByPessoa(Pessoa pessoa);
}
