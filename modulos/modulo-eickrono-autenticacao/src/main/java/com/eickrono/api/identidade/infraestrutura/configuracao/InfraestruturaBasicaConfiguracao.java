package com.eickrono.api.identidade.infraestrutura.configuracao;

import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoAtestacaoApp;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSegurancaAplicativo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoSchedulerIntegracaoProduto;
import com.eickrono.api.identidade.adaptador.saida.integracao.IdentidadeBackchannelProperties;
import com.eickrono.api.identidade.adaptador.saida.integracao.PerfilDominioBackchannelProperties;
import com.eickrono.api.identidade.aplicacao.porta.saida.SerializarProvisionamentoPerfilSistemaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.aplicacao.servico.AuditoriaService;
import com.eickrono.api.identidade.aplicacao.servico.AvaliacaoSegurancaAplicativoService;
import com.eickrono.api.identidade.aplicacao.servico.CadastroContaInternaServico;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoCadastroKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.ClienteAdministracaoVinculosSociaisKeycloak;
import com.eickrono.api.identidade.aplicacao.servico.DispositivoIdentidadeService;
import com.eickrono.api.identidade.aplicacao.servico.ExecutorPendenciaIntegracaoProdutoService;
import com.eickrono.api.identidade.aplicacao.servico.PendenciaIntegracaoProdutoService;
import com.eickrono.api.identidade.aplicacao.servico.RegistradorPendenciaIntegracaoProdutoService;
import com.eickrono.api.identidade.aplicacao.servico.ResolvedorContextoAutenticacaoService;
import com.eickrono.api.identidade.aplicacao.servico.SondagemOperacionalProdutoService;
import com.eickrono.api.identidade.aplicacao.servico.VinculoOrganizacionalService;
import com.eickrono.api.identidade.aplicacao.servico.VinculosSociaisInternosServico;
import com.eickrono.api.identidade.aplicacao.porta.saida.AuditoriaEventoIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.DispositivoIdentidadeRepositorioPortaSaida;
import com.eickrono.api.identidade.dominio.repositorio.PendenciaIntegracaoProdutoRepositorio;
import com.eickrono.api.identidade.aplicacao.porta.saida.VinculoOrganizacionalRepositorioPortaSaida;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configura beans fundamentais compartilhados pelo módulo de identidade.
 */
@Configuration
@EnableConfigurationProperties({DispositivoProperties.class, CadastroEmailProperties.class,
        PerfilDominioBackchannelProperties.class, IdentidadeBackchannelProperties.class,
        SegurancaAplicativoProperties.class, SchedulerIntegracaoProdutoProperties.class})
@EnableScheduling
public class InfraestruturaBasicaConfiguracao {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public AuditoriaService auditoriaService(final AuditoriaEventoIdentidadeRepositorioPortaSaida auditoriaRepositorio) {
        return new AuditoriaService(auditoriaRepositorio);
    }

    @Bean
    public PendenciaIntegracaoProdutoService pendenciaIntegracaoProdutoService(
            final PendenciaIntegracaoProdutoRepositorio repositorio,
            final ConfiguracaoSchedulerIntegracaoProduto properties,
            final SondagemOperacionalProdutoService sondagemOperacionalProdutoService,
            final ExecutorPendenciaIntegracaoProdutoService executorPendenciaIntegracaoProdutoService,
            final Clock clock) {
        return new PendenciaIntegracaoProdutoService(
                repositorio,
                properties,
                sondagemOperacionalProdutoService,
                executorPendenciaIntegracaoProdutoService,
                clock
        );
    }

    @Bean
    public ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService(
            final CadastroContaInternaServico cadastroContaInternaServico) {
        return new ResolvedorContextoAutenticacaoService(cadastroContaInternaServico);
    }

    @Bean
    public VinculoOrganizacionalService vinculoOrganizacionalService(
            final VinculoOrganizacionalRepositorioPortaSaida vinculoOrganizacionalRepositorio,
            final ResolvedorContextoAutenticacaoService resolvedorContextoAutenticacaoService) {
        return new VinculoOrganizacionalService(
                vinculoOrganizacionalRepositorio,
                resolvedorContextoAutenticacaoService
        );
    }

    @Bean
    public VinculosSociaisInternosServico vinculosSociaisInternosServico(
            final ClienteAdministracaoCadastroKeycloak clienteAdministracaoCadastroKeycloak,
            final ClienteAdministracaoVinculosSociaisKeycloak clienteAdministracaoVinculosSociaisKeycloak) {
        return new VinculosSociaisInternosServico(
                clienteAdministracaoCadastroKeycloak,
                clienteAdministracaoVinculosSociaisKeycloak
        );
    }

    @Bean
    public RegistradorPendenciaIntegracaoProdutoService registradorPendenciaIntegracaoProdutoService(
            final PendenciaIntegracaoProdutoRepositorio repositorio,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
            final SerializarProvisionamentoPerfilSistemaPortaSaida serializador,
            final Clock clock) {
        return new RegistradorPendenciaIntegracaoProdutoService(
                repositorio,
                sincronizacaoModeloMultiappService,
                serializador,
                clock
        );
    }

    @Bean
    public DispositivoIdentidadeService dispositivoIdentidadeService(
            final DispositivoIdentidadeRepositorioPortaSaida dispositivoRepositorio,
            final Clock clock,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService) {
        return new DispositivoIdentidadeService(
                dispositivoRepositorio,
                clock,
                sincronizacaoModeloMultiappService
        );
    }

    @Bean
    public AvaliacaoSegurancaAplicativoService avaliacaoSegurancaAplicativoService(
            final ConfiguracaoSegurancaAplicativo properties,
            final ConfiguracaoAtestacaoApp atestacaoAppProperties,
            final AuditoriaService auditoriaService) {
        return new AvaliacaoSegurancaAplicativoService(properties, atestacaoAppProperties, auditoriaService);
    }
}
