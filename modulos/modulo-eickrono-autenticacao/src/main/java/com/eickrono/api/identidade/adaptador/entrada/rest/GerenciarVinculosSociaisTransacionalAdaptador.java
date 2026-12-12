package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.ValidarSenhaAtualPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.AuditoriaService;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ProvisionamentoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.UploadAvatarCadastroServico;
import com.eickrono.api.identidade.aplicacao.servico.VinculoSocialService;
import com.eickrono.api.identidade.aplicacao.porta.saida.FormaAcessoRepositorioPortaSaida;
import org.springframework.transaction.annotation.Transactional;

/** Adapta o caso de uso ao proxy transacional do Spring. */
@Transactional
public class GerenciarVinculosSociaisTransacionalAdaptador extends VinculoSocialService {

    public GerenciarVinculosSociaisTransacionalAdaptador(
            final FormaAcessoRepositorioPortaSaida formaAcessoRepositorio,
            final AuditoriaService auditoriaService,
            final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
            final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final ValidarSenhaAtualPortaSaida validarSenhaAtual,
            final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
            final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
            final UploadAvatarCadastroServico uploadAvatarCadastroServico) {
        super(
                formaAcessoRepositorio,
                auditoriaService,
                provisionamentoIdentidadeService,
                clienteAdministracaoVinculosSociaisKeycloak,
                clienteAdministracaoCadastroKeycloak,
                validarSenhaAtual,
                resolvedorProjetoFluxoPublico,
                avatarSocialProjetoJdbc,
                uploadAvatarCadastroServico);
    }
}
