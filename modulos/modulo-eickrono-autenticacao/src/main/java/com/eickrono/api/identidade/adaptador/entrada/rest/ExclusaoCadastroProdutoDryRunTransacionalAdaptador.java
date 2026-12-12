package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.PlanejarExclusaoCadastroProdutoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.ExclusaoCadastroProdutoDryRunService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorExclusaoCadastroProdutoService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém a transação do dry-run no adaptador Spring, fora da aplicação. */
@Service
@Transactional
public class ExclusaoCadastroProdutoDryRunTransacionalAdaptador extends ExclusaoCadastroProdutoDryRunService {

    public ExclusaoCadastroProdutoDryRunTransacionalAdaptador(
            final PlanejarExclusaoCadastroProdutoPortaSaida persistencia,
            final List<ResolvedorExclusaoCadastroProdutoService> resolvedoresProduto,
            final LogAplicacaoPortaSaida logAplicacao) {
        super(persistencia, resolvedoresProduto, logAplicacao);
    }
}
