package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.aplicacao.modelo.ProjetoFluxoPublicoResolvido;

public interface ResolvedorProjetoFluxoPublicoPortaSaida {

    ProjetoFluxoPublicoResolvido resolverAtivo(String aplicacaoId);
}
