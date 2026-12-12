package com.eickrono.api.identidade.adaptador.entrada.rest;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoDispositivo;
import com.eickrono.api.identidade.aplicacao.porta.saida.AvatarSocialProjetoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroAvatarConfirmadoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroVinculoSocialConfirmadoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.DisponibilidadeUsuarioSistemaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.LogAplicacaoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.HmacSha256PortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigoCadastroEmail;
import com.eickrono.api.identidade.aplicacao.servico.CanalNotificacaoTentativaCadastroEmail;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteContextoPessoaPerfilSistema;
import com.eickrono.api.identidade.aplicacao.servico.ConfirmadorPessoaCadastroServico;
import com.eickrono.api.identidade.aplicacao.servico.ProvisionadorPerfilSistemaServico;
import com.eickrono.api.identidade.aplicacao.servico.ProvisionamentoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.servico.RegistradorPendenciaIntegracaoProdutoService;
import com.eickrono.api.identidade.aplicacao.porta.saida.ResolvedorProjetoFluxoPublicoPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.CadastroContaRepositorioPortaSaida;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém as transações do cadastro no adaptador Spring, fora da aplicação. */
@Service
@Transactional
public class CadastroContaInternaTransacionalAdaptador extends CadastroContaInternaServico {

    public CadastroContaInternaTransacionalAdaptador(
            final CadastroContaRepositorioPortaSaida cadastroContaRepositorio,
            final ClienteContextoPessoaPerfilSistema clienteContextoPessoaPerfilSistema,
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final ProvisionadorPerfilSistemaServico provisionadorPerfilSistemaServico,
            final ConfirmadorPessoaCadastroServico confirmadorPessoaCadastroServico,
            final DisponibilidadeUsuarioSistemaPortaSaida disponibilidadeUsuarioSistemaService,
            final ProvisionamentoIdentidadeService provisionamentoIdentidadeService,
            final CanalEnvioCodigoCadastroEmail canalEnvioCodigoCadastroEmail,
            final CanalNotificacaoTentativaCadastroEmail canalNotificacaoTentativaCadastroEmail,
            final ConfiguracaoDispositivo dispositivoProperties,
            final Clock clock,
            final HmacSha256PortaSaida hmacSha256,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
            final RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService,
            final ResolvedorProjetoFluxoPublicoPortaSaida resolvedorProjetoFluxoPublico,
            final CadastroVinculoSocialConfirmadoPortaSaida cadastroVinculoSocialConfirmadoPortaSaida,
            final CadastroAvatarConfirmadoPortaSaida cadastroAvatarConfirmadoPortaSaida,
            final AvatarSocialProjetoPortaSaida avatarSocialProjetoJdbc,
            final LogAplicacaoPortaSaida logAplicacao) {
        super(
                cadastroContaRepositorio,
                clienteContextoPessoaPerfilSistema,
                clienteAdministracaoCadastroKeycloak,
                provisionadorPerfilSistemaServico,
                confirmadorPessoaCadastroServico,
                disponibilidadeUsuarioSistemaService,
                provisionamentoIdentidadeService,
                canalEnvioCodigoCadastroEmail,
                canalNotificacaoTentativaCadastroEmail,
                dispositivoProperties,
                clock,
                hmacSha256,
                sincronizacaoModeloMultiappService,
                registradorPendenciaIntegracaoProdutoService,
                resolvedorProjetoFluxoPublico,
                cadastroVinculoSocialConfirmadoPortaSaida,
                cadastroAvatarConfirmadoPortaSaida,
                avatarSocialProjetoJdbc,
                logAplicacao
        );
    }
}
