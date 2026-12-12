package com.eickrono.api.identidade.aplicacao.resultado;

/** @param sistema sistema afetado @param tipo tipo de ação @param recurso recurso alterado @param quantidade total de registros */
public record ItemPlanoExclusaoCadastroProdutoResultado(String sistema, String tipo, String recurso, long quantidade) { }
