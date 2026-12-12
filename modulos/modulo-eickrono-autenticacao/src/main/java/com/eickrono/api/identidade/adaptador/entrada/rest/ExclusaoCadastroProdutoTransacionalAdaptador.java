package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.saida.ExclusaoCadastroProdutoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ExclusaoCadastroProdutoDryRunService;
import com.eickrono.api.identidade.aplicacao.servico.ExclusaoCadastroProdutoExecucaoService;
import com.eickrono.api.identidade.aplicacao.servico.MaterializadorPendenciaRemocaoAvatarService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorExclusaoCadastroProdutoService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém a transação da execução no adaptador Spring, fora da aplicação. */
@Service
@Transactional
public class ExclusaoCadastroProdutoTransacionalAdaptador extends ExclusaoCadastroProdutoExecucaoService {

    public ExclusaoCadastroProdutoTransacionalAdaptador(
            final ExclusaoCadastroProdutoPortaSaida exclusaoCadastroProdutoPortaSaida,
            final ExclusaoCadastroProdutoDryRunService dryRunService,
            final List<ResolvedorExclusaoCadastroProdutoService> resolvedoresProduto,
            final MaterializadorPendenciaRemocaoAvatarService materializadorPendenciaRemocaoAvatarService,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final LogAplicacaoPortaSaida logAplicacao) {
        super(
                exclusaoCadastroProdutoPortaSaida,
                dryRunService,
                resolvedoresProduto,
                materializadorPendenciaRemocaoAvatarService,
                clienteAdministracaoCadastroKeycloak,
                logAplicacao
        );
    }
}
