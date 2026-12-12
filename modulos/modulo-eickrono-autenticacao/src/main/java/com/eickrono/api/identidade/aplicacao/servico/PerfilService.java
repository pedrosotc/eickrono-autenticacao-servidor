package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.IdentidadeAutenticada;
import com.eickrono.api.identidade.aplicacao.resultado.PerfilIdentidadeResultado;
import com.eickrono.api.identidade.aplicacao.porta.saida.PerfilIdentidadeRepositorioPortaSaida;
import java.util.Optional;

/**
 * Operações de compatibilidade sobre a projeção legada de perfil.
 */
public class PerfilService {

    private final PerfilIdentidadeRepositorioPortaSaida perfilRepositorio;
    private final ProvisionamentoIdentidadeService provisionamentoIdentidadeService;

    public PerfilService(PerfilIdentidadeRepositorioPortaSaida perfilRepositorio,
                         ProvisionamentoIdentidadeService provisionamentoIdentidadeService) {
        this.perfilRepositorio = perfilRepositorio;
        this.provisionamentoIdentidadeService = provisionamentoIdentidadeService;
    }

    public Optional<PerfilIdentidadeResultado> buscarPorSub(String sub) {
        return perfilRepositorio.buscarPorSub(sub)
                .map(perfil -> new PerfilIdentidadeResultado(
                        perfil.getSub(),
                        perfil.getEmail(),
                        perfil.getNome(),
                        perfil.getPerfis(),
                        perfil.getPapeis(),
                        perfil.getAtualizadoEm()));
    }

    public PerfilIdentidadeResultado buscarOuProvisionar(final IdentidadeAutenticada identidade) {
        provisionamentoIdentidadeService.provisionarOuAtualizar(identidade);
        return buscarPorSub(identidade.sub())
                .orElseThrow(() -> new IllegalStateException("Perfil não encontrado após provisionamento controlado"));
    }
}
