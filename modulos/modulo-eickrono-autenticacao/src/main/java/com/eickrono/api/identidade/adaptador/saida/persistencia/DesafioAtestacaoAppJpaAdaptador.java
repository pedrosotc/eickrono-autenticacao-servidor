package com.eickrono.api.identidade.adaptador.saida.persistencia;

import com.eickrono.api.identidade.dominio.modelo.DesafioAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.porta.saida.DesafioAtestacaoAppRepositorioPortaSaida;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class DesafioAtestacaoAppJpaAdaptador implements DesafioAtestacaoAppRepositorioPortaSaida {

    private final DesafioAtestacaoAppJpaRepositorio jpaRepositorio;

    public DesafioAtestacaoAppJpaAdaptador(DesafioAtestacaoAppJpaRepositorio jpaRepositorio) {
        this.jpaRepositorio = jpaRepositorio;
    }

    @Override
    public DesafioAtestacaoApp registrar(DesafioAtestacaoApp desafio) {
        return jpaRepositorio.save(new DesafioAtestacaoAppJpa(desafio)).paraDominio();
    }

    @Override
    public Optional<DesafioAtestacaoApp> buscarPorIdentificadorDesafio(String identificadorDesafio) {
        return jpaRepositorio.findByIdentificadorDesafio(identificadorDesafio)
                .map(DesafioAtestacaoAppJpa::paraDominio);
    }

    @Override
    public void atualizar(DesafioAtestacaoApp desafio) {
        DesafioAtestacaoAppJpa persistido = jpaRepositorio.findByIdentificadorDesafio(desafio.getIdentificadorDesafio())
                .orElseThrow(() -> new IllegalStateException("O desafio de atestação não existe mais."));
        persistido.marcarConsumido(desafio.getConsumidoEm());
        jpaRepositorio.save(persistido);
    }
}
