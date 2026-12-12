package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.Pessoa;
import com.eickrono.api.identidade.aplicacao.porta.saida.PessoaRepositorioPortaSaida;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class PessoaJpaAdaptador implements PessoaRepositorioPortaSaida {

    private final PessoaJpaRepositorio jpaRepositorio;

    public PessoaJpaAdaptador(PessoaJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public Optional<Pessoa> findBySub(String sub) {
        return jpaRepositorio.findBySub(sub).map(PessoaJpa::paraDominio);
    }

    @Override
    @Transactional
    public Pessoa save(Pessoa pessoa) {
        PessoaJpa entidade = jpaRepositorio.findBySub(pessoa.getSub())
                .map(existente -> {
                    existente.atualizar(pessoa);
                    return existente;
                })
                .orElseGet(() -> new PessoaJpa(pessoa));
        return jpaRepositorio.save(entidade).paraDominio();
    }
}
