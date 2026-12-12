package com.eickrono.api.identidade.aplicacao.porta.entrada;

import com.eickrono.api.identidade.aplicacao.comando.ExclusaoCadastroProdutoComando;
import com.eickrono.api.identidade.aplicacao.resultado.ExclusaoCadastroProdutoResultado;

/** Expõe a simulação de exclusão de cadastro de produto. */
public interface SimularExclusaoCadastroProdutoPortaEntrada {
    /** @param requisicao dados que identificam o cadastro e produto; @return plano de exclusão simulado. */
    ExclusaoCadastroProdutoResultado simular(ExclusaoCadastroProdutoComando requisicao);
}
