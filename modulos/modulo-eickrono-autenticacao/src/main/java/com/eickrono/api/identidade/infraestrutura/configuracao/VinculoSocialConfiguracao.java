package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.ValidarSenhaAtualPortaSaida;
import com.eickrono.api.identidade.adaptador.entrada.rest.GerenciarVinculosSociaisTransacionalAdaptador;
import com.eickrono.api.identidade.aplicacao.servico.AuditoriaService;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ProvisionamentoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.UploadAvatarCadastroServico;
import com.eickrono.api.identidade.aplicacao.porta.saida.FormaAcessoRepositorioPortaSaida;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registra a aplicação de vínculos sociais sem anotações do framework no caso de uso. */
@Configuration
public class VinculoSocialConfiguracao {

    @Bean
    public GerenciarVinculosSociaisTransacionalAdaptador gerenciarVinculosSociaisTransacionalAdaptador(
            final FormaAcessoRepositorioPortaSaida formaAcessoRepositorio,
            final AuditoriaService auditoriaService,
            final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
            final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final ValidarSenhaAtualPortaSaida validarSenhaAtual,
            final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
            final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
            final UploadAvatarCadastroServico uploadAvatarCadastroServico) {
        return new GerenciarVinculosSociaisTransacionalAdaptador(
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
