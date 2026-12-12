package com.eickrono.api.identidade.aplicacao.porta.saida;

import com.eickrono.api.identidade.dominio.modelo.RecuperacaoSenha;
import java.util.Optional;
import java.util.UUID;

public interface RecuperacaoSenhaRepositorioPortaSaida {

    RecuperacaoSenha registrar(RecuperacaoSenha recuperacaoSenha);

    Optional<RecuperacaoSenha> buscarPorFluxoId(UUID fluxoId);

    void atualizar(RecuperacaoSenha recuperacaoSenha);
}
