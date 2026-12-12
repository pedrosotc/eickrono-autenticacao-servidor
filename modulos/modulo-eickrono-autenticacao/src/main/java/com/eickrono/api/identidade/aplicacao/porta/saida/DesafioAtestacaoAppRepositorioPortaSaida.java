package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.DesafioAtestacaoApp;
import java.util.Optional;

public interface DesafioAtestacaoAppRepositorioPortaSaida {

    DesafioAtestacaoApp registrar(DesafioAtestacaoApp desafio);

    Optional<DesafioAtestacaoApp> buscarPorIdentificadorDesafio(String identificadorDesafio);

    void atualizar(DesafioAtestacaoApp desafio);
}
