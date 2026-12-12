package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;

/** Expõe a execução de exclusão de cadastro de produto. */
public interface ExecutarExclusaoCadastroProdutoPortaEntrada {
    /** @param requisicao dados que identificam o cadastro e produto; @return plano efetivamente executado. */
    ExclusaoCadastroProdutoResultado executar(ExclusaoCadastroProdutoComando requisicao);
}
