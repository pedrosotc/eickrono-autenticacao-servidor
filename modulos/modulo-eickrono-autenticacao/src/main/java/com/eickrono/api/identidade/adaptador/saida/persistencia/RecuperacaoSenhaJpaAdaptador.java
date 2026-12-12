package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import com.eickrono.api.identidade.aplicacao.porta.saida.RecuperacaoSenhaRepositorioPortaSaida;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class RecuperacaoSenhaJpaAdaptador implements RecuperacaoSenhaRepositorioPortaSaida {

    private final RecuperacaoSenhaJpaRepositorio jpaRepositorio;

    public RecuperacaoSenhaJpaAdaptador(RecuperacaoSenhaJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public RecuperacaoSenha registrar(RecuperacaoSenha recuperacaoSenha) {
        return jpaRepositorio.save(new RecuperacaoSenhaJpa(recuperacaoSenha)).paraDominio();
    }

    @Override
    public Optional<RecuperacaoSenha> buscarPorFluxoId(UUID fluxoId) {
        return jpaRepositorio.findByFluxoId(fluxoId).map(RecuperacaoSenhaJpa::paraDominio);
    }

    @Override
    public void atualizar(RecuperacaoSenha recuperacaoSenha) {
        if (recuperacaoSenha.getId() == null) {
            throw new IllegalArgumentException("A recuperação de senha precisa estar persistida para ser atualizada.");
        }
        jpaRepositorio.save(new RecuperacaoSenhaJpa(recuperacaoSenha));
    }
}
