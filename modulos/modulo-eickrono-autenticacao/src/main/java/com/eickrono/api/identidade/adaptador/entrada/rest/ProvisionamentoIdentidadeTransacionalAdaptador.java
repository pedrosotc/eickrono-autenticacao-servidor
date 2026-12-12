package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.servico.ProvisionamentoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.porta.saida.FormaAcessoRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.PerfilIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.PessoaRepositorioPortaSaida;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém as transações do provisionamento no adaptador Spring. */
@Service
@Transactional
public class ProvisionamentoIdentidadeTransacionalAdaptador extends ProvisionamentoIdentidadeService {

    public ProvisionamentoIdentidadeTransacionalAdaptador(
            final PessoaRepositorioPortaSaida pessoaRepositorio,
            final FormaAcessoRepositorioPortaSaida formaAcessoRepositorio,
            final PerfilIdentidadeRepositorioPortaSaida perfilIdentidadeRepositorio) {
        super(pessoaRepositorio, formaAcessoRepositorio, perfilIdentidadeRepositorio);
    }
}
