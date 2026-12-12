package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.ContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.resultado.VinculoOrganizacionalResultado;
import com.eickrono.api.identidade.aplicacao.resultado.VinculosOrganizacionaisResultado;
import com.eickrono.api.identidade.dominio.modelo.VinculoOrganizacional;
import com.eickrono.api.identidade.aplicacao.porta.saida.VinculoOrganizacionalRepositorioPortaSaida;
import java.util.List;
import java.util.Objects;

/**
 * Serviço para leitura dos vínculos organizacionais do usuário autenticado.
 */
public class VinculoOrganizacionalService {

    private final VinculoOrganizacionalRepositorioPortaSaida vinculoOrganizacionalRepositorio;
    private final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService;

    public VinculoOrganizacionalService(final VinculoOrganizacionalRepositorioPortaSaida vinculoOrganizacionalRepositorio,
                                        final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService) {
        this.vinculoOrganizacionalRepositorio = Objects.requireNonNull(
                vinculoOrganizacionalRepositorio,
                "vinculoOrganizacionalRepositorio é obrigatório"
        );
        this.resolvedorContextoAutenticacaoService = Objects.requireNonNull(
                resolvedorContextoAutenticacaoService,
                "resolvedorContextoAutenticacaoService é obrigatório"
        );
    }

    public VinculosOrganizacionaisResultado listar(final String sub) {
        Objects.requireNonNull(sub, "sub é obrigatório");
        List<VinculoOrganizacionalResultado> vinculos = resolvedorContextoAutenticacaoService.buscarPorSubPublico(sub)
                .map(ContextoPessoaPerfilSistema::perfilSistemaId)
                .map(vinculoOrganizacionalRepositorio::listarPorPerfilSistemaIdOrdenadoPorCriacao)
                .stream()
                .flatMap(List::stream)
                .map(this::montarItem)
                .toList();
        return new VinculosOrganizacionaisResultado(vinculos);
    }

    private VinculoOrganizacionalResultado montarItem(final VinculoOrganizacional vinculo) {
        return new VinculoOrganizacionalResultado(
                vinculo.getOrganizacaoId(),
                vinculo.getNomeOrganizacao(),
                vinculo.getConviteCodigo(),
                vinculo.getEmailConvidado(),
                vinculo.isExigeContaSeparada(),
                vinculo.getCriadoEm()
        );
    }
}
