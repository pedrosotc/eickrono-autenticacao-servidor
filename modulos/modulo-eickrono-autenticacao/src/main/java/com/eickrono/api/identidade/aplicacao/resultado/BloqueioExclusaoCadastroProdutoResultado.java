package com.eickrono.api.identidade.aplicacao.resultado;

/** @param sistema sistema que bloqueou a operação @param codigo código estável do bloqueio @param detalhe explicação operacional */
public record BloqueioExclusaoCadastroProdutoResultado(String sistema, String codigo, String detalhe) { }
