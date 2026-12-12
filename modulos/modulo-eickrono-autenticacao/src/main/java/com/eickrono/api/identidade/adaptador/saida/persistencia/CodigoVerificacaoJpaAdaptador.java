package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.CodigoVerificacao;
import com.eickrono.api.identidade.aplicacao.porta.saida.CodigoVerificacaoRepositorioPortaSaida;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class CodigoVerificacaoJpaAdaptador implements CodigoVerificacaoRepositorioPortaSaida {

    private final CodigoVerificacaoJpaRepositorio jpaRepositorio;
    private final RegistroDispositivoJpaRepositorio registroRepositorio;

    public CodigoVerificacaoJpaAdaptador(CodigoVerificacaoJpaRepositorio jpaRepositorio,
                                         RegistroDispositivoJpaRepositorio registroRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
        this.registroRepositorio = registroRepositorio;
    }

    @Override
    @Transactional
    public void save(CodigoVerificacao codigo) {
        RegistroDispositivoJpa registro = registroRepositorio.getReferenceById(codigo.getRegistro().getId());
        CodigoVerificacaoJpa entidade = jpaRepositorio.findById(codigo.getId())
                .map(existente -> {
                    existente.atualizar(codigo, registro);
                    return existente;
                })
                .orElseGet(() -> new CodigoVerificacaoJpa(codigo, registro));
        jpaRepositorio.save(entidade);
    }
}
