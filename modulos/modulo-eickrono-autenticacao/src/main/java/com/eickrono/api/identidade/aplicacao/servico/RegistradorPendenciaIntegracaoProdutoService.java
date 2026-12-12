package com.eickrono.api.identidade.aplicacao.servico;

import com.eickrono.api.identidade.aplicacao.modelo.ProvisionamentoPerfilSistemaProdutoRequestPayload;
import com.eickrono.api.identidade.aplicacao.porta.saida.SerializarProvisionamentoPerfilSistemaPortaSaida;
import com.eickrono.api.identidade.aplicacao.porta.saida.SincronizacaoModeloMultiappPortaSaida;
import com.eickrono.api.identidade.dominio.modelo.CadastroConta;
import com.eickrono.api.identidade.dominio.modelo.NovaPendenciaIntegracaoProduto;
import com.eickrono.api.identidade.dominio.repositorio.PendenciaIntegracaoProdutoRepositorio;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public class RegistradorPendenciaIntegracaoProdutoService {

    private static final String TIPO_OPERACAO_PROVISIONAR_PERFIL_SISTEMA = "PROVISIONAR_PERFIL_SISTEMA";
    private static final String CAMINHO_PROVISIONAMENTO_PERFIL_SISTEMA = "/api/interna/perfis-sistema/provisionamentos";
    private static final String METODO_HTTP_POST = "POST";
    private static final String STATUS_PENDENTE_ENVIO = "PENDENTE_ENVIO";
    private static final String VERSAO_CONTRATO_ATUAL = "v1";

    private final PendenciaIntegracaoProdutoRepositorio repositorio;
    private final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService;
    private final SerializarProvisionamentoPerfilSistemaPortaSaida serializador;
    private final Clock clock;

    public RegistradorPendenciaIntegracaoProdutoService(
            final PendenciaIntegracaoProdutoRepositorio repositorio,
            final SincronizacaoModeloMultiappPortaSaida sincronizacaoModeloMultiappService,
            final SerializarProvisionamentoPerfilSistemaPortaSaida serializador,
            final Clock clock) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio e obrigatorio");
        this.sincronizacaoModeloMultiappService = Objects.requireNonNull(
                sincronizacaoModeloMultiappService,
                "sincronizacaoModeloMultiappService e obrigatorio"
        );
        this.serializador = Objects.requireNonNull(serializador, "serializador e obrigatorio");
        this.clock = Objects.requireNonNull(clock, "clock e obrigatorio");
    }

    public void registrarProvisionamentoPerfilSistema(final CadastroConta cadastroConta,
                                                      final Long pessoaIdCentral,
                                                      final String codigoUltimoErro,
                                                      final String mensagemUltimoErro) {
        Objects.requireNonNull(cadastroConta, "cadastroConta e obrigatorio");
        Objects.requireNonNull(pessoaIdCentral, "pessoaIdCentral e obrigatorio");
        OffsetDateTime agora = OffsetDateTime.now(clock);
        long clienteEcossistemaId = sincronizacaoModeloMultiappService
                .assegurarClienteEcossistemaParaSistemaSolicitante(cadastroConta.getSistemaSolicitante(), agora);
        repositorio.registrarOuAtualizar(new NovaPendenciaIntegracaoProduto(
                UUID.randomUUID(),
                clienteEcossistemaId,
                TIPO_OPERACAO_PROVISIONAR_PERFIL_SISTEMA,
                CAMINHO_PROVISIONAMENTO_PERFIL_SISTEMA,
                METODO_HTTP_POST,
                serializador.serializar(
                        ProvisionamentoPerfilSistemaProdutoRequestPayload.fromCadastro(cadastroConta, pessoaIdCentral)
                ),
                "cadastro:" + cadastroConta.getCadastroId() + ":provisionar-perfil-sistema",
                VERSAO_CONTRATO_ATUAL,
                cadastroConta.getCadastroId(),
                pessoaIdCentral,
                cadastroConta.getPerfilSistemaId(),
                cadastroConta.getUsuario(),
                STATUS_PENDENTE_ENVIO,
                agora,
                codigoUltimoErro,
                mensagemUltimoErro,
                agora,
                agora
        ));
    }
}
