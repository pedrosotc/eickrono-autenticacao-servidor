package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.AtestacaoAppServico;
import com.eickrono.api.identidade.aplicacao.servico.ValidadorOficialAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.porta.saida.DesafioAtestacaoAppRepositorioPortaSaida;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém as transações dos casos de uso de atestação fora da aplicação. */
@Service
@Transactional
public class AtestacaoAppTransacionalAdaptador extends AtestacaoAppServico {

    public AtestacaoAppTransacionalAdaptador(
            final DesafioAtestacaoAppRepositorioPortaSaida desafioRepositorio,
            final ConfiguracaoAtestacaoApp properties,
            final List<ValidadorOficialAtestacaoApp> validadoresOficiais,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService) {
        super(desafioRepositorio, properties, validadoresOficiais, sincronizacaoModeloMultiappService);
    }
}
